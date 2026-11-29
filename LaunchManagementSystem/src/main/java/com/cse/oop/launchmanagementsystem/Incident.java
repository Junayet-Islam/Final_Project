package com.cse.oop.launchmanagementsystem;

import java.io.Serializable;
import java.time.LocalTime;

public class Incident implements Serializable {
    private int incidentID;
    private int tripID;
    private int reportedBy;
    private String category;
    private String severity;
    private String location;
    private LocalTime incidentTime;
    private String description;
    private String affectedArea;
    private String actionTaken;
    private String status;        // Submitted, Notified, Acknowledged
    private String notifiedTo;

    public Incident(int incidentID, int tripID, int reportedBy, String category, String severity,
                    String location, LocalTime incidentTime, String description,
                    String affectedArea, String actionTaken) {
        this.incidentID = incidentID;
        this.tripID = tripID;
        this.reportedBy = reportedBy;
        this.category = category;
        this.severity = severity;
        this.location = location;
        this.incidentTime = incidentTime;
        this.description = description;
        this.affectedArea = affectedArea;
        this.actionTaken = actionTaken;
        this.status = "Submitted";
    }


    public void notifyAuthority() {
        if (category.equals("Fire") || category.equals("Medical Emergency") || severity.equals("Critical")) {
            notifiedTo = "Operations Manager + Coast Guard";
        } else if (severity.equals("High")) {
            notifiedTo = "Operations Manager";
        } else {
            notifiedTo = "Ghat Supervisor";
        }
        status = "Notified";
    }

    public void acknowledge() {
        status = "Acknowledged";
    }

    public int getIncidentID() {
        return incidentID;
    }

    public void setIncidentID(int incidentID) {
        this.incidentID = incidentID;
    }

    public int getTripID() {
        return tripID;
    }

    public void setTripID(int tripID) {
        this.tripID = tripID;
    }

    public int getReportedBy() {
        return reportedBy;
    }

    public void setReportedBy(int reportedBy) {
        this.reportedBy = reportedBy;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public LocalTime getIncidentTime() {
        return incidentTime;
    }

    public void setIncidentTime(LocalTime incidentTime) {
        this.incidentTime = incidentTime;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getAffectedArea() {
        return affectedArea;
    }

    public void setAffectedArea(String affectedArea) {
        this.affectedArea = affectedArea;
    }

    public String getActionTaken() {
        return actionTaken;
    }

    public void setActionTaken(String actionTaken) {
        this.actionTaken = actionTaken;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getNotifiedTo() {
        return notifiedTo;
    }

    public void setNotifiedTo(String notifiedTo) {
        this.notifiedTo = notifiedTo;
    }

    @Override
    public String toString() {
        return "Incident{" + "id=" + incidentID + ", tripID=" + tripID + ", category='" + category + '\''
                + ", severity='" + severity + '\'' + ", status='" + status + '\'' + '}';
    }
}
