package com.movie.booking.service;

import com.movie.booking.dto.BookingRequest;
import com.movie.booking.entity.Booking;
import com.movie.booking.entity.User;

import java.util.List;

public interface BookingService {
    List<Booking> getAllBookings();
    List<Booking> getBookingHistory(User user);
    Booking getBookingById(Long bookingId);
    Booking bookTickets(User user, BookingRequest request, String ipAddress);
    void cancelBooking(Long bookingId, User user);
    byte[] getTicketPDFBytes(Long bookingId);
}
