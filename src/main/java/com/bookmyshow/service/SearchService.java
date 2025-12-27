package com.bookmyshow.service;

import com.bookmyshow.model.City;
import com.bookmyshow.model.Movie;
import com.bookmyshow.model.Show;
import com.bookmyshow.model.Theater;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for searching movies, theaters, and shows.
 */
public class SearchService {
    
    /**
     * Search shows by movie and city.
     */
    public List<Show> searchShows(Movie movie, City city, List<Theater> allTheaters) {
        return allTheaters.stream()
                .filter(theater -> theater.getCity().getId().equals(city.getId()))
                .flatMap(theater -> theater.getShowsForMovie(movie.getId()).stream())
                .collect(Collectors.toList());
    }
    
    /**
     * Search shows by movie, city, and date.
     */
    public List<Show> searchShows(Movie movie, City city, LocalDate date, List<Theater> allTheaters) {
        return allTheaters.stream()
                .filter(theater -> theater.getCity().getId().equals(city.getId()))
                .flatMap(theater -> theater.getShowsForMovie(movie.getId()).stream())
                .filter(show -> show.getStartTime().toLocalDate().equals(date))
                .collect(Collectors.toList());
    }
    
    /**
     * Search theaters showing a movie in a city.
     */
    public List<Theater> searchTheaters(Movie movie, City city, List<Theater> allTheaters) {
        return allTheaters.stream()
                .filter(theater -> theater.getCity().getId().equals(city.getId()))
                .filter(theater -> !theater.getShowsForMovie(movie.getId()).isEmpty())
                .collect(Collectors.toList());
    }
    
    /**
     * Search movies by title (partial match).
     */
    public List<Movie> searchMoviesByTitle(String title, List<Movie> allMovies) {
        String lowerTitle = title.toLowerCase();
        return allMovies.stream()
                .filter(movie -> movie.getTitle().toLowerCase().contains(lowerTitle))
                .collect(Collectors.toList());
    }
    
    /**
     * Search movies by genre.
     */
    public List<Movie> searchMoviesByGenre(String genre, List<Movie> allMovies) {
        return allMovies.stream()
                .filter(movie -> movie.getGenres().contains(genre))
                .collect(Collectors.toList());
    }
}
