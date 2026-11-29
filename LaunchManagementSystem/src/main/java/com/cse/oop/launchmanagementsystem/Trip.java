package com.cse.oop.launchmanagementsystem;

import java.io.Serializable;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

public class Trip implements Serializable {
    private int tripID;
    private int launchID;
    private int routeID;
    private int captainID;
    private LocalDate travelDate;
    private LocalTime departureTime;
    private LocalTime arrivalTime;
    private LocalTime actualDeparture;
    private String status;
    public Trip(int tripID, int launchID, int routeID, int captainID, LocalDate travelDate,
                LocalTime departureTime, LocalTime arrivalTime) {
        this.tripID = tripID;
        this.launchID = launchID;
        this.routeID = routeID;
        this.captainID = captainID;
        this.travelDate = travelDate;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.status = "Scheduled";
    }

    public void updateStatus(String status) {
        this.status = status;
    }

    public long departureDelayMinutes() {
        if (actualDeparture == null) return 0;
        return Duration.between(departureTime, actualDeparture).toMinutes();
    }

    public int getTripID() {
        return tripID;
    }

    public void setTripID(int tripID) {
        this.tripID = tripID;
    }

    public int getLaunchID() {
        return launchID;
    }

    public void setLaunchID(int launchID) {
        this.launchID = launchID;
    }

    public int getRouteID() {
        return routeID;
    }

    public void setRouteID(int routeID) {
        this.routeID = routeID;
    }

    public int getCaptainID() {
        return captainID;
    }

    public void setCaptainID(int captainID) {
        this.captainID = captainID;
    }

    public LocalDate getTravelDate() {
        return travelDate;
    }

    public void setTravelDate(LocalDate travelDate) {
        this.travelDate = travelDate;
    }

    public LocalTime getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(LocalTime departureTime) {
        this.departureTime = departureTime;
    }

    public LocalTime getArrivalTime() {
        return arrivalTime;
    }

    public void setArrivalTime(LocalTime arrivalTime) {
        this.arrivalTime = arrivalTime;
    }

    public LocalTime getActualDeparture() {
        return actualDeparture;
    }

    public void setActualDeparture(LocalTime actualDeparture) {
        this.actualDeparture = actualDeparture;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Trip " + tripID + " (" + travelDate + ", " + status + ")";
    }
}
