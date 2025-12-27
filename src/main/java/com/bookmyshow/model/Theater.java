package com.bookmyshow.model;

import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Data
public class Theater {
    private final String id;
    private final String name;
    private final String address;
    private final City city;
    private final List<Screen> screens;
    private final List<Show> shows;
    
    public Theater(String id, String name, String address, City city) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.city = city;
        this.screens = new ArrayList<>();
        this.shows = new ArrayList<>();
    }
    
    public void addScreen(Screen screen) {
        screens.add(screen);
    }
    
    public void addShow(Show show) {
        shows.add(show);
    }
    
    public List<Show> getShowsForMovie(String movieId) {
        return shows.stream()
                .filter(show -> show.getMovie().getId().equals(movieId))
                .toList();
    }
}
