
package Junayet.SystemAdministration;

import com.example.finalproject.SystemRecord;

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

public class generateReportViewController {

    @FXML
    private ComboBox<String> generateReportTypeComboBox;

    @FXML
    private DatePicker filterGenerateRecordStartDateDatePicker;

    @FXML
    private DatePicker filterGenerateRecordEndDateDatePicker;

    @FXML
    private Label errorLabel;

    @FXML
    private Label generateReportLabel;

    private File recordFile = new File("SystemRecords.bin");


    @FXML
    public void initialize() {

        generateReportTypeComboBox.getItems().add("All Records");
        generateReportTypeComboBox.getItems().add("User");
        generateReportTypeComboBox.getItems().add("Launch");
        generateReportTypeComboBox.getItems().add("Route");
        generateReportTypeComboBox.getItems().add("Trip");
        generateReportTypeComboBox.getItems().add("Booking");
        generateReportTypeComboBox.getItems().add("Transaction");

        generateReportTypeComboBox.setValue("All Records");

        generateReportLabel.setText("Your generated report will appear here.");

    }


    @FXML
    public void handleGenerateReportButtonOnAction() {

        errorLabel.setText("");
        generateReportLabel.setText("");

        String selectedType = generateReportTypeComboBox.getValue();

        LocalDate startDate = filterGenerateRecordStartDateDatePicker.getValue();

        LocalDate endDate = filterGenerateRecordEndDateDatePicker.getValue();



        if (selectedType == null) {
            errorLabel.setText("Please select a report type.");
            return;
        }


        if (startDate == null || endDate == null) {

            errorLabel.setText("Please select both start and end dates.");
            return;
        }

        if (startDate.isAfter(endDate)) {
            errorLabel.setText("Start date cannot be after end date.");
            return;

        }

        ArrayList<SystemRecord> allRecords = new ArrayList<>();

        if (recordFile.exists() && recordFile.length() > 0) {
            try {

                FileInputStream fis = new FileInputStream(recordFile);
                ObjectInputStream ois = new ObjectInputStream(fis);

                while (true) {

                    try {
                        SystemRecord record = (SystemRecord) ois.readObject();
                        allRecords.add(record);
                    } catch (EOFException e) {
                        break;
                    }
                }
                ois.close();
            } catch (Exception e) {
                errorLabel.setText("Unable to read system records.");
                e.printStackTrace();
                return;
            }
        }


        ArrayList<SystemRecord> filteredRecords = new ArrayList<>();

        for (int i = 0; i < allRecords.size(); i++) {
            SystemRecord record = allRecords.get(i);

            boolean matchesType = false;
            boolean matchesDate = false;

            if (selectedType.equals("All Records")) {
                matchesType = true;
            } else if (record.getRecordType().equalsIgnoreCase(selectedType)) {
                matchesType = true;
            }

            if (!record.getRecordDate().isBefore(startDate) && !record.getRecordDate().isAfter(endDate)) {
                matchesDate = true;
            }


            if (matchesType && matchesDate) {
                filteredRecords.add(record);
            }
        }


        if (filteredRecords.isEmpty()) {
            errorLabel.setText("No records found for the selected criteria.");
            generateReportLabel.setText(
                    "SYSTEM REPORT\n" +
                            "Report Type: " + selectedType + "\n" +
                            "Start Date: " + startDate + "\n" +
                            "End Date: " + endDate + "\n" +
                            "Total Records: 0"
            );
            return;
        }


        String report = "";
        report = report + "SYSTEM REPORT\n\n";
        report = report + "Report Type: " + selectedType + "\n";
        report = report + "Start Date: " + startDate + "\n";
        report = report + "End Date: " + endDate + "\n";
        report = report + "Total Records: " + filteredRecords.size() + "\n\n";
        report = report + "RECORD DETAILS\n";


        for (int i = 0; i < filteredRecords.size(); i++) {

            SystemRecord record = filteredRecords.get(i);
            report = report + "\nRecord ID: " + record.getRecordID();
            report = report + "\nRecord Type: " + record.getRecordType();
            report = report + "\nDescription: " + record.getRecordDescription();
            report = report + "\nDate: " + record.getRecordDate();
            report = report + "\n--------------------------\n";
        }


        generateReportLabel.setText(report);
        errorLabel.setText("Report generated successfully.");

    }

}
