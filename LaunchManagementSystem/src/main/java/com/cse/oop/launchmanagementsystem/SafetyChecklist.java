package com.cse.oop.launchmanagementsystem;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;


public class SafetyChecklist implements Serializable {
    public static final int MIN_LIFE_JACKETS = 50;
    public static final int MIN_LIFEBUOYS = 4;

    private int checklistID;
    private int tripID;
    private int submittedBy;
    private String checklistType;
    private String area;
    private int lifeJacketCount;
    private int lifebuoyCount;
    private LinkedHashMap<String, String> equipmentStatus = new LinkedHashMap<>();
    private String issueDescription;
    private String overallStatus;   // Pending, Failed, Passed, Approved

    public SafetyChecklist(int checklistID, int tripID, int submittedBy, String checklistType, String area) {
        this.checklistID = checklistID;
        this.tripID = tripID;
        this.submittedBy = submittedBy;
        this.checklistType = checklistType;
        this.area = area;
        this.overallStatus = "Pending";
    }

    public void setItem(String item, String status) {
        equipmentStatus.put(item, status);
    }

    public ArrayList<String> getFailedItems() {
        ArrayList<String> failed = new ArrayList<>();
        for (String item : equipmentStatus.keySet()) {
            String status = equipmentStatus.get(item);
            if (status == null) {
                failed.add(item + ": not checked");
            } else if (!status.equals("OK")) {
                failed.add(item + ": " + status);
            }
        }
        if (checklistType.equals("CAPTAIN")) {
            if (lifeJacketCount < MIN_LIFE_JACKETS) {
                failed.add("Life jackets: only " + lifeJacketCount + " (minimum " + MIN_LIFE_JACKETS + ")");
            }
            if (lifebuoyCount < MIN_LIFEBUOYS) {
                failed.add("Lifebuoys: only " + lifebuoyCount + " (minimum " + MIN_LIFEBUOYS + ")");
            }
        }
        if (failed.isEmpty()) {
            overallStatus = "Passed";
        } else {
            overallStatus = "Failed";
        }
        return failed;
    }

    public boolean approve() {
        if (!getFailedItems().isEmpty()) {
            return false;
        }
        overallStatus = "Approved";
        return true;
    }

    public int getChecklistID() {
        return checklistID;
    }

    public void setChecklistID(int checklistID) {
        this.checklistID = checklistID;
    }

    public int getTripID() {
        return tripID;
    }

    public void setTripID(int tripID) {
        this.tripID = tripID;
    }

    public int getSubmittedBy() {
        return submittedBy;
    }

    public void setSubmittedBy(int submittedBy) {
        this.submittedBy = submittedBy;
    }

    public String getChecklistType() {
        return checklistType;
    }

    public void setChecklistType(String checklistType) {
        this.checklistType = checklistType;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public int getLifeJacketCount() {
        return lifeJacketCount;
    }

    public void setLifeJacketCount(int lifeJacketCount) {
        this.lifeJacketCount = lifeJacketCount;
    }

    public int getLifebuoyCount() {
        return lifebuoyCount;
    }

    public void setLifebuoyCount(int lifebuoyCount) {
        this.lifebuoyCount = lifebuoyCount;
    }

    public LinkedHashMap<String, String> getEquipmentStatus() {
        return equipmentStatus;
    }

    public String getIssueDescription() {
        return issueDescription;
    }

    public void setIssueDescription(String issueDescription) {
        this.issueDescription = issueDescription;
    }

    public String getOverallStatus() {
        return overallStatus;
    }

    public void setOverallStatus(String overallStatus) {
        this.overallStatus = overallStatus;
    }

    @Override
    public String toString() {
        return "SafetyChecklist{" + "id=" + checklistID + ", tripID=" + tripID + ", type='" + checklistType
                + '\'' + ", area='" + area + '\'' + ", status='" + overallStatus + '\'' + '}';
    }
}
