package com.movie.booking.service;

import com.movie.booking.dto.MovieDTO;
import com.movie.booking.entity.Movie;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface MovieService {
    List<Movie> getAllMovies();
    List<Movie> searchMovies(String title, String genre, String language, Double rating);
    Movie getMovieById(Long id);
    Movie addMovie(MovieDTO dto, MultipartFile file) throws IOException;
    Movie updateMovie(Long id, MovieDTO dto, MultipartFile file) throws IOException;
    void deleteMovie(Long id);
}
