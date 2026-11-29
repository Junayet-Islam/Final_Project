package com.cse.oop.launchmanagementsystem;

import java.io.Serializable;
import java.time.LocalTime;

public class DutyAssignment implements Serializable {
    private int assignmentID;
    private int crewID;
    private int tripID;
    private String dutyRole;
    private LocalTime reportingTime;
    private String status;

    public DutyAssignment(int assignmentID, int crewID, int tripID, String dutyRole, LocalTime reportingTime) {
        this.assignmentID = assignmentID;
        this.crewID = crewID;
        this.tripID = tripID;
        this.dutyRole = dutyRole;
        this.reportingTime = reportingTime;
        this.status = "Assigned";
    }

    public void acknowledge() {
        this.status = "Acknowledged";
    }

    public int getAssignmentID() {
        return assignmentID;
    }

    public void setAssignmentID(int assignmentID) {
        this.assignmentID = assignmentID;
    }

    public int getCrewID() {
        return crewID;
    }

    public void setCrewID(int crewID) {
        this.crewID = crewID;
    }

    public int getTripID() {
        return tripID;
    }

    public void setTripID(int tripID) {
        this.tripID = tripID;
    }

    public String getDutyRole() {
        return dutyRole;
    }

    public void setDutyRole(String dutyRole) {
        this.dutyRole = dutyRole;
    }

    public LocalTime getReportingTime() {
        return reportingTime;
    }

    public void setReportingTime(LocalTime reportingTime) {
        this.reportingTime = reportingTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Duty " + assignmentID + " - Trip " + tripID + " (" + dutyRole + ")";
    }
}
