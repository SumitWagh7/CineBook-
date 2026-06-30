package com.movie.booking.service.impl;

import com.movie.booking.entity.*;
import com.movie.booking.exception.SeatAlreadyBookedException;
import com.movie.booking.repository.*;
import com.movie.booking.service.ShowService;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ShowServiceImpl implements ShowService {

    private final ShowRepository showRepository;
    private final SeatRepository seatRepository;
    private final MovieRepository movieRepository;
    private final ScreenRepository screenRepository;
    private final TheaterRepository theaterRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public ShowServiceImpl(ShowRepository showRepository,
                           SeatRepository seatRepository,
                           MovieRepository movieRepository,
                           ScreenRepository screenRepository,
                           TheaterRepository theaterRepository,
                           SimpMessagingTemplate messagingTemplate) {
        this.showRepository = showRepository;
        this.seatRepository = seatRepository;
        this.movieRepository = movieRepository;
        this.screenRepository = screenRepository;
        this.theaterRepository = theaterRepository;
        this.messagingTemplate = messagingTemplate;
    }

    @Override
    public List<Show> getAllShows() {
        return showRepository.findAll();
    }

    @Override
    public List<Show> getShowsByMovie(Long movieId) {
        return showRepository.findByMovieIdAndShowTimeAfter(movieId, LocalDateTime.now());
    }

    @Override
    public Show getShowById(Long id) {
        return showRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Show not found with id: " + id));
    }

    @Override
    public List<Theater> getAllTheaters() {
        return theaterRepository.findAll();
    }

    @Override
    @Transactional
    public Theater addTheater(Theater theater) {
        return theaterRepository.save(theater);
    }

    @Override
    public List<Screen> getScreensByTheater(Long theaterId) {
        return screenRepository.findByTheaterId(theaterId);
    }

    @Override
    @Transactional
    public Screen addScreen(Long theaterId, String name, Integer totalSeats) {
        Theater theater = theaterRepository.findById(theaterId)
                .orElseThrow(() -> new RuntimeException("Theater not found"));
        Screen screen = new Screen(theater, name, totalSeats);
        return screenRepository.save(screen);
    }

    @Override
    @Transactional
    public Show addShow(Long movieId, Long screenId, LocalDateTime showTime, Double price) {
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new RuntimeException("Movie not found"));
        Screen screen = screenRepository.findById(screenId)
                .orElseThrow(() -> new RuntimeException("Screen not found"));

        Show show = new Show(movie, screen, showTime, price);
        Show savedShow = showRepository.save(show);

        initializeSeatsForShow(savedShow);

        return savedShow;
    }

    @Override
    @Transactional
    public List<Seat> initializeSeatsForShow(Show show) {
        List<Seat> seats = seatRepository.findByShowId(show.getId());
        if (!seats.isEmpty()) {
            return seats;
        }

        char[] rows = {'A', 'B', 'C', 'D', 'E', 'F'};
        int seatsPerRow = 10;
        List<Seat> newSeats = new ArrayList<>();

        for (char row : rows) {
            for (int i = 1; i <= seatsPerRow; i++) {
                String seatNumber = "" + row + i;
                newSeats.add(new Seat(show, seatNumber, "AVAILABLE"));
            }
        }

        return seatRepository.saveAll(newSeats);
    }

    @Override
    @Transactional
    public List<Seat> getSeatsForShow(Long showId) {
        Show show = getShowById(showId);
        List<Seat> seats = seatRepository.findByShowId(showId);
        if (seats.isEmpty()) {
            return initializeSeatsForShow(show);
        }
        return seats;
    }

    @Override
    @Transactional
    public List<Seat> reserveSeats(Long showId, List<String> seatNumbers, User user) {
        List<Seat> reservedList = new ArrayList<>();
        LocalDateTime expiry = LocalDateTime.now().plusMinutes(5);

        for (String num : seatNumbers) {

            Seat seat = seatRepository.findByShowIdAndSeatNumberForUpdate(showId, num)
                    .orElseThrow(() -> new RuntimeException("Seat " + num + " does not exist."));

            if ("BOOKED".equalsIgnoreCase(seat.getStatus())) {
                throw new SeatAlreadyBookedException("Seat " + num + " is already booked.");
            }
            if ("RESERVED".equalsIgnoreCase(seat.getStatus()) &&
                seat.getReservationExpiry() != null &&
                seat.getReservationExpiry().isAfter(LocalDateTime.now()) &&
                !seat.getReservedByUser().getId().equals(user.getId())) {
                throw new SeatAlreadyBookedException("Seat " + num + " is currently reserved by another user.");
            }

            seat.setStatus("RESERVED");
            seat.setReservedByUser(user);
            seat.setReservationExpiry(expiry);
            reservedList.add(seat);
        }

        List<Seat> savedSeats = seatRepository.saveAll(reservedList);

        broadcastSeatUpdates(showId);

        return savedSeats;
    }

    @Override
    @Transactional
    public void releaseSeats(Long showId, List<String> seatNumbers, User user) {
        List<Seat> releaseList = new ArrayList<>();

        for (String num : seatNumbers) {
            Seat seat = seatRepository.findByShowIdAndSeatNumber(showId, num)
                    .orElse(null);

            if (seat != null && "RESERVED".equalsIgnoreCase(seat.getStatus())) {

                if (seat.getReservedByUser() != null &&
                    (seat.getReservedByUser().getId().equals(user.getId()) || "ADMIN".equalsIgnoreCase(user.getRole()))) {
                    seat.setStatus("AVAILABLE");
                    seat.setReservedByUser(null);
                    seat.setReservationExpiry(null);
                    releaseList.add(seat);
                }
            }
        }

        if (!releaseList.isEmpty()) {
            seatRepository.saveAll(releaseList);
            broadcastSeatUpdates(showId);
        }
    }

    private void broadcastSeatUpdates(Long showId) {
        try {

            List<Seat> allSeats = seatRepository.findByShowId(showId);
            messagingTemplate.convertAndSend("/topic/seats/" + showId, allSeats);
        } catch (Exception e) {
            System.err.println("Failed to broadcast WebSocket seat updates: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public void deleteShow(Long showId) {
        if (!showRepository.existsById(showId)) {
            throw new RuntimeException("Show not found with id: " + showId);
        }
        showRepository.deleteById(showId);
    }
}
