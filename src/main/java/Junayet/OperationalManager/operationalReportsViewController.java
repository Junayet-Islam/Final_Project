
package Junayet.OperationalManager;

import com.example.finalproject.Trip;
import com.example.finalproject.OperationsReport;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;

import java.io.File;
import java.io.FileInputStream;
import java.io.ObjectInputStream;
import java.io.EOFException;

import java.time.LocalDate;
import java.util.ArrayList;

public class operationalReportsViewController {

    @FXML
    private DatePicker operationsReportDatePicker;

    @FXML
    private ComboBox<String> operationsReportCriteriaComboBox;

    @FXML
    private Label operationsReportErrorLabel;

    @FXML
    private Label operationsReportLabel;


    private ArrayList<Trip> tripList = new ArrayList<>();


    @FXML
    public void initialize() {

        operationsReportCriteriaComboBox.getItems().add("All Trips");
        operationsReportCriteriaComboBox.getItems().add("Scheduled Trips");
        operationsReportCriteriaComboBox.getItems().add("Cancelled Trips");

        operationsReportCriteriaComboBox.setValue("All Trips");

        loadTrips();
    }


    // Load Trip records

    private void loadTrips() {

        tripList.clear();

        File file = new File("Trips.bin");

        if (!file.exists()) {
            return;
        }

        try {

            ObjectInputStream input =
                    new ObjectInputStream(new FileInputStream(file));

            while (true) {

                Trip trip = (Trip) input.readObject();

                tripList.add(trip);
            }

        } catch (EOFException e) {
            // End of file reached

        } catch (Exception e) {

            operationsReportErrorLabel.setText(
                    "Error loading trip records.");
        }
    }


    // Generate daily operations report

    @FXML
    public void generateOperationsReportButton() {

        operationsReportErrorLabel.setText("");
        operationsReportLabel.setText("");

        LocalDate selectedDate =
                operationsReportDatePicker.getValue();

        String selectedCriteria =
                operationsReportCriteriaComboBox.getValue();

        if (selectedDate == null) {

            operationsReportErrorLabel.setText(
                    "Please select a report date.");
            return;
        }

        if (selectedCriteria == null) {

            operationsReportErrorLabel.setText(
                    "Please select report criteria.");
            return;
        }

        // Retrieve trips for the selected date

        ArrayList<Trip> dailyTrips = new ArrayList<>();

        for (int i = 0; i < tripList.size(); i++) {

            Trip trip = tripList.get(i);

            if (trip.getTripSchedule().getDepartureDate()
                    .equals(selectedDate)) {

                dailyTrips.add(trip);
            }
        }

        // Apply selected report criteria

        ArrayList<Trip> filteredTrips = new ArrayList<>();

        for (int i = 0; i < dailyTrips.size(); i++) {

            Trip trip = dailyTrips.get(i);

            if (selectedCriteria.equals("All Trips")) {

                filteredTrips.add(trip);

            } else if (selectedCriteria.equals("Scheduled Trips")
                    && trip.getTripStatus()
                    .equalsIgnoreCase("Scheduled")) {

                filteredTrips.add(trip);

            } else if (selectedCriteria.equals("Cancelled Trips")
                    && trip.getTripStatus()
                    .equalsIgnoreCase("Cancelled")) {

                filteredTrips.add(trip);
            }
        }

        // Generate a report ID

        int reportID =
                100000 + (int) (Math.random() * 900000);

        // Create and generate the report

        OperationsReport report = new OperationsReport(
                reportID,
                selectedDate,
                filteredTrips.size(),
                ""
        );

        report.generateDailyReport(selectedDate, filteredTrips);

        // Display the report

        String reportText = "";

        reportText = reportText + "DAILY OPERATIONS REPORT\n\n";

        reportText = reportText + "Report ID: "
                + report.getReportId() + "\n";

        reportText = reportText + "Report Date: "
                + report.getReportDate() + "\n";

        reportText = reportText + "Report Criteria: "
                + selectedCriteria + "\n\n";

        reportText = reportText
                + report.getOperationalSummary();

        operationsReportLabel.setText(reportText);

        if (filteredTrips.isEmpty()) {

            operationsReportErrorLabel.setText(
                    "No trips found for the selected date and criteria.");

        } else {

            operationsReportErrorLabel.setText(
                    "Daily operations report generated successfully.");
        }
    }

}
