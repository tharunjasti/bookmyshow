package com.bookmyshow.model;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class Booking {
    private final String id;
    private final User user;
    private final Show show;
    private final List<Seat> seats;
    private final double totalAmount;
    private BookingStatus status;
    private final LocalDateTime createdAt;
    private LocalDateTime confirmedAt;
    private String paymentId;
    
    public Booking(String id, User user, Show show, List<Seat> seats) {
        this.id = id;
        this.user = user;
        this.show = show;
        this.seats = seats;
        this.status = BookingStatus.PENDING;
        this.createdAt = LocalDateTime.now();
        
        // Calculate total amount
        this.totalAmount = seats.stream()
                .mapToDouble(seat -> show.getPrice(seat.getType()))
                .sum();
    }
    
    public void confirm(String paymentId) {
        this.status = BookingStatus.CONFIRMED;
        this.confirmedAt = LocalDateTime.now();
        this.paymentId = paymentId;
        
        // Book all seats
        seats.forEach(Seat::book);
    }
    
    public void cancel() {
        this.status = BookingStatus.CANCELLED;
        
        // Release all seats
        seats.forEach(Seat::release);
    }
    
    public void expire() {
        this.status = BookingStatus.EXPIRED;
        
        // Release all seats
        seats.forEach(Seat::release);
    }
}
