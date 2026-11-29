
package com.example.finalproject;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;

public class OperationsReport implements Serializable {

    private int reportId;
    private LocalDate reportDate;
    private int totalTrips;
    private String operationalSummary;

    public OperationsReport(int reportId, LocalDate reportDate,
                            int totalTrips, String operationalSummary) {

        this.reportId = reportId;
        this.reportDate = reportDate;
        this.totalTrips = totalTrips;
        this.operationalSummary = operationalSummary;
    }

    public int getReportId() {
        return reportId;
    }

    public void setReportId(int reportId) {
        this.reportId = reportId;
    }

    public LocalDate getReportDate() {
        return reportDate;
    }

    public void setReportDate(LocalDate reportDate) {
        this.reportDate = reportDate;
    }

    public int getTotalTrips() {
        return totalTrips;
    }

    public void setTotalTrips(int totalTrips) {
        this.totalTrips = totalTrips;
    }

    public String getOperationalSummary() {
        return operationalSummary;
    }

    public void setOperationalSummary(String operationalSummary) {
        this.operationalSummary = operationalSummary;
    }

    public void generateDailyReport(LocalDate date,
                                    ArrayList<Trip> trips) {

        reportDate = date;
        totalTrips = trips.size();
        operationalSummary = calculateOperationalTotals(trips);
    }

    public String calculateOperationalTotals(ArrayList<Trip> trips) {

        int scheduledTrips = 0;
        int cancelledTrips = 0;
        int otherTrips = 0;

        String summary = "";

        for (int i = 0; i < trips.size(); i++) {

            String status = trips.get(i).getTripStatus();

            if (status.equalsIgnoreCase("Scheduled")) {
                scheduledTrips++;
            } else if (status.equalsIgnoreCase("Cancelled")) {
                cancelledTrips++;
            } else {
                otherTrips++;
            }
        }

        summary = summary + "Total Trips: " + totalTrips + "\n\n";
        summary = summary + "Scheduled Trips: "
                + scheduledTrips + "\n";

        summary = summary + "Cancelled Trips: "
                + cancelledTrips + "\n";

        summary = summary + "Other Trips: "
                + otherTrips + "\n";

        return summary;
    }
}
