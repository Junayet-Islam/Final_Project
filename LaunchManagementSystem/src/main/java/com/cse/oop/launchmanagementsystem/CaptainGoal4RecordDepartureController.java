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
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;


public class CaptainGoal4RecordDepartureController {
    @javafx.fxml.FXML
    private ComboBox<Trip> tripComboBox;
    @javafx.fxml.FXML
    private Label scheduledLabel;
    @javafx.fxml.FXML
    private ComboBox<String> ghatComboBox;
    @javafx.fxml.FXML
    private TextField actualTimeTextField;
    @javafx.fxml.FXML
    private TextArea remarksTextArea;
    @javafx.fxml.FXML
    private Text messageText;
    @javafx.fxml.FXML
    private TableView<TripStatusUpdate> departureTableView;
    @javafx.fxml.FXML
    private TableColumn<TripStatusUpdate, LocalDateTime> timeCol;
    @javafx.fxml.FXML
    private TableColumn<TripStatusUpdate, Integer> tripCol;
    @javafx.fxml.FXML
    private TableColumn<TripStatusUpdate, String> ghatCol;
    @javafx.fxml.FXML
    private TableColumn<TripStatusUpdate, String> detailsCol;

    private LaunchCaptain captain;

    @javafx.fxml.FXML
    public void initialize() {
        captain = (LaunchCaptain) HelloApplication.loggedInUser;
        loadTripComboBox();

        timeCol.setCellValueFactory(new PropertyValueFactory<>("timestamp"));
        tripCol.setCellValueFactory(new PropertyValueFactory<>("tripID"));
        ghatCol.setCellValueFactory(new PropertyValueFactory<>("currentGhat"));
        detailsCol.setCellValueFactory(new PropertyValueFactory<>("message"));
        loadDepartureTable();
    }

    private void loadTripComboBox() {
        tripComboBox.getItems().clear();
        for (Trip trip : captain.viewAssignedTrip()) {
            String status = trip.getStatus();
            if (status.equals("Scheduled") || status.equals("Verified") || status.equals("Ready")) {
                tripComboBox.getItems().add(trip);
            }
        }
    }

    private void loadDepartureTable() {
        departureTableView.getItems().clear();
        ArrayList<TripStatusUpdate> updates = BinFileManager.readAll(BinFileManager.STATUS_UPDATES_FILE);
        for (TripStatusUpdate update : updates) {
            if (update.getSubmittedBy() == captain.getUserID() && update.getTripStatus().equals("Departed")) {
                departureTableView.getItems().add(update);
            }
        }
    }

    private LocalTime parseTime(String text) {
        try {
            return LocalTime.parse(text.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    @javafx.fxml.FXML
    public void tripSelectedOnAction(ActionEvent actionEvent) {
        Trip trip = tripComboBox.getValue();
        if (trip == null) {
            return;
        }
        scheduledLabel.setText(trip.getTravelDate() + " at " + trip.getDepartureTime() + "  (status: " + trip.getStatus() + ")");

        Route route = BinFileManager.findRoute(trip.getRouteID());
        ghatComboBox.getItems().clear();
        if (route != null) {
            ghatComboBox.getItems().addAll(route.getAllGhats());
        }
        messageText.setText("");
    }

    @javafx.fxml.FXML
    public void compareTimeOnClick(ActionEvent actionEvent) {
        Trip trip = tripComboBox.getValue();
        LocalTime actual = parseTime(actualTimeTextField.getText());
        if (trip == null || actual == null) {
            messageText.setText("Please select a trip and enter a valid time (HH:mm)!");
            return;
        }

        long minutes = Duration.between(trip.getDepartureTime(), actual).toMinutes();
        if (minutes == 0) {
            messageText.setText("Scheduled " + trip.getDepartureTime() + ", actual " + actual + ": on time.");
        } else if (minutes > 0) {
            messageText.setText("Scheduled " + trip.getDepartureTime() + ", actual " + actual + ": " + minutes + " min late.");
        } else {
            messageText.setText("Scheduled " + trip.getDepartureTime() + ", actual " + actual + ": " + (-minutes) + " min early.");
        }
    }

    @javafx.fxml.FXML
    public void confirmDepartureOnClick(ActionEvent actionEvent) {
        Trip trip = tripComboBox.getValue();
        if (trip == null) {
            messageText.setText("Please select a trip!");
            return;
        }

        if (ghatComboBox.getValue() == null) {
            messageText.setText("Please select the departure ghat!");
            return;
        }

        LocalTime actual = parseTime(actualTimeTextField.getText());
        if (actual == null) {
            messageText.setText("Enter the actual departure time as HH:mm (e.g. 20:45)!");
            return;
        }

        Route route = BinFileManager.findRoute(trip.getRouteID());
        if (route != null && !ghatComboBox.getValue().equals(route.getDepartureGhat())) {
            messageText.setText("Departure must be recorded at the route's departure ghat: " + route.getDepartureGhat());
            return;
        }

        String error = captain.recordDeparture(trip, actual, ghatComboBox.getValue(), remarksTextArea.getText().trim());
        if (!error.isEmpty()) {
            messageText.setText(error);
            return;
        }

        messageText.setText("Departure recorded: Trip " + trip.getTripID() + " left " + ghatComboBox.getValue()
                + " at " + actual + " (" + trip.departureDelayMinutes() + " min difference). Status: Departed.");
        loadTripComboBox();
        loadDepartureTable();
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
