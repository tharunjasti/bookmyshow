package com.bookmyshow.lock;

import com.bookmyshow.model.Seat;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Manages seat locks with timeout mechanism.
 * Prevents race conditions when multiple users try to book the same seat.
 * 
 * Thread-safe implementation using ReentrantLock and ConcurrentHashMap.
 */
public class SeatLockManager {
    private static final int DEFAULT_LOCK_DURATION_MINUTES = 10;
    
    private final Map<String, ReentrantLock> seatLocks;
    private final Map<String, LockInfo> activeLocks;
    
    public SeatLockManager() {
        this.seatLocks = new ConcurrentHashMap<>();
        this.activeLocks = new ConcurrentHashMap<>();
    }
    
    /**
     * Try to acquire lock on a seat.
     * 
     * @param seat The seat to lock
     * @param userId User trying to lock the seat
     * @return true if lock acquired, false if seat already locked or booked
     */
    public boolean lockSeat(Seat seat, String userId) {
        return lockSeat(seat, userId, DEFAULT_LOCK_DURATION_MINUTES);
    }
    
    /**
     * Try to acquire lock on a seat with custom duration.
     */
    public boolean lockSeat(Seat seat, String userId, int durationMinutes) {
        String seatId = seat.getId();
        
        // Get or create lock for this seat
        ReentrantLock lock = seatLocks.computeIfAbsent(seatId, k -> new ReentrantLock());
        
        lock.lock();
        try {
            // Check if seat is available
            if (!seat.isAvailable()) {
                return false;
            }
            
            // Check if there's an active lock
            LockInfo existingLock = activeLocks.get(seatId);
            if (existingLock != null && !existingLock.isExpired()) {
                // Someone else has the lock
                if (!existingLock.getUserId().equals(userId)) {
                    return false;
                }
            }
            
            // Acquire lock
            boolean locked = seat.lock(userId, durationMinutes);
            if (locked) {
                activeLocks.put(seatId, new LockInfo(userId, LocalDateTime.now().plusMinutes(durationMinutes)));
                return true;
            }
            
            return false;
            
        } finally {
            lock.unlock();
        }
    }
    
    /**
     * Release lock on a seat.
     */
    public void unlockSeat(Seat seat, String userId) {
        String seatId = seat.getId();
        ReentrantLock lock = seatLocks.get(seatId);
        
        if (lock == null) {
            return;
        }
        
        lock.lock();
        try {
            LockInfo lockInfo = activeLocks.get(seatId);
            if (lockInfo != null && lockInfo.getUserId().equals(userId)) {
                seat.release();
                activeLocks.remove(seatId);
            }
        } finally {
            lock.unlock();
        }
    }
    
    /**
     * Check if lock has expired and cleanup.
     */
    public void cleanupExpiredLocks() {
        activeLocks.entrySet().removeIf(entry -> entry.getValue().isExpired());
    }
    
    /**
     * Internal class to track lock information.
     */
    private static class LockInfo {
        private final String userId;
        private final LocalDateTime expiryTime;
        
        public LockInfo(String userId, LocalDateTime expiryTime) {
            this.userId = userId;
            this.expiryTime = expiryTime;
        }
        
        public String getUserId() {
            return userId;
        }
        
        public boolean isExpired() {
            return LocalDateTime.now().isAfter(expiryTime);
        }
    }
}
