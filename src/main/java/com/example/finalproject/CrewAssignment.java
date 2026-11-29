
package com.example.finalproject;

import java.io.Serializable;
import java.util.ArrayList;

public class CrewAssignment implements Serializable {

    private int assignmentId;
    private int captainId;
    private ArrayList<Integer> crewMemberIds;
    private String assignmentStatus;

    // Association with the selected scheduled trip
    private int scheduleId;

    // Display information for the TableView
    private String tripName;
    private String captainName;
    private String crewMembersName;

    public CrewAssignment(int assignmentId, int scheduleId,
                          int captainId, ArrayList<Integer> crewMemberIds,
                          String assignmentStatus, String tripName,
                          String captainName, String crewMembersName) {

        this.assignmentId = assignmentId;
        this.scheduleId = scheduleId;
        this.captainId = captainId;
        this.crewMemberIds = crewMemberIds;
        this.assignmentStatus = assignmentStatus;
        this.tripName = tripName;
        this.captainName = captainName;
        this.crewMembersName = crewMembersName;
    }

    public int getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(int assignmentId) {
        this.assignmentId = assignmentId;
    }

    public int getScheduleId() {
        return scheduleId;
    }

    public void setScheduleId(int scheduleId) {
        this.scheduleId = scheduleId;
    }

    public int getCaptainId() {
        return captainId;
    }

    public void setCaptainId(int captainId) {
        this.captainId = captainId;
    }

    public ArrayList<Integer> getCrewMemberIds() {
        return crewMemberIds;
    }

    public void setCrewMemberIds(ArrayList<Integer> crewMemberIds) {
        this.crewMemberIds = crewMemberIds;
    }

    public String getAssignmentStatus() {
        return assignmentStatus;
    }

    public void setAssignmentStatus(String assignmentStatus) {
        this.assignmentStatus = assignmentStatus;
    }

    public String getTripName() {
        return tripName;
    }

    public String getCaptainName() {
        return captainName;
    }

    public String getCrewMembersName() {
        return crewMembersName;
    }

    public boolean checkAvailability() {
        if (captainId <= 0 || crewMemberIds == null
                || crewMemberIds.isEmpty()) {
            return false;
        }

        return true;
    }

    public boolean assignStaff() {
        if (checkAvailability()) {
            assignmentStatus = "Assigned";
            return true;
        }

        return false;
    }
}
