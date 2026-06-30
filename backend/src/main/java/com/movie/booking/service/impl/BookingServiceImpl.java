package com.movie.booking.service.impl;

import com.movie.booking.ai.FraudDetector;
import com.movie.booking.dto.BookingRequest;
import com.movie.booking.entity.*;
import com.movie.booking.exception.SeatAlreadyBookedException;
import com.movie.booking.repository.*;
import com.movie.booking.service.BookingService;
import com.movie.booking.service.PricingService;
import com.movie.booking.util.PDFTicketGenerator;
import com.movie.booking.util.QRCodeGenerator;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final ShowRepository showRepository;
    private final SeatRepository seatRepository;
    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;
    private final QRCodeGenerator qrCodeGenerator;
    private final PDFTicketGenerator pdfTicketGenerator;
    private final FraudDetector fraudDetector;
    private final PricingService pricingService;
    private final SimpMessagingTemplate messagingTemplate;

    public BookingServiceImpl(BookingRepository bookingRepository,
                              ShowRepository showRepository,
                              SeatRepository seatRepository,
                              PaymentRepository paymentRepository,
                              UserRepository userRepository,
                              QRCodeGenerator qrCodeGenerator,
                              PDFTicketGenerator pdfTicketGenerator,
                              FraudDetector fraudDetector,
                              PricingService pricingService,
                              SimpMessagingTemplate messagingTemplate) {
        this.bookingRepository = bookingRepository;
        this.showRepository = showRepository;
        this.seatRepository = seatRepository;
        this.paymentRepository = paymentRepository;
        this.userRepository = userRepository;
        this.qrCodeGenerator = qrCodeGenerator;
        this.pdfTicketGenerator = pdfTicketGenerator;
        this.fraudDetector = fraudDetector;
        this.pricingService = pricingService;
        this.messagingTemplate = messagingTemplate;
    }

    @Override
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    @Override
    public List<Booking> getBookingHistory(User user) {
        return bookingRepository.findByUserIdOrderByBookingTimeDesc(user.getId());
    }

    @Override
    public Booking getBookingById(Long bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found with ID: " + bookingId));
    }

    @Override
    @Transactional
    public Booking bookTickets(User user, BookingRequest request, String ipAddress) {

        User activeUser = userRepository.findById(user.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (activeUser.getStatus() == UserStatus.BANNED) {
            throw new RuntimeException("Your account is locked. Bookings are disallowed.");
        }

        boolean isBlocked = fraudDetector.checkBookingActivity(activeUser, ipAddress, request.getCardNumber());
        if (isBlocked) {
            throw new RuntimeException("Transaction blocked due to suspicious activity scoring.");
        }

        Show show = showRepository.findById(request.getShowId())
                .orElseThrow(() -> new RuntimeException("Show no longer available."));

        List<Seat> lockedSeats = new ArrayList<>();
        for (String num : request.getSeatNumbers()) {
            Seat seat = seatRepository.findByShowIdAndSeatNumberForUpdate(show.getId(), num)
                    .orElseThrow(() -> new RuntimeException("Seat " + num + " does not exist."));

            if ("BOOKED".equalsIgnoreCase(seat.getStatus())) {
                throw new SeatAlreadyBookedException("Seat " + num + " is already booked by another user.");
            }
            if ("RESERVED".equalsIgnoreCase(seat.getStatus()) &&
                seat.getReservedByUser() != null &&
                !seat.getReservedByUser().getId().equals(activeUser.getId())) {
                throw new SeatAlreadyBookedException("Seat " + num + " holds an active reservation by another customer.");
            }

            seat.setStatus("BOOKED");
            seat.setReservedByUser(null);
            seat.setReservationExpiry(null);
            lockedSeats.add(seat);
        }

        double dynamicTicketPrice = pricingService.calculateDynamicPrice(show);
        double totalCost = dynamicTicketPrice * request.getSeatNumbers().size();

        Booking booking = new Booking(activeUser, show, totalCost, "CONFIRMED", null);
        Booking savedBooking = bookingRepository.save(booking);

        for (Seat seat : lockedSeats) {
            seat.setBooking(savedBooking);
        }
        seatRepository.saveAll(lockedSeats);

        long timestamp = System.currentTimeMillis();
        String signPayload = savedBooking.getId() + ":" + "MOV-" + savedBooking.getId() + ":" + timestamp;
        String digitalSignature = qrCodeGenerator.generateSignature(signPayload);

        String seatString = String.join(",", request.getSeatNumbers());
        String qrPayloadJson = String.format(
                "{\"bookingId\":%d,\"ticketId\":\"MOV-%d\",\"timestamp\":%d,\"signature\":\"%s\",\"seats\":\"%s\"}",
                savedBooking.getId(),
                savedBooking.getId(),
                timestamp,
                digitalSignature,
                seatString
        );

        String qrBase64 = qrCodeGenerator.generateQRCodeBase64(qrPayloadJson, 200, 200);
        savedBooking.setQrCode(qrBase64);
        bookingRepository.save(savedBooking);

        Payment payment = new Payment(savedBooking, totalCost, request.getPaymentMethod(), "SUCCESS");
        paymentRepository.save(payment);

        broadcastSeatUpdates(show.getId());

        return savedBooking;
    }

    @Override
    @Transactional
    public void cancelBooking(Long bookingId, User user) {
        Booking booking = getBookingById(bookingId);

        if (!booking.getUser().getId().equals(user.getId()) && !"ADMIN".equalsIgnoreCase(user.getRole())) {
            throw new RuntimeException("Access Denied: You do not own this ticket.");
        }

        if ("CANCELLED".equalsIgnoreCase(booking.getStatus())) {
            throw new RuntimeException("Ticket is already cancelled.");
        }

        LocalDateTime showTime = booking.getShow().getShowTime();
        if (LocalDateTime.now().isAfter(showTime.minusHours(2))) {
            throw new RuntimeException("Cancellation is disallowed. Shows can only be cancelled up to 2 hours before start.");
        }

        booking.setStatus("CANCELLED");
        bookingRepository.save(booking);

        List<Seat> bookedSeats = seatRepository.findByBookingId(bookingId);
        for (Seat seat : bookedSeats) {
            seat.setStatus("AVAILABLE");
            seat.setBooking(null);
            seat.setReservedByUser(null);
            seat.setReservationExpiry(null);
        }
        seatRepository.saveAll(bookedSeats);

        Payment payment = paymentRepository.findByBookingId(bookingId).orElse(null);
        if (payment != null) {
            payment.setStatus("REFUNDED");
            paymentRepository.save(payment);
        }

        broadcastSeatUpdates(booking.getShow().getId());
    }

    @Override
    public byte[] getTicketPDFBytes(Long bookingId) {
        Booking booking = getBookingById(bookingId);
        List<Seat> bookedSeats = seatRepository.findByBookingId(bookingId);
        return pdfTicketGenerator.generateTicketPDF(booking, bookedSeats);
    }

    private void broadcastSeatUpdates(Long showId) {
        try {
            List<Seat> allSeats = seatRepository.findByShowId(showId);
            messagingTemplate.convertAndSend("/topic/seats/" + showId, allSeats);
        } catch (Exception e) {
            System.err.println("Failed to broadcast WebSocket seat updates: " + e.getMessage());
        }
    }
}
