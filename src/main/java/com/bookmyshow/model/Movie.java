package com.bookmyshow.model;

import lombok.Data;
import java.util.List;

@Data
public class Movie {
    private final String id;
    private final String title;
    private final String description;
    private final int durationMinutes;
    private final String language;
    private final List<String> genres;
    private final double rating;
    
    public Movie(String id, String title, String description, int durationMinutes, 
                 String language, List<String> genres, double rating) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.durationMinutes = durationMinutes;
        this.language = language;
        this.genres = genres;
        this.rating = rating;
    }
}
