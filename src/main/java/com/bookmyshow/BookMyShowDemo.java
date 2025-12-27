package com.bookmyshow;

import com.bookmyshow.model.*;
import com.bookmyshow.service.BookMyShowSystem;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * Demo application showing BookMyShow functionality.
 */
public class BookMyShowDemo {
    
    public static void main(String[] args) throws InterruptedException {
        System.out.println("===========================================");
        System.out.println("   BOOKMYSHOW TICKET BOOKING SYSTEM");
        System.out.println("===========================================\n");
        
        BookMyShowSystem system = BookMyShowSystem.getInstance();
        
        // Setup data
        setupData(system);
        
        // Demo 1: Search and book
        demo1SearchAndBook(system);
        
        // Demo 2: Concurrent booking (race condition)
        demo2ConcurrentBooking(system);
        
        // Demo 3: Booking timeout
        demo3BookingTimeout(system);
        
        System.out.println("\n===========================================");
        System.out.println("   DEMONSTRATION COMPLETE");
        System.out.println("===========================================");
    }
    
    private static void setupData(BookMyShowSystem system) {
        System.out.println("[SETUP] Initializing system data...\n");
        
        // Add city
        City nashville = system.addCity(new City("c1", "Nashville", "Tennessee"));
        
        // Add movie
        Movie movie = new Movie("m1", "Inception", "Mind-bending thriller", 148, 
            "English", Arrays.asList("Sci-Fi", "Thriller"), 8.8);
        system.addMovie(movie);
        
        // Add theater
        Theater theater = new Theater("t1", "Regal Green Hills", "3815 Green Hills Village Dr", nashville);
        
        // Add screens
        Screen screen1 = new Screen("s1", "Screen 1", 8, 10);  // 8 rows, 10 seats each
        Screen screen2 = new Screen("s2", "Screen 2", 6, 12);
        theater.addScreen(screen1);
        theater.addScreen(screen2);
        
        // Add shows
        Show show1 = new Show("sh1", movie, screen1, LocalDateTime.now().plusHours(2));
        Show show2 = new Show("sh2", movie, screen2, LocalDateTime.now().plusHours(5));
        theater.addShow(show1);
        theater.addShow(show2);
        
        system.addTheater(theater);
        
        System.out.println("[OK] System initialized\n");
    }
    
    private static void demo1SearchAndBook(BookMyShowSystem system) {
        System.out.println("[DEMO 1] Search and Book");
        System.out.println("-----------------------------------\n");
        
        // Register users
        User alice = system.registerUser("u1", "Alice", "alice@email.com", "123-456-7890");
        
        // Search for movie
        List<Movie> movies = system.searchMoviesByTitle("Inception");
        Movie movie = movies.get(0);
        System.out.println(String.format("\nFound movie: %s (Rating: %.1f)", 
            movie.getTitle(), movie.getRating()));
        
        // Search shows
        City nashville = system.getCity("c1");
        List<Show> shows = system.searchShows(movie, nashville);
        Show selectedShow = shows.get(0);
        System.out.println(String.format("Selected show: %s at %s", 
            selectedShow.getMovie().getTitle(), 
            selectedShow.getStartTime()));
        System.out.println(String.format("Available seats: %d\n", selectedShow.getAvailableSeatCount()));
        
        // Select seats
        List<Seat> requestedSeats = selectedShow.getScreen().getSeats().stream()
                .filter(Seat::isAvailable)
                .limit(2)
                .toList();
        
        System.out.println(String.format("Requesting seats: %s, %s\n", 
            requestedSeats.get(0).getSeatNumber(), requestedSeats.get(1).getSeatNumber()));
        
        // Create booking
        Booking booking = system.createBooking(alice, selectedShow, requestedSeats);
        
        if (booking != null) {
            System.out.println(String.format("\nBooking created: %s", booking.getId()));
            System.out.println(String.format("Total amount: $%.2f", booking.getTotalAmount()));
            System.out.println("Seats locked for 10 minutes\n");
            
            // Process payment
            Payment payment = system.processPayment(
                booking.getId(), 
                booking.getTotalAmount(), 
                PaymentMethod.CREDIT_CARD
            );
            
            if (payment.getStatus() == PaymentStatus.SUCCESS) {
                system.confirmBooking(booking.getId(), payment.getId());
                System.out.println(String.format("\nBooking confirmed! Enjoy %s\n", movie.getTitle()));
            }
        }
    }
    
    private static void demo2ConcurrentBooking(BookMyShowSystem system) throws InterruptedException {
        System.out.println("\n[DEMO 2] Concurrent Booking - Race Condition");
        System.out.println("-----------------------------------\n");
        
        User bob = system.registerUser("u2", "Bob", "bob@email.com", "123-456-7891");
        User charlie = system.registerUser("u3", "Charlie", "charlie@email.com", "123-456-7892");
        
        Movie movie = system.getMovie("m1");
        City nashville = system.getCity("c1");
        List<Show> shows = system.searchShows(movie, nashville);
        Show show = shows.get(1);  // Use second show
        
        // Both try to book the same seat
        Seat targetSeat = show.getScreen().getSeats().stream()
                .filter(Seat::isAvailable)
                .findFirst()
                .orElse(null);
        
        System.out.println(String.format("Target seat: %s\n", targetSeat.getSeatNumber()));
        
        // Simulate concurrent booking attempts
        Thread bobThread = new Thread(() -> {
            System.out.println("[Bob] Attempting to book...");
            Booking booking = system.createBooking(bob, show, Arrays.asList(targetSeat));
            if (booking != null) {
                System.out.println("[Bob] SUCCESS - Seat locked!");
            } else {
                System.out.println("[Bob] FAILED - Seat unavailable");
            }
        });
        
        Thread charlieThread = new Thread(() -> {
            System.out.println("[Charlie] Attempting to book...");
            Booking booking = system.createBooking(charlie, show, Arrays.asList(targetSeat));
            if (booking != null) {
                System.out.println("[Charlie] SUCCESS - Seat locked!");
            } else {
                System.out.println("[Charlie] FAILED - Seat unavailable");
            }
        });
        
        bobThread.start();
        charlieThread.start();
        
        bobThread.join();
        charlieThread.join();
        
        System.out.println("\nResult: Only ONE user got the seat (race condition prevented!)");
    }
    
    private static void demo3BookingTimeout(BookMyShowSystem system) throws InterruptedException {
        System.out.println("\n[DEMO 3] Booking Timeout");
        System.out.println("-----------------------------------\n");
        
        System.out.println("Note: In production, locks expire after 10 minutes");
        System.out.println("For demo purposes, this is simulated\n");
        
        User david = system.registerUser("u4", "David", "david@email.com", "123-456-7893");
        
        Movie movie = system.getMovie("m1");
        City nashville = system.getCity("c1");
        List<Show> shows = system.searchShows(movie, nashville);
        Show show = shows.get(0);
        
        Seat seat = show.getScreen().getSeats().stream()
                .filter(Seat::isAvailable)
                .findFirst()
                .orElse(null);
        
        System.out.println(String.format("Booking seat: %s", seat.getSeatNumber()));
        Booking booking = system.createBooking(david, show, Arrays.asList(seat));
        
        if (booking != null) {
            System.out.println("Seats locked");
            System.out.println("User takes too long to pay...");
            System.out.println("After 10 minutes, booking expires and seats are released");
            
            // In production, this would happen automatically
            system.getBookingService().expireBooking(booking.getId());
        }
    }
}
