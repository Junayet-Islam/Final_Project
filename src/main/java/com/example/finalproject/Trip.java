
package com.example.finalproject;

import java.io.Serializable;

public class Trip implements Serializable {

    private int tripID;
    private String tripStatus;
    private String cancellationStatus;
    private TripSchedule tripSchedule;

    public Trip(int tripID, String tripStatus, String cancellationStatus,
                TripSchedule tripSchedule) {

        this.tripID = tripID;
        this.tripStatus = tripStatus;
        this.cancellationStatus = cancellationStatus;
        this.tripSchedule = tripSchedule;
    }

    public int getTripID() {
        return tripID;
    }

    public void setTripID(int tripID) {
        this.tripID = tripID;
    }

    public String getTripStatus() {
        return tripStatus;
    }

    public void setTripStatus(String tripStatus) {
        this.tripStatus = tripStatus;
    }

    public String getCancellationStatus() {
        return cancellationStatus;
    }

    public void setCancellationStatus(String cancellationStatus) {
        this.cancellationStatus = cancellationStatus;
    }

    public TripSchedule getTripSchedule() {
        return tripSchedule;
    }

    public void setTripSchedule(TripSchedule tripSchedule) {
        this.tripSchedule = tripSchedule;
    }

    public void modifyTrip(TripSchedule updatedSchedule) {
        this.tripSchedule = updatedSchedule;
        this.tripStatus = "Scheduled";
    }

    public void cancelTrip() {
        this.tripStatus = "Cancelled";
        this.cancellationStatus = "Cancelled";
    }

    public void updateStatus(String status) {
        this.tripStatus = status;
    }

    // Display methods for the Trip Management TableView

    public String getLaunchName() {
        return tripSchedule.getLaunchName();
    }

    public String getRouteName() {
        return tripSchedule.getRouteName();
    }

    public String getDepartureDate() {
        return tripSchedule.getDepartureDate().toString();
    }
}
