package com.cse.oop.launchmanagementsystem;

import java.io.*;
import java.util.ArrayList;


public class BinFileManager {

    public static final String USERS_FILE = "users.bin";
    public static final String LAUNCHES_FILE = "launches.bin";
    public static final String ROUTES_FILE = "routes.bin";
    public static final String TRIPS_FILE = "trips.bin";
    public static final String DUTIES_FILE = "duties.bin";
    public static final String PASSENGERS_FILE = "passengers.bin";
    public static final String CHECKLISTS_FILE = "checklists.bin";
    public static final String INCIDENTS_FILE = "incidents.bin";
    public static final String STATUS_UPDATES_FILE = "statusUpdates.bin";


    public static void appendObject(String fileName, Object object) {
        File file = new File(fileName);
        FileOutputStream fos;
        ObjectOutputStream oos;

        try {
            if (file.exists()) {
                fos = new FileOutputStream(file, true);
                oos = new AppendableObjectOutputStream(fos);
            } else {
                fos = new FileOutputStream(file);
                oos = new ObjectOutputStream(fos);
            }

            oos.writeObject(object);
            oos.close();

        } catch (Exception e) {
            System.out.println("There was a error while saving to bin!");
        }
    }



    public static <T> ArrayList<T> readAll(String fileName) {
        ArrayList<T> list = new ArrayList<>();
        File file = new File(fileName);

        if (!file.exists()) {
            return list;
        }

        try {
            FileInputStream fis = new FileInputStream(file);
            ObjectInputStream ois = new ObjectInputStream(fis);

            try {
                while (true) {
                    list.add((T) ois.readObject());
                }
            } catch (EOFException eof) {

            }
            ois.close();

        } catch (Exception e) {
            System.out.println("There was a error reading from bin!");
        }
        return list;
    }


    public static <T> void rewriteAll(String fileName, ArrayList<T> list) {
        File file = new File(fileName);

        try {
            FileOutputStream fos = new FileOutputStream(file);
            ObjectOutputStream oos = new ObjectOutputStream(fos);
            for (T object : list) {
                oos.writeObject(object);
            }
            oos.close();
        } catch (Exception e) {
            System.out.println("There was a error while saving to bin!");
        }
    }


    public static Trip findTrip(int tripID) {
        ArrayList<Trip> trips = readAll(TRIPS_FILE);
        for (Trip trip : trips) {
            if (trip.getTripID() == tripID) return trip;
        }
        return null;
    }

    public static Launch findLaunch(int launchID) {
        ArrayList<Launch> launches = readAll(LAUNCHES_FILE);
        for (Launch launch : launches) {
            if (launch.getLaunchID() == launchID) return launch;
        }
        return null;
    }

    public static Route findRoute(int routeID) {
        ArrayList<Route> routes = readAll(ROUTES_FILE);
        for (Route route : routes) {
            if (route.getRouteID() == routeID) return route;
        }
        return null;
    }

    public static Passenger findPassengerByTicket(String ticketNo) {
        ArrayList<Passenger> passengers = readAll(PASSENGERS_FILE);
        for (Passenger passenger : passengers) {
            if (passenger.getTicketNo().equalsIgnoreCase(ticketNo.trim())) return passenger;
        }
        return null;
    }

    public static ArrayList<Passenger> findPassengersOfTrip(int tripID) {
        ArrayList<Passenger> result = new ArrayList<>();
        ArrayList<Passenger> passengers = readAll(PASSENGERS_FILE);
        for (Passenger passenger : passengers) {
            if (passenger.getTripID() == tripID) result.add(passenger);
        }
        return result;
    }


    public static void updateTrip(Trip updated) {
        ArrayList<Trip> trips = readAll(TRIPS_FILE);
        for (int i = 0; i < trips.size(); i++) {
            if (trips.get(i).getTripID() == updated.getTripID()) trips.set(i, updated);
        }
        rewriteAll(TRIPS_FILE, trips);
    }

    public static void updatePassenger(Passenger updated) {
        ArrayList<Passenger> passengers = readAll(PASSENGERS_FILE);
        for (int i = 0; i < passengers.size(); i++) {
            if (passengers.get(i).getPassengerID() == updated.getPassengerID()) passengers.set(i, updated);
        }
        rewriteAll(PASSENGERS_FILE, passengers);
    }

    public static void updateDuty(DutyAssignment updated) {
        ArrayList<DutyAssignment> duties = readAll(DUTIES_FILE);
        for (int i = 0; i < duties.size(); i++) {
            if (duties.get(i).getAssignmentID() == updated.getAssignmentID()) duties.set(i, updated);
        }
        rewriteAll(DUTIES_FILE, duties);
    }

    public static void updateIncident(Incident updated) {
        ArrayList<Incident> incidents = readAll(INCIDENTS_FILE);
        for (int i = 0; i < incidents.size(); i++) {
            if (incidents.get(i).getIncidentID() == updated.getIncidentID()) incidents.set(i, updated);
        }
        rewriteAll(INCIDENTS_FILE, incidents);
    }


    public static void saveOrUpdateChecklist(SafetyChecklist checklist) {
        ArrayList<SafetyChecklist> list = readAll(CHECKLISTS_FILE);
        boolean found = false;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getChecklistID() == checklist.getChecklistID()) {
                list.set(i, checklist);
                found = true;
            }
        }
        if (found) {
            rewriteAll(CHECKLISTS_FILE, list);
        } else {
            appendObject(CHECKLISTS_FILE, checklist);
        }
    }


    public static int nextId(String fileName) {
        return readAll(fileName).size() + 1;
    }
}
