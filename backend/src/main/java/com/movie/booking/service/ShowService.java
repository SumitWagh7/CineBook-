package com.movie.booking.service;

import com.movie.booking.entity.Screen;
import com.movie.booking.entity.Seat;
import com.movie.booking.entity.Show;
import com.movie.booking.entity.Theater;
import com.movie.booking.entity.User;

import java.time.LocalDateTime;
import java.util.List;

public interface ShowService {
    List<Show> getAllShows();
    List<Show> getShowsByMovie(Long movieId);
    Show getShowById(Long id);
    List<Theater> getAllTheaters();
    Theater addTheater(Theater theater);
    List<Screen> getScreensByTheater(Long theaterId);
    Screen addScreen(Long theaterId, String name, Integer totalSeats);
    Show addShow(Long movieId, Long screenId, LocalDateTime showTime, Double price);
    void deleteShow(Long showId);
    List<Seat> initializeSeatsForShow(Show show);
    List<Seat> getSeatsForShow(Long showId);

    List<Seat> reserveSeats(Long showId, List<String> seatNumbers, User user);
    void releaseSeats(Long showId, List<String> seatNumbers, User user);
}
