
package com.example.finalproject;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;

public class LaunchRouteAssignment implements Serializable {

    private int assignmentId;
    private LocalDate assignedDate;
    private String status;

    // Associations with Launch and Route
    private Launch launch;
    private Route route;

    public LaunchRouteAssignment(int assignmentId, LocalDate assignedDate,
                                 String status, Launch launch, Route route) {

        this.assignmentId = assignmentId;
        this.assignedDate = assignedDate;
        this.status = status;
        this.launch = launch;
        this.route = route;
    }

    public int getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(int assignmentId) {
        this.assignmentId = assignmentId;
    }

    public LocalDate getAssignedDate() {
        return assignedDate;
    }

    public void setAssignedDate(LocalDate assignedDate) {
        this.assignedDate = assignedDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Launch getLaunch() {
        return launch;
    }

    public void setLaunch(Launch launch) {
        this.launch = launch;
    }

    public Route getRoute() {
        return route;
    }

    public void setRoute(Route route) {
        this.route = route;
    }

    // UML method: assignLaunch()
    public boolean assignLaunch() {

        if (launch == null || route == null) {
            return false;
        }

        return true;
    }

    // UML method: checkConflict()
    public boolean checkConflict(
            ArrayList<LaunchRouteAssignment> assignmentList) {

        for (int i = 0; i < assignmentList.size(); i++) {

            LaunchRouteAssignment existingAssignment =
                    assignmentList.get(i);

            if (existingAssignment.getLaunch().getLaunchID()
                    == launch.getLaunchID()
                    && existingAssignment.getAssignedDate().equals(assignedDate)
                    && existingAssignment.getStatus().equalsIgnoreCase("Assigned")) {

                return true;
            }
        }

        return false;
    }

    // UML method: confirm()
    public boolean confirm() {

        if (assignLaunch()) {
            status = "Assigned";
            return true;
        }

        return false;
    }

    // Display values in the TableView
    public String getLaunchName() {
        return launch.getLaunchName();
    }

    public String getRouteName() {
        return route.getDepartureGhat() + " - "
                + route.getDestinationGhat();
    }
}
