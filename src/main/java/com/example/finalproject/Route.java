
package com.example.finalproject;

import java.io.Serializable;

public class Route implements Serializable {

    private int routeID;
    private String departureGhat;
    private String destinationGhat;
    private String intermediateGhats;

    public Route(int routeID, String departureGhat,
                 String destinationGhat, String intermediateGhats) {
        this.routeID = routeID;
        this.departureGhat = departureGhat;
        this.destinationGhat = destinationGhat;
        this.intermediateGhats = intermediateGhats;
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

    public String getIntermediateGhats() {
        return intermediateGhats;
    }

    public void setIntermediateGhats(String intermediateGhats) {
        this.intermediateGhats = intermediateGhats;
    }

    @Override
    public String toString() {
        return "Route{" +
                "routeID=" + routeID +
                ", departureGhat='" + departureGhat + '\'' +
                ", destinationGhat='" + destinationGhat + '\'' +
                ", intermediateGhats='" + intermediateGhats + '\'' +
                '}';
    }
}
