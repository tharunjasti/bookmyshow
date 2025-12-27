package com.bookmyshow.model;

import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Data
public class Screen {
    private final String id;
    private final String name;
    private final int totalSeats;
    private final List<Seat> seats;
    
    public Screen(String id, String name, int rows, int seatsPerRow) {
        this.id = id;
        this.name = name;
        this.seats = new ArrayList<>();
        this.totalSeats = rows * seatsPerRow;
        
        // Create seats
        for (int row = 0; row < rows; row++) {
            for (int seat = 1; seat <= seatsPerRow; seat++) {
                SeatType type = determineSeatType(row, rows);
                String seatId = String.format("%s-%c%d", id, (char)('A' + row), seat);
                seats.add(new Seat(seatId, row, seat, type));
            }
        }
    }
    
    private SeatType determineSeatType(int row, int totalRows) {
        if (row < 2) {
            return SeatType.VIP;
        } else if (row < 4) {
            return SeatType.PREMIUM;
        } else {
            return SeatType.REGULAR;
        }
    }
    
    public List<Seat> getAvailableSeats() {
        return seats.stream()
                .filter(Seat::isAvailable)
                .toList();
    }
}
