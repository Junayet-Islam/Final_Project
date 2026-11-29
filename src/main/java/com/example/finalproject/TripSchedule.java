
package com.example.finalproject;

import java.io.Serializable;
import java.time.LocalDate;

public class TripSchedule implements Serializable {

    private int scheduleID;
    private LocalDate departureDate;
    private String departureTime;
    private String expectedArrivalTime;
    private Launch launch;
    private Route route;

    public TripSchedule(int scheduleID, LocalDate departureDate,
                        String departureTime, String expectedArrivalTime,
                        Launch launch, Route route) {

        this.scheduleID = scheduleID;
        this.departureDate = departureDate;
        this.departureTime = departureTime;
        this.expectedArrivalTime = expectedArrivalTime;
        this.launch = launch;
        this.route = route;
    }

    public int getScheduleID() {
        return scheduleID;
    }

    public void setScheduleID(int scheduleID) {
        this.scheduleID = scheduleID;
    }

    public LocalDate getDepartureDate() {
        return departureDate;
    }

    public void setDepartureDate(LocalDate departureDate) {
        this.departureDate = departureDate;
    }

    public String getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(String departureTime) {
        this.departureTime = departureTime;
    }

    public String getExpectedArrivalTime() {
        return expectedArrivalTime;
    }

    public void setExpectedArrivalTime(String expectedArrivalTime) {
        this.expectedArrivalTime = expectedArrivalTime;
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

    public boolean createSchedule() {
        if (launch == null || route == null || departureDate == null) {
            return false;
        }

        return true;
    }

    public boolean updateSchedule(Launch launch, Route route,
                                  LocalDate departureDate,
                                  String departureTime,
                                  String expectedArrivalTime) {

        if (launch == null || route == null || departureDate == null) {
            return false;
        }

        this.launch = launch;
        this.route = route;
        this.departureDate = departureDate;
        this.departureTime = departureTime;
        this.expectedArrivalTime = expectedArrivalTime;

        return true;
    }

    public boolean checkScheduleConflict(
            java.util.ArrayList<TripSchedule> scheduleList) {

        for (int i = 0; i < scheduleList.size(); i++) {
            TripSchedule existing = scheduleList.get(i);

            if (existing.getScheduleID() != scheduleID
                    && existing.getLaunch() != null
                    && existing.getDepartureDate() != null
                    && existing.getDepartureTime() != null
                    && existing.getLaunch().getLaunchID()
                    == launch.getLaunchID()
                    && existing.getDepartureDate().equals(departureDate)
                    && existing.getDepartureTime().equals(departureTime)) {

                return true;
            }
        }

        return false;
    }

    public String getLaunchName() {
        return launch.getLaunchName();
    }

    public String getRouteName() {
        return route.getDepartureGhat() + " - "
                + route.getDestinationGhat();
    }
}
