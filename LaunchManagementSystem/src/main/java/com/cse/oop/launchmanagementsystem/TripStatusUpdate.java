package com.cse.oop.launchmanagementsystem;

import java.io.Serializable;
import java.time.LocalDateTime;

public class TripStatusUpdate implements Serializable {
    private int updateID;
    private int tripID;
    private int submittedBy;
    private String tripStatus;
    private String currentGhat;
    private String message;
    private LocalDateTime timestamp;

    public TripStatusUpdate(int updateID, int tripID, int submittedBy, String tripStatus,
                            String currentGhat, String message) {
        this.updateID = updateID;
        this.tripID = tripID;
        this.submittedBy = submittedBy;
        this.tripStatus = tripStatus;
        this.currentGhat = currentGhat;
        this.message = message;
        this.timestamp = LocalDateTime.now().withNano(0);
    }

    public int getUpdateID() {
        return updateID;
    }

    public void setUpdateID(int updateID) {
        this.updateID = updateID;
    }

    public int getTripID() {
        return tripID;
    }

    public void setTripID(int tripID) {
        this.tripID = tripID;
    }

    public int getSubmittedBy() {
        return submittedBy;
    }

    public void setSubmittedBy(int submittedBy) {
        this.submittedBy = submittedBy;
    }

    public String getTripStatus() {
        return tripStatus;
    }

    public void setTripStatus(String tripStatus) {
        this.tripStatus = tripStatus;
    }

    public String getCurrentGhat() {
        return currentGhat;
    }

    public void setCurrentGhat(String currentGhat) {
        this.currentGhat = currentGhat;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return "TripStatusUpdate{" + "tripID=" + tripID + ", status='" + tripStatus + '\''
                + ", ghat='" + currentGhat + '\'' + ", time=" + timestamp + '}';
    }
}
