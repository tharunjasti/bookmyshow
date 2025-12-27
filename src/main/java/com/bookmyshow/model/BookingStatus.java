package com.bookmyshow.model;

public enum BookingStatus {
    PENDING,     // Seats locked, waiting for payment
    CONFIRMED,   // Payment successful
    CANCELLED,   // User cancelled
    EXPIRED      // Lock timeout expired
}
