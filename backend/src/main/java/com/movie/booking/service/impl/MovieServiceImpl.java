package com.movie.booking.service.impl;

import com.movie.booking.dto.MovieDTO;
import com.movie.booking.entity.Movie;
import com.movie.booking.repository.MovieRepository;
import com.movie.booking.service.MovieService;
import com.movie.booking.util.ImageUploadUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class MovieServiceImpl implements MovieService {

    private final MovieRepository movieRepository;
    private final ImageUploadUtil imageUploadUtil;

    public MovieServiceImpl(MovieRepository movieRepository, ImageUploadUtil imageUploadUtil) {
        this.movieRepository = movieRepository;
        this.imageUploadUtil = imageUploadUtil;
    }

    @Override
    public List<Movie> getAllMovies() {
        return movieRepository.findAll();
    }

    @Override
    public List<Movie> searchMovies(String title, String genre, String language, Double rating) {
        return movieRepository.searchMovies(title, genre, language, rating);
    }

    @Override
    public Movie getMovieById(Long id) {
        return movieRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Movie not found with id: " + id));
    }

    @Override
    @Transactional
    public Movie addMovie(MovieDTO dto, MultipartFile file) throws IOException {
        String imagePath = null;
        if (file != null && !file.isEmpty()) {
            imagePath = imageUploadUtil.saveImage(file);
        }

        Movie movie = new Movie(
                dto.getTitle(),
                dto.getGenre(),
                dto.getLanguage(),
                dto.getDuration(),
                dto.getDescription(),
                dto.getRating() != null ? dto.getRating() : 0.0,
                imagePath,
                dto.getReleaseDate()
        );

        return movieRepository.save(movie);
    }

    @Override
    @Transactional
    public Movie updateMovie(Long id, MovieDTO dto, MultipartFile file) throws IOException {
        Movie movie = getMovieById(id);

        movie.setTitle(dto.getTitle());
        movie.setGenre(dto.getGenre());
        movie.setLanguage(dto.getLanguage());
        movie.setDuration(dto.getDuration());
        movie.setDescription(dto.getDescription());
        if (dto.getRating() != null) {
            movie.setRating(dto.getRating());
        }
        movie.setReleaseDate(dto.getReleaseDate());

        if (file != null && !file.isEmpty()) {
            String imagePath = imageUploadUtil.saveImage(file);
            movie.setImagePath(imagePath);
        }

        return movieRepository.save(movie);
    }

    @Override
    @Transactional
    public void deleteMovie(Long id) {
        Movie movie = getMovieById(id);

        String path = movie.getImagePath();
        if (path != null && !path.trim().isEmpty() && !path.startsWith("http")) {
            String filename = path;
            if (filename.contains("/")) {
                filename = filename.substring(filename.lastIndexOf("/") + 1);
            } else if (filename.contains("\\")) {
                filename = filename.substring(filename.lastIndexOf("\\") + 1);
            }
            try {
                java.io.File file = new java.io.File("D:/movie-booking/uploads/posters/" + filename);
                if (file.exists()) {
                    if (file.delete()) {
                        System.out.println("Movie poster loaded and deleted successfully from disk: " + file.getAbsolutePath());
                    } else {
                        System.err.println("Failed to delete movie poster file from disk: " + file.getAbsolutePath());
                    }
                }
            } catch (Exception e) {
                System.err.println("Error deleting poster file from disk: " + e.getMessage());
            }
        }

        movieRepository.delete(movie);
    }
}
