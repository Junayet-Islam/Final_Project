package com.example.finalproject;

import java.io.Serializable;

public class Launch implements Serializable {

    private int launchID;
    private String launchName;
    private int capacity;
    private String operationalStatus;

    public Launch(int launchID, String launchName, int capacity,
                  String operationalStatus) {
        this.launchID = launchID;
        this.launchName = launchName;
        this.capacity = capacity;
        this.operationalStatus = operationalStatus;
    }

    public int getLaunchID() {
        return launchID;
    }

    public void setLaunchID(int launchID) {
        this.launchID = launchID;
    }

    public String getLaunchName() {
        return launchName;
    }

    public void setLaunchName(String launchName) {
        this.launchName = launchName;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public String getOperationalStatus() {
        return operationalStatus;
    }

    public void setOperationalStatus(String operationalStatus) {
        this.operationalStatus = operationalStatus;
    }

    @Override
    public String toString() {
        return "Launch{" +
                "launchID=" + launchID +
                ", launchName='" + launchName + '\'' +
                ", capacity=" + capacity +
                ", operationalStatus='" + operationalStatus + '\'' +
                '}';
    }
}