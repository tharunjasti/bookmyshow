package com.bookmyshow.model;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Seat {
    private final String id;
    private final int rowNumber;
    private final int seatNumber;
    private final SeatType type;
    private SeatStatus status;
    private String lockedBy;          // User ID who locked the seat
    private LocalDateTime lockExpiry;  // When the lock expires
    
    public Seat(String id, int rowNumber, int seatNumber, SeatType type) {
        this.id = id;
        this.rowNumber = rowNumber;
        this.seatNumber = seatNumber;
        this.type = type;
        this.status = SeatStatus.AVAILABLE;
    }
    
    public boolean isAvailable() {
        // Check if seat is available or if lock has expired
        if (status == SeatStatus.AVAILABLE) {
            return true;
        }
        
        if (status == SeatStatus.LOCKED && lockExpiry != null) {
            if (LocalDateTime.now().isAfter(lockExpiry)) {
                // Lock expired, make available again
                release();
                return true;
            }
        }
        
        return false;
    }
    
    public boolean lock(String userId, int lockDurationMinutes) {
        if (!isAvailable()) {
            return false;
        }
        
        this.status = SeatStatus.LOCKED;
        this.lockedBy = userId;
        this.lockExpiry = LocalDateTime.now().plusMinutes(lockDurationMinutes);
        return true;
    }
    
    public void release() {
        this.status = SeatStatus.AVAILABLE;
        this.lockedBy = null;
        this.lockExpiry = null;
    }
    
    public void book() {
        this.status = SeatStatus.BOOKED;
        this.lockedBy = null;
        this.lockExpiry = null;
    }
    
    public String getSeatNumber() {
        return String.format("%c%d", (char)('A' + rowNumber), seatNumber);
    }
}
