package com.bookmyshow.model;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Data
public class Show {
    private final String id;
    private final Movie movie;
    private final Screen screen;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;
    private final Map<SeatType, Double> pricing;
    
    public Show(String id, Movie movie, Screen screen, LocalDateTime startTime) {
        this.id = id;
        this.movie = movie;
        this.screen = screen;
        this.startTime = startTime;
        this.endTime = startTime.plusMinutes(movie.getDurationMinutes());
        this.pricing = new HashMap<>();
        
        // Default pricing
        pricing.put(SeatType.REGULAR, 150.0);
        pricing.put(SeatType.PREMIUM, 200.0);
        pricing.put(SeatType.VIP, 300.0);
        pricing.put(SeatType.RECLINER, 400.0);
    }
    
    public double getPrice(SeatType seatType) {
        return pricing.getOrDefault(seatType, 150.0);
    }
    
    public void setPricing(SeatType seatType, double price) {
        pricing.put(seatType, price);
    }
    
    public int getAvailableSeatCount() {
        return (int) screen.getSeats().stream()
                .filter(Seat::isAvailable)
                .count();
    }
}
