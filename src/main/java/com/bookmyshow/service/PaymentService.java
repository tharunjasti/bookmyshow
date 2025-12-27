package com.bookmyshow.service;

import com.bookmyshow.model.Payment;
import com.bookmyshow.model.PaymentMethod;
import com.bookmyshow.model.PaymentStatus;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Service for processing payments.
 */
public class PaymentService {
    private final Map<String, Payment> payments;
    private final AtomicLong paymentIdGenerator;
    private final Random random;
    
    public PaymentService() {
        this.payments = new ConcurrentHashMap<>();
        this.paymentIdGenerator = new AtomicLong(1);
        this.random = new Random();
    }
    
    /**
     * Process payment for a booking.
     */
    public Payment processPayment(String bookingId, double amount, PaymentMethod method) {
        String paymentId = generatePaymentId();
        Payment payment = new Payment(paymentId, bookingId, amount, method);
        payments.put(paymentId, payment);
        
        // Simulate payment processing
        boolean success = simulatePaymentGateway();
        
        if (success) {
            String txnId = generateTransactionId();
            payment.markSuccess(txnId);
            System.out.println(String.format("[Payment Success] %s - %.2f via %s (Txn: %s)", 
                paymentId, amount, method, txnId));
        } else {
            payment.markFailed();
            System.out.println(String.format("[Payment Failed] %s - %.2f via %s", 
                paymentId, amount, method));
        }
        
        return payment;
    }
    
    /**
     * Refund a payment.
     */
    public void refundPayment(String paymentId) {
        Payment payment = payments.get(paymentId);
        if (payment != null && payment.getStatus() == PaymentStatus.SUCCESS) {
            payment.markRefunded();
            System.out.println(String.format("[Payment Refunded] %s", paymentId));
        }
    }
    
    /**
     * Get payment by ID.
     */
    public Payment getPayment(String paymentId) {
        return payments.get(paymentId);
    }
    
    /**
     * Simulate payment gateway (90% success rate).
     */
    private boolean simulatePaymentGateway() {
        return random.nextDouble() < 0.9;
    }
    
    /**
     * Generate unique payment ID.
     */
    private String generatePaymentId() {
        return "PAY-" + String.format("%08d", paymentIdGenerator.getAndIncrement());
    }
    
    /**
     * Generate transaction ID.
     */
    private String generateTransactionId() {
        return "TXN-" + System.currentTimeMillis() + "-" + random.nextInt(10000);
    }
}
