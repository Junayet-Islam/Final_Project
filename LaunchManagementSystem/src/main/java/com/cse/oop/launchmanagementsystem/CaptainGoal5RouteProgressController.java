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
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;


public class CaptainGoal5RouteProgressController {
    @javafx.fxml.FXML
    private ComboBox<Trip> tripComboBox;
    @javafx.fxml.FXML
    private ComboBox<String> ghatComboBox;
    @javafx.fxml.FXML
    private TextField arrivalTextField;
    @javafx.fxml.FXML
    private TextField departureTextField;
    @javafx.fxml.FXML
    private TextArea noteTextArea;
    @javafx.fxml.FXML
    private Text messageText;
    @javafx.fxml.FXML
    private TableView<TripStatusUpdate> progressTableView;
    @javafx.fxml.FXML
    private TableColumn<TripStatusUpdate, LocalDateTime> timeCol;
    @javafx.fxml.FXML
    private TableColumn<TripStatusUpdate, String> ghatCol;
    @javafx.fxml.FXML
    private TableColumn<TripStatusUpdate, String> statusCol;
    @javafx.fxml.FXML
    private TableColumn<TripStatusUpdate, String> detailsCol;

    private LaunchCaptain captain;

    @javafx.fxml.FXML
    public void initialize() {
        captain = (LaunchCaptain) HelloApplication.loggedInUser;

        for (Trip trip : captain.viewAssignedTrip()) {
            if (trip.getStatus().equals("Departed")) {
                tripComboBox.getItems().add(trip);
            }
        }

        timeCol.setCellValueFactory(new PropertyValueFactory<>("timestamp"));
        ghatCol.setCellValueFactory(new PropertyValueFactory<>("currentGhat"));
        statusCol.setCellValueFactory(new PropertyValueFactory<>("tripStatus"));
        detailsCol.setCellValueFactory(new PropertyValueFactory<>("message"));
    }

    private LocalTime parseTime(String text) {
        try {
            return LocalTime.parse(text.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private void loadProgressTable(Trip trip) {
        progressTableView.getItems().clear();
        ArrayList<TripStatusUpdate> updates = BinFileManager.readAll(BinFileManager.STATUS_UPDATES_FILE);
        for (TripStatusUpdate update : updates) {
            if (update.getTripID() == trip.getTripID()) {
                progressTableView.getItems().add(update);
            }
        }
    }

    @javafx.fxml.FXML
    public void tripSelectedOnAction(ActionEvent actionEvent) {
        Trip trip = tripComboBox.getValue();
        if (trip == null) {
            return;
        }

        // Ghats after the departure ghat: intermediate ghats + destination
        Route route = BinFileManager.findRoute(trip.getRouteID());
        ghatComboBox.getItems().clear();
        if (route != null) {
            ghatComboBox.getItems().addAll(route.getIntermediateGhats());
            ghatComboBox.getItems().add(route.getDestinationGhat());
        }
        loadProgressTable(trip);
        messageText.setText("");
    }

    @javafx.fxml.FXML
    public void recordProgressOnClick(ActionEvent actionEvent) {
        Trip trip = tripComboBox.getValue();
        if (trip == null) {
            messageText.setText("Please select an active (departed) trip!");
            return;
        }

        String ghat = ghatComboBox.getValue();
        if (ghat == null) {
            messageText.setText("Please select the current ghat!");
            return;
        }

        LocalTime arrival = parseTime(arrivalTextField.getText());
        if (arrival == null) {
            messageText.setText("Enter the arrival time as HH:mm!");
            return;
        }

        LocalTime departure = null;
        if (!departureTextField.getText().trim().isEmpty()) {
            departure = parseTime(departureTextField.getText());
            if (departure == null) {
                messageText.setText("Departure time must be HH:mm (or leave it empty)!");
                return;
            }
            if (departure.isBefore(arrival)) {
                messageText.setText("Departure from the ghat can't be before arrival!");
                return;
            }
        }

        captain.recordRouteProgress(trip, ghat, arrival, departure, noteTextArea.getText().trim());

        Route route = BinFileManager.findRoute(trip.getRouteID());
        String nextGhat = null;
        if (route != null) {
            nextGhat = route.getNextGhat(ghat);
        }

        if (nextGhat == null) {
            messageText.setText("Reached destination (" + ghat + "). Journey route completed.");
        } else {
            messageText.setText("Progress saved. Next ghat: " + nextGhat
                    + "  |  Scheduled arrival at destination: " + trip.getArrivalTime());
        }
        loadProgressTable(trip);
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
