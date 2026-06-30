package com.movie.booking.mapper;

import com.movie.booking.dto.MovieDTO;
import com.movie.booking.entity.Movie;
import org.springframework.stereotype.Component;

@Component
public class MovieMapper {

    public MovieDTO toDTO(Movie movie) {
        if (movie == null) return null;
        return new MovieDTO(
                movie.getTitle(),
                movie.getGenre(),
                movie.getLanguage(),
                movie.getDuration(),
                movie.getDescription(),
                movie.getRating(),
                movie.getReleaseDate()
        );
    }

    public Movie toEntity(MovieDTO dto) {
        if (dto == null) return null;
        Movie movie = new Movie();
        movie.setTitle(dto.getTitle());
        movie.setGenre(dto.getGenre());
        movie.setLanguage(dto.getLanguage());
        movie.setDuration(dto.getDuration());
        movie.setDescription(dto.getDescription());
        movie.setRating(dto.getRating() != null ? dto.getRating() : 0.0);
        movie.setReleaseDate(dto.getReleaseDate());
        return movie;
    }
}
