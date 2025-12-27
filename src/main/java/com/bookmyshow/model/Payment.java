package com.bookmyshow.model;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Payment {
    private final String id;
    private final String bookingId;
    private final double amount;
    private final PaymentMethod method;
    private PaymentStatus status;
    private final LocalDateTime createdAt;
    private LocalDateTime completedAt;
    private String transactionId;
    
    public Payment(String id, String bookingId, double amount, PaymentMethod method) {
        this.id = id;
        this.bookingId = bookingId;
        this.amount = amount;
        this.method = method;
        this.status = PaymentStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }
    
    public void markSuccess(String transactionId) {
        this.status = PaymentStatus.SUCCESS;
        this.transactionId = transactionId;
        this.completedAt = LocalDateTime.now();
    }
    
    public void markFailed() {
        this.status = PaymentStatus.FAILED;
        this.completedAt = LocalDateTime.now();
    }
    
    public void markRefunded() {
        this.status = PaymentStatus.REFUNDED;
    }
}
