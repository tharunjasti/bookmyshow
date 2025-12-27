package com.bookmyshow;

import com.bookmyshow.model.*;
import com.bookmyshow.service.BookMyShowSystem;
import org.junit.jupiter.api.*;
import static org.assertj.core.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

class BookMyShowSystemTest {
    private BookMyShowSystem system;
    private User user;
    private Movie movie;
    private Theater theater;
    private Show show;
    
    @BeforeEach
    void setUp() {
        BookMyShowSystem.resetInstance();
        system = BookMyShowSystem.getInstance();
        
        // Setup test data
        City city = new City("c1", "Test City", "Test State");
        system.addCity(city);
        
        user = system.registerUser("u1", "Test User", "test@email.com", "123-456-7890");
        
        movie = new Movie("m1", "Test Movie", "Description", 120, 
            "English", Arrays.asList("Action"), 8.0);
        system.addMovie(movie);
        
        theater = new Theater("t1", "Test Theater", "123 Test St", city);
        Screen screen = new Screen("s1", "Screen 1", 5, 8);
        theater.addScreen(screen);
        
        show = new Show("sh1", movie, screen, LocalDateTime.now().plusHours(2));
        theater.addShow(show);
        
        system.addTheater(theater);
    }
    
    @Test
    @DisplayName("Should create booking successfully")
    void shouldCreateBooking() {
        List<Seat> seats = show.getScreen().getSeats().stream()
                .filter(Seat::isAvailable)
                .limit(2)
                .toList();
        
        Booking booking = system.createBooking(user, show, seats);
        
        assertThat(booking).isNotNull();
        assertThat(booking.getSeats()).hasSize(2);
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.PENDING);
        assertThat(booking.getTotalAmount()).isGreaterThan(0);
    }
    
    @Test
    @DisplayName("Should prevent concurrent booking of same seat")
    void shouldPreventConcurrentBooking() throws InterruptedException {
        Seat seat = show.getScreen().getSeats().stream()
                .filter(Seat::isAvailable)
                .findFirst()
                .orElse(null);
        
        User user2 = system.registerUser("u2", "User 2", "user2@email.com", "123-456-7891");
        
        Booking[] bookings = new Booking[2];
        
        Thread t1 = new Thread(() -> {
            bookings[0] = system.createBooking(user, show, Arrays.asList(seat));
        });
        
        Thread t2 = new Thread(() -> {
            bookings[1] = system.createBooking(user2, show, Arrays.asList(seat));
        });
        
        t1.start();
        t2.start();
        t1.join();
        t2.join();
        
        // Exactly one booking should succeed
        long successCount = Arrays.stream(bookings)
                .filter(b -> b != null)
                .count();
        
        assertThat(successCount).isEqualTo(1);
    }
    
    @Test
    @DisplayName("Should confirm booking after payment")
    void shouldConfirmBookingAfterPayment() {
        List<Seat> seats = show.getScreen().getSeats().stream()
                .filter(Seat::isAvailable)
                .limit(1)
                .toList();
        
        Booking booking = system.createBooking(user, show, seats);
        
        Payment payment = system.processPayment(
            booking.getId(), 
            booking.getTotalAmount(), 
            PaymentMethod.CREDIT_CARD
        );
        
        if (payment.getStatus() == PaymentStatus.SUCCESS) {
            boolean confirmed = system.confirmBooking(booking.getId(), payment.getId());
            
            assertThat(confirmed).isTrue();
            assertThat(booking.getStatus()).isEqualTo(BookingStatus.CONFIRMED);
            assertThat(seats.get(0).getStatus()).isEqualTo(SeatStatus.BOOKED);
        }
    }
    
    @Test
    @DisplayName("Should release seats on cancellation")
    void shouldReleaseSeatsOnCancellation() {
        List<Seat> seats = show.getScreen().getSeats().stream()
                .filter(Seat::isAvailable)
                .limit(2)
                .toList();
        
        Booking booking = system.createBooking(user, show, seats);
        
        system.cancelBooking(booking.getId(), user.getId());
        
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.CANCELLED);
        assertThat(seats.get(0).isAvailable()).isTrue();
        assertThat(seats.get(1).isAvailable()).isTrue();
    }
    
    @Test
    @DisplayName("Should search shows by movie and city")
    void shouldSearchShows() {
        City city = system.getCity("c1");
        List<Show> shows = system.searchShows(movie, city);
        
        assertThat(shows).isNotEmpty();
        assertThat(shows.get(0).getMovie().getId()).isEqualTo(movie.getId());
    }
    
    @Test
    @DisplayName("Should calculate total amount correctly")
    void shouldCalculateTotalAmount() {
        List<Seat> seats = show.getScreen().getSeats().stream()
                .filter(Seat::isAvailable)
                .limit(3)
                .toList();
        
        Booking booking = system.createBooking(user, show, seats);
        
        double expectedAmount = seats.stream()
                .mapToDouble(seat -> show.getPrice(seat.getType()))
                .sum();
        
        assertThat(booking.getTotalAmount()).isEqualTo(expectedAmount);
    }
}
