
package Junayet.SystemAdministration;

import com.example.finalproject.SystemRecord;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import javafx.fxml.FXML;

import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import java.time.LocalDate;

import java.util.ArrayList;

public class systemRecordsViewController {

    @FXML
    private ComboBox<String> recordTypeComboBox;

    @FXML
    private DatePicker filterRecordStartDateDatePicker;

    @FXML
    private DatePicker filterRecordEndDateDatePicker;

    @FXML
    private Label errorMessageLabel;

    @FXML
    private TableView<SystemRecord> recordsTableVIew;

    @FXML
    private TableColumn<SystemRecord, Integer> recordIDTC;

    @FXML
    private TableColumn<SystemRecord, String> recordTypeTC;

    @FXML
    private TableColumn<SystemRecord, String> recordDescriptionTC;

    @FXML
    private TableColumn<SystemRecord, LocalDate> recordDateTC;

    @FXML
    private Label recordSummeryLabel;

    private ArrayList<SystemRecord> allRecords = new ArrayList<>();

    private ObservableList<SystemRecord> recordList =
            FXCollections.observableArrayList();

    private File recordFile = new File("SystemRecords.bin");


    @FXML
    public void initialize() {

        recordTypeComboBox.setItems(
                FXCollections.observableArrayList(
                        "All Records",
                        "User",
                        "Launch",
                        "Route",
                        "Trip",
                        "Booking",
                        "Transaction"
                )
        );

        recordTypeComboBox.setValue("All Records");

        recordIDTC.setCellValueFactory(
                new PropertyValueFactory<>("recordID")
        );

        recordTypeTC.setCellValueFactory(
                new PropertyValueFactory<>("recordType")
        );

        recordDescriptionTC.setCellValueFactory(
                new PropertyValueFactory<>("recordDescription")
        );

        recordDateTC.setCellValueFactory(
                new PropertyValueFactory<>("recordDate")
        );

        recordsTableVIew.setItems(recordList);

        loadRecords();

        recordsTableVIew.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldRecord, selectedRecord) -> {

                    if (selectedRecord != null) {

                        recordSummeryLabel.setText(
                                "Record ID: " + selectedRecord.getRecordID() +
                                        "\nRecord Type: " + selectedRecord.getRecordType() +
                                        "\nDescription: " + selectedRecord.getRecordDescription() +
                                        "\nDate: " + selectedRecord.getRecordDate()
                        );
                    }
                });

    }


    private void loadRecords() {

        allRecords.clear();

        if (!recordFile.exists() || recordFile.length() == 0) {
            recordList.clear();
            return;
        }

        try {

            FileInputStream fis = new FileInputStream(recordFile);
            ObjectInputStream ois = new ObjectInputStream(fis);

            while (true) {

                try {

                    SystemRecord record = (SystemRecord) ois.readObject();

                    allRecords.add(record);

                } catch (java.io.EOFException e) {
                    break;
                }

            }

            ois.close();

            recordList.setAll(allRecords);

        } catch (Exception e) {

            errorMessageLabel.setText("Unable to load system records.");
            e.printStackTrace();

        }

    }


    @FXML
    public void handleRecordSearchButtonOnAction() {

        errorMessageLabel.setText("");
        recordSummeryLabel.setText("");

        String selectedType = recordTypeComboBox.getValue();

        LocalDate startDate =
                filterRecordStartDateDatePicker.getValue();

        LocalDate endDate =
                filterRecordEndDateDatePicker.getValue();


        if (selectedType == null) {

            errorMessageLabel.setText("Please select a record type.");
            return;

        }

        if (startDate == null || endDate == null) {

            errorMessageLabel.setText("Please select both start and end dates.");
            return;

        }

        if (startDate.isAfter(endDate)) {

            errorMessageLabel.setText("Start date cannot be after end date.");
            return;

        }


        ObservableList<SystemRecord> filteredRecords =
                FXCollections.observableArrayList();


        for (SystemRecord record : allRecords) {

            boolean matchesType =
                    selectedType.equals("All Records") ||
                            record.getRecordType().equalsIgnoreCase(selectedType);

            boolean matchesDate =
                    !record.getRecordDate().isBefore(startDate) &&
                            !record.getRecordDate().isAfter(endDate);


            if (matchesType && matchesDate) {

                filteredRecords.add(record);

            }

        }


        recordList.setAll(filteredRecords);

        if (filteredRecords.isEmpty()) {

            errorMessageLabel.setText("No matching records found.");

        } else {

            errorMessageLabel.setText(
                    filteredRecords.size() + " record(s) found."
            );

        }

    }

}
