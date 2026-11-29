package com.cse.oop.launchmanagementsystem;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;


public class CaptainGoal6ReportIncidentController {
    @javafx.fxml.FXML
    private ComboBox<Trip> tripComboBox;
    @javafx.fxml.FXML
    private ComboBox<String> categoryComboBox;
    @javafx.fxml.FXML
    private ComboBox<String> severityComboBox;
    @javafx.fxml.FXML
    private TextField locationTextField;
    @javafx.fxml.FXML
    private TextField timeTextField;
    @javafx.fxml.FXML
    private ComboBox<String> affectedComboBox;
    @javafx.fxml.FXML
    private TextArea descriptionTextArea;
    @javafx.fxml.FXML
    private TextArea actionTextArea;
    @javafx.fxml.FXML
    private Text messageText;
    @javafx.fxml.FXML
    private TableView<Incident> incidentTableView;
    @javafx.fxml.FXML
    private TableColumn<Incident, Integer> idCol;
    @javafx.fxml.FXML
    private TableColumn<Incident, Integer> tripCol;
    @javafx.fxml.FXML
    private TableColumn<Incident, String> categoryCol;
    @javafx.fxml.FXML
    private TableColumn<Incident, String> severityCol;
    @javafx.fxml.FXML
    private TableColumn<Incident, String> statusCol;
    @javafx.fxml.FXML
    private TableColumn<Incident, String> notifiedCol;

    private LaunchCaptain captain;

    @javafx.fxml.FXML
    public void initialize() {
        captain = (LaunchCaptain) HelloApplication.loggedInUser;

        tripComboBox.getItems().addAll(captain.viewAssignedTrip());
        categoryComboBox.getItems().addAll("Engine Failure", "Collision", "Fire", "Medical Emergency",
                "Bad Weather", "Overloading", "Navigation Problem", "Other");
        severityComboBox.getItems().addAll("Low", "Medium", "High", "Critical");
        affectedComboBox.getItems().addAll("Engine", "Hull", "Navigation", "Passenger Area", "Cargo", "None");

        idCol.setCellValueFactory(new PropertyValueFactory<>("incidentID"));
        tripCol.setCellValueFactory(new PropertyValueFactory<>("tripID"));
        categoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));
        severityCol.setCellValueFactory(new PropertyValueFactory<>("severity"));
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        notifiedCol.setCellValueFactory(new PropertyValueFactory<>("notifiedTo"));

        loadTable();
    }

    private void loadTable() {
        incidentTableView.getItems().clear();
        ArrayList<Incident> incidents = BinFileManager.readAll(BinFileManager.INCIDENTS_FILE);
        for (Incident incident : incidents) {
            if (incident.getReportedBy() == captain.getUserID()) {
                incidentTableView.getItems().add(incident);
            }
        }
    }

    @javafx.fxml.FXML
    public void submitIncidentOnClick(ActionEvent actionEvent) {
        Trip trip = tripComboBox.getValue();
        if (trip == null) {
            messageText.setText("Please select a trip!");
            return;
        }

        if (categoryComboBox.getValue() == null) {
            messageText.setText("Please select the incident category!");
            return;
        }

        if (severityComboBox.getValue() == null) {
            messageText.setText("Please select the severity!");
            return;
        }

        if (locationTextField.getText().trim().isEmpty()) {
            messageText.setText("Location field can't be empty!");
            return;
        }

        LocalTime time;
        try {
            time = LocalTime.parse(timeTextField.getText().trim());
        } catch (DateTimeParseException e) {
            messageText.setText("Enter incident time as HH:mm!");
            return;
        }

        if (descriptionTextArea.getText().trim().length() < 10) {
            messageText.setText("Description is required (at least 10 characters)!");
            return;
        }

        String affected = affectedComboBox.getValue();
        if (affected == null) {
            affected = "None";
        }

        int id = BinFileManager.nextId(BinFileManager.INCIDENTS_FILE);
        Incident incident = new Incident(id, trip.getTripID(), captain.getUserID(), categoryComboBox.getValue(),
                severityComboBox.getValue(), locationTextField.getText().trim(), time,
                descriptionTextArea.getText().trim(), affected, actionTextArea.getText().trim());

        captain.reportIncident(incident);

        messageText.setText("Incident #" + id + " saved. Notification sent to: " + incident.getNotifiedTo());
        locationTextField.clear();
        timeTextField.clear();
        descriptionTextArea.clear();
        actionTextArea.clear();
        loadTable();
    }

    @javafx.fxml.FXML
    public void acknowledgeIncidentOnClick(ActionEvent actionEvent) {
        Incident incident = incidentTableView.getSelectionModel().getSelectedItem();
        if (incident == null) {
            messageText.setText("Please select an incident from the table!");
            return;
        }

        captain.acknowledgeIncident(incident);
        messageText.setText("Incident #" + incident.getIncidentID() + " acknowledged by the captain.");
        loadTable();
    }

    @javafx.fxml.FXML
    public void backToDashboardOnClick(ActionEvent actionEvent) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("captain-dashboard.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        stage.setScene(scene);
        stage.show();
    }
}
