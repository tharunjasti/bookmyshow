package com.bookmyshow.service;

import com.bookmyshow.lock.SeatLockManager;
import com.bookmyshow.model.*;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Service for managing bookings with concurrency control.
 */
public class BookingService {
    private final Map<String, Booking> bookings;
    private final SeatLockManager seatLockManager;
    private final AtomicLong bookingIdGenerator;
    
    public BookingService() {
        this.bookings = new ConcurrentHashMap<>();
        this.seatLockManager = new SeatLockManager();
        this.bookingIdGenerator = new AtomicLong(1);
    }
    
    /**
     * Create a booking (locks seats for 10 minutes).
     */
    public Booking createBooking(User user, Show show, List<Seat> requestedSeats) {
        // Try to lock all seats
        boolean allLocked = true;
        for (Seat seat : requestedSeats) {
            if (!seatLockManager.lockSeat(seat, user.getId())) {
                // Failed to lock this seat, release already locked seats
                releaseLocks(requestedSeats, user.getId());
                System.out.println(String.format("[Booking Failed] Seat %s not available", seat.getSeatNumber()));
                return null;
            }
        }
        
        // All seats locked successfully
        String bookingId = generateBookingId();
        Booking booking = new Booking(bookingId, user, show, requestedSeats);
        bookings.put(bookingId, booking);
        
        System.out.println(String.format("[Booking Created] %s - %d seats locked for %s (10 min timeout)", 
            bookingId, requestedSeats.size(), user.getName()));
        
        return booking;
    }
    
    /**
     * Confirm booking after successful payment.
     */
    public boolean confirmBooking(String bookingId, String paymentId) {
        Booking booking = bookings.get(bookingId);
        if (booking == null) {
            return false;
        }
        
        // Verify booking is still pending
        if (booking.getStatus() != BookingStatus.PENDING) {
            return false;
        }
        
        // Confirm booking
        booking.confirm(paymentId);
        
        System.out.println(String.format("[Booking Confirmed] %s - Payment: %s", bookingId, paymentId));
        
        return true;
    }
    
    /**
     * Cancel booking.
     */
    public void cancelBooking(String bookingId, String userId) {
        Booking booking = bookings.get(bookingId);
        if (booking == null) {
            return;
        }
        
        // Release seat locks
        for (Seat seat : booking.getSeats()) {
            seatLockManager.unlockSeat(seat, userId);
        }
        
        booking.cancel();
        
        System.out.println(String.format("[Booking Cancelled] %s", bookingId));
    }
    
    /**
     * Expire booking (timeout).
     */
    public void expireBooking(String bookingId) {
        Booking booking = bookings.get(bookingId);
        if (booking == null) {
            return;
        }
        
        booking.expire();
        
        System.out.println(String.format("[Booking Expired] %s - Lock timeout", bookingId));
    }
    
    /**
     * Get booking by ID.
     */
    public Booking getBooking(String bookingId) {
        return bookings.get(bookingId);
    }
    
    /**
     * Helper to release locks on seats.
     */
    private void releaseLocks(List<Seat> seats, String userId) {
        for (Seat seat : seats) {
            seatLockManager.unlockSeat(seat, userId);
        }
    }
    
    /**
     * Generate unique booking ID.
     */
    private String generateBookingId() {
        return "BKG-" + String.format("%08d", bookingIdGenerator.getAndIncrement());
    }
    
    /**
     * Cleanup expired locks periodically.
     */
    public void cleanupExpiredLocks() {
        seatLockManager.cleanupExpiredLocks();
    }
}
