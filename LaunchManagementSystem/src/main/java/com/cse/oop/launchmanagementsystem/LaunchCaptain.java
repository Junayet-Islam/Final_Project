package com.cse.oop.launchmanagementsystem;

import java.time.LocalTime;
import java.util.ArrayList;

public class LaunchCaptain extends User {
    private String licenseNo;
    private int experienceYears;

    public LaunchCaptain(int userID, String name, String phone, String password, String licenseNo, int experienceYears) {
        super(userID, name, phone, password);
        this.licenseNo = licenseNo;
        this.experienceYears = experienceYears;
    }

    @Override
    public String getRole() {
        return "Launch Captain";
    }


    public ArrayList<Trip> viewAssignedTrip() {
        ArrayList<Trip> myTrips = new ArrayList<>();
        ArrayList<Trip> trips = BinFileManager.readAll(BinFileManager.TRIPS_FILE);
        for (Trip trip : trips) {
            if (trip.getCaptainID() == userID) myTrips.add(trip);
        }
        return myTrips;
    }


    public boolean verifyTripDetails(Trip trip) {
        boolean launchFound = BinFileManager.findLaunch(trip.getLaunchID()) != null;
        boolean routeFound = BinFileManager.findRoute(trip.getRouteID()) != null;
        boolean notStarted = trip.getStatus().equals("Scheduled") || trip.getStatus().equals("Verified");

        if (launchFound && routeFound && notStarted) {
            trip.updateStatus("Verified");
            BinFileManager.updateTrip(trip);
            return true;
        }
        return false;
    }

    public boolean performSafetyCheck(SafetyChecklist checklist) {
        boolean passed = checklist.getFailedItems().isEmpty();
        BinFileManager.saveOrUpdateChecklist(checklist);
        return passed;
    }

    public boolean approveSafetyCheck(SafetyChecklist checklist, Trip trip) {
        if (!checklist.approve()) {
            return false;
        }
        BinFileManager.saveOrUpdateChecklist(checklist);
        trip.updateStatus("Ready");
        BinFileManager.updateTrip(trip);
        return true;
    }

    public void verifyPassenger(Passenger passenger) {
        passenger.setVerified(true);
        BinFileManager.updatePassenger(passenger);
    }


    public boolean verifyPassengerAndLoad(Trip trip) {
        Launch launch = BinFileManager.findLaunch(trip.getLaunchID());
        int count = BinFileManager.findPassengersOfTrip(trip.getTripID()).size();
        return launch != null && count <= launch.getCapacity();
    }

    public String recordDeparture(Trip trip, LocalTime actualTime, String ghat, String remarks) {
        if (!trip.getStatus().equals("Ready")) {
            return "Safety check must be approved first (trip status is " + trip.getStatus() + ").";
        }
        trip.setActualDeparture(actualTime);
        trip.updateStatus("Departed");
        BinFileManager.updateTrip(trip);

        int id = BinFileManager.nextId(BinFileManager.STATUS_UPDATES_FILE);
        TripStatusUpdate update = new TripStatusUpdate(id, trip.getTripID(), userID, "Departed", ghat,
                "Departed at " + actualTime + ". " + remarks);
        BinFileManager.appendObject(BinFileManager.STATUS_UPDATES_FILE, update);
        return "";
    }


    public void recordRouteProgress(Trip trip, String ghat, LocalTime arrival, LocalTime departure, String note) {
        String message = "Arrived " + arrival;
        if (departure != null) {
            message = message + ", departed " + departure;
        }
        message = message + ". " + note;

        int id = BinFileManager.nextId(BinFileManager.STATUS_UPDATES_FILE);
        TripStatusUpdate update = new TripStatusUpdate(id, trip.getTripID(), userID, "At Ghat", ghat, message);
        BinFileManager.appendObject(BinFileManager.STATUS_UPDATES_FILE, update);
    }


    public void reportIncident(Incident incident) {
        incident.notifyAuthority();
        BinFileManager.appendObject(BinFileManager.INCIDENTS_FILE, incident);
    }

    public void acknowledgeIncident(Incident incident) {
        incident.acknowledge();
        BinFileManager.updateIncident(incident);
    }

    public String getLicenseNo() {
        return licenseNo;
    }

    public void setLicenseNo(String licenseNo) {
        this.licenseNo = licenseNo;
    }

    public int getExperienceYears() {
        return experienceYears;
    }

    public void setExperienceYears(int experienceYears) {
        this.experienceYears = experienceYears;
    }
}
