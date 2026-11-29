package com.cse.oop.launchmanagementsystem;

import java.io.Serializable;
import java.util.ArrayList;

public class Route implements Serializable {
    private int routeID;
    private String departureGhat;
    private String destinationGhat;
    private ArrayList<String> intermediateGhats;

    public Route(int routeID, String departureGhat, String destinationGhat, ArrayList<String> intermediateGhats) {
        this.routeID = routeID;
        this.departureGhat = departureGhat;
        this.destinationGhat = destinationGhat;
        this.intermediateGhats = intermediateGhats;
    }

    public ArrayList<String> getAllGhats() {
        ArrayList<String> all = new ArrayList<>();
        all.add(departureGhat);
        all.addAll(intermediateGhats);
        all.add(destinationGhat);
        return all;
    }

    public String getNextGhat(String currentGhat) {
        ArrayList<String> all = getAllGhats();
        int index = all.indexOf(currentGhat);
        if (index < 0 || index == all.size() - 1) {
            return null;
        }
        return all.get(index + 1);
    }

    public int getRouteID() {
        return routeID;
    }

    public void setRouteID(int routeID) {
        this.routeID = routeID;
    }

    public String getDepartureGhat() {
        return departureGhat;
    }

    public void setDepartureGhat(String departureGhat) {
        this.departureGhat = departureGhat;
    }

    public String getDestinationGhat() {
        return destinationGhat;
    }

    public void setDestinationGhat(String destinationGhat) {
        this.destinationGhat = destinationGhat;
    }

    public ArrayList<String> getIntermediateGhats() {
        return intermediateGhats;
    }

    public void setIntermediateGhats(ArrayList<String> intermediateGhats) {
        this.intermediateGhats = intermediateGhats;
    }

    @Override
    public String toString() {
        return departureGhat + " -> " + destinationGhat;
    }
}
