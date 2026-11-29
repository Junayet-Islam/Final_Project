
package com.example.finalproject;

import java.io.Serializable;

public class BookingStatus implements Serializable {

    private int totalBookings;
    private int passengerCount;
    private int bookedSeats;
    private int availableSeats;

    public BookingStatus(int totalBookings, int passengerCount,
                         int bookedSeats, int availableSeats) {

        this.totalBookings = totalBookings;
        this.passengerCount = passengerCount;
        this.bookedSeats = bookedSeats;
        this.availableSeats = availableSeats;
    }

    public int getTotalBookings() {
        return totalBookings;
    }

    public void setTotalBookings(int totalBookings) {
        this.totalBookings = totalBookings;
    }

    public int getPassengerCount() {
        return passengerCount;
    }

    public void setPassengerCount(int passengerCount) {
        this.passengerCount = passengerCount;
    }

    public int getBookedSeats() {
        return bookedSeats;
    }

    public void setBookedSeats(int bookedSeats) {
        this.bookedSeats = bookedSeats;
    }

    public int getAvailableSeats() {
        return availableSeats;
    }

    public void setAvailableSeats(int availableSeats) {
        this.availableSeats = availableSeats;
    }
}
