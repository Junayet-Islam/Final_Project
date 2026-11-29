package com.cse.oop.launchmanagementsystem;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;


public class CaptainGoal1ViewTripController {
    @javafx.fxml.FXML
    private TableView<Trip> tripTableView;
    @javafx.fxml.FXML
    private TableColumn<Trip, Integer> tripIdCol;
    @javafx.fxml.FXML
    private TableColumn<Trip, LocalDate> dateCol;
    @javafx.fxml.FXML
    private TableColumn<Trip, LocalTime> departureCol;
    @javafx.fxml.FXML
    private TableColumn<Trip, LocalTime> arrivalCol;
    @javafx.fxml.FXML
    private TableColumn<Trip, String> statusCol;
    @javafx.fxml.FXML
    private Label launchLabel;
    @javafx.fxml.FXML
    private Label capacityLabel;
    @javafx.fxml.FXML
    private Label routeLabel;
    @javafx.fxml.FXML
    private Label ghatsLabel;
    @javafx.fxml.FXML
    private Label scheduleLabel;
    @javafx.fxml.FXML
    private Label passengerCountLabel;
    @javafx.fxml.FXML
    private Text messageText;

    private LaunchCaptain captain;

    @javafx.fxml.FXML
    public void initialize() {
        captain = (LaunchCaptain) HelloApplication.loggedInUser;

        tripIdCol.setCellValueFactory(new PropertyValueFactory<>("tripID"));
        dateCol.setCellValueFactory(new PropertyValueFactory<>("travelDate"));
        departureCol.setCellValueFactory(new PropertyValueFactory<>("departureTime"));
        arrivalCol.setCellValueFactory(new PropertyValueFactory<>("arrivalTime"));
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        loadTable();
    }

    private void loadTable() {
        tripTableView.getItems().clear();
        tripTableView.getItems().addAll(captain.viewAssignedTrip());
    }

    @javafx.fxml.FXML
    public void viewTripDetailsOnClick(ActionEvent actionEvent) {
        Trip trip = tripTableView.getSelectionModel().getSelectedItem();
        if (trip == null) {
            messageText.setText("Please select a trip from the table!");
            return;
        }

        Launch launch = BinFileManager.findLaunch(trip.getLaunchID());
        Route route = BinFileManager.findRoute(trip.getRouteID());

        if (launch == null) {
            launchLabel.setText("Not found");
            capacityLabel.setText("-");
        } else {
            launchLabel.setText(launch.getLaunchName());
            capacityLabel.setText(launch.getCapacity() + " passengers");
        }

        if (route == null) {
            routeLabel.setText("Not found");
            ghatsLabel.setText("-");
        } else {
            routeLabel.setText(route.toString());
            ghatsLabel.setText(String.join(", ", route.getIntermediateGhats()));
        }

        scheduleLabel.setText(trip.getTravelDate() + "  " + trip.getDepartureTime() + " -> " + trip.getArrivalTime());
        passengerCountLabel.setText(String.valueOf(BinFileManager.findPassengersOfTrip(trip.getTripID()).size()));
        messageText.setText("");
    }

    @javafx.fxml.FXML
    public void confirmTripDetailsOnClick(ActionEvent actionEvent) {
        Trip trip = tripTableView.getSelectionModel().getSelectedItem();
        if (trip == null) {
            messageText.setText("Please select a trip from the table!");
            return;
        }

        viewTripDetailsOnClick(actionEvent);

        if (captain.verifyTripDetails(trip)) {
            messageText.setText("Trip " + trip.getTripID() + " details confirmed. Status: Verified.");
            loadTable();
        } else {
            messageText.setText("Trip cannot be verified. Status is " + trip.getStatus()
                    + " or launch/route information is missing!");
        }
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
