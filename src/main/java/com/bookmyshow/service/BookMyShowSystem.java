package com.bookmyshow.service;

import com.bookmyshow.model.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Main BookMyShow System - Singleton pattern.
 * Coordinates all booking operations.
 */
public class BookMyShowSystem {
    private static volatile BookMyShowSystem instance;
    
    private final Map<String, User> users;
    private final Map<String, Movie> movies;
    private final Map<String, City> cities;
    private final List<Theater> theaters;
    
    private final BookingService bookingService;
    private final PaymentService paymentService;
    private final SearchService searchService;
    
    private BookMyShowSystem() {
        this.users = new ConcurrentHashMap<>();
        this.movies = new ConcurrentHashMap<>();
        this.cities = new ConcurrentHashMap<>();
        this.theaters = new ArrayList<>();
        
        this.bookingService = new BookingService();
        this.paymentService = new PaymentService();
        this.searchService = new SearchService();
    }
    
    public static BookMyShowSystem getInstance() {
        if (instance == null) {
            synchronized (BookMyShowSystem.class) {
                if (instance == null) {
                    instance = new BookMyShowSystem();
                }
            }
        }
        return instance;
    }
    
    public static void resetInstance() {
        instance = null;
    }
    
    // User Management
    public User registerUser(String id, String name, String email, String phone) {
        User user = new User(id, name, email, phone);
        users.put(id, user);
        System.out.println(String.format("[User Registered] %s (%s)", name, email));
        return user;
    }
    
    public User getUser(String id) {
        return users.get(id);
    }
    
    // Movie Management
    public Movie addMovie(Movie movie) {
        movies.put(movie.getId(), movie);
        System.out.println(String.format("[Movie Added] %s (%s)", movie.getTitle(), movie.getLanguage()));
        return movie;
    }
    
    public Movie getMovie(String id) {
        return movies.get(id);
    }
    
    public List<Movie> getAllMovies() {
        return new ArrayList<>(movies.values());
    }
    
    // City Management
    public City addCity(City city) {
        cities.put(city.getId(), city);
        return city;
    }
    
    public City getCity(String id) {
        return cities.get(id);
    }
    
    // Theater Management
    public void addTheater(Theater theater) {
        theaters.add(theater);
        System.out.println(String.format("[Theater Added] %s in %s", 
            theater.getName(), theater.getCity().getName()));
    }
    
    public List<Theater> getTheaters() {
        return theaters;
    }
    
    // Search Operations
    public List<Show> searchShows(Movie movie, City city) {
        return searchService.searchShows(movie, city, theaters);
    }
    
    public List<Show> searchShows(Movie movie, City city, LocalDate date) {
        return searchService.searchShows(movie, city, date, theaters);
    }
    
    public List<Movie> searchMoviesByTitle(String title) {
        return searchService.searchMoviesByTitle(title, getAllMovies());
    }
    
    // Booking Operations
    public Booking createBooking(User user, Show show, List<Seat> seats) {
        return bookingService.createBooking(user, show, seats);
    }
    
    public boolean confirmBooking(String bookingId, String paymentId) {
        return bookingService.confirmBooking(bookingId, paymentId);
    }
    
    public void cancelBooking(String bookingId, String userId) {
        bookingService.cancelBooking(bookingId, userId);
    }
    
    public Booking getBooking(String bookingId) {
        return bookingService.getBooking(bookingId);
    }
    
    // Payment Operations
    public Payment processPayment(String bookingId, double amount, PaymentMethod method) {
        return paymentService.processPayment(bookingId, amount, method);
    }
    
    // Services
    public BookingService getBookingService() {
        return bookingService;
    }
    
    public PaymentService getPaymentService() {
        return paymentService;
    }
    
    public SearchService getSearchService() {
        return searchService;
    }
}
