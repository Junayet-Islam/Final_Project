package com.cse.oop.launchmanagementsystem;

import java.io.Serializable;

public class Launch implements Serializable {
    private int launchID;
    private String launchName;
    private int capacity;

    public Launch(int launchID, String launchName, int capacity) {
        this.launchID = launchID;
        this.launchName = launchName;
        this.capacity = capacity;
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

    @Override
    public String toString() {
        return launchName + " (ID " + launchID + ")";
    }
}
