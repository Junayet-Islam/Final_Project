package com.cse.oop.launchmanagementsystem;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;


public class CaptainGoal3VerifyPassengerController {
    @javafx.fxml.FXML
    private ComboBox<Trip> tripComboBox;
    @javafx.fxml.FXML
    private TableView<Passenger> passengerTableView;
    @javafx.fxml.FXML
    private TableColumn<Passenger, String> nameCol;
    @javafx.fxml.FXML
    private TableColumn<Passenger, String> phoneCol;
    @javafx.fxml.FXML
    private TableColumn<Passenger, String> ticketCol;
    @javafx.fxml.FXML
    private TableColumn<Passenger, String> seatCol;
    @javafx.fxml.FXML
    private TableColumn<Passenger, String> verifiedCol;
    @javafx.fxml.FXML
    private Label capacityLabel;
    @javafx.fxml.FXML
    private Label totalLabel;
    @javafx.fxml.FXML
    private Label verifiedLabel;
    @javafx.fxml.FXML
    private Text messageText;

    private LaunchCaptain captain;

    @javafx.fxml.FXML
    public void initialize() {
        captain = (LaunchCaptain) HelloApplication.loggedInUser;

        for (Trip trip : captain.viewAssignedTrip()) {
            String status = trip.getStatus();
            if (status.equals("Scheduled") || status.equals("Verified") || status.equals("Ready")) {
                tripComboBox.getItems().add(trip);
            }
        }

        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));
        ticketCol.setCellValueFactory(new PropertyValueFactory<>("ticketNo"));
        seatCol.setCellValueFactory(new PropertyValueFactory<>("seatOrCabin"));
        verifiedCol.setCellValueFactory(new PropertyValueFactory<>("verifiedText"));
    }

    @javafx.fxml.FXML
    public void tripSelectedOnAction(ActionEvent actionEvent) {
        Trip trip = tripComboBox.getValue();
        if (trip == null) {
            return;
        }
        loadPassengers(trip);
        messageText.setText("");
    }

    private void loadPassengers(Trip trip) {
        ArrayList<Passenger> passengers = BinFileManager.findPassengersOfTrip(trip.getTripID());
        passengerTableView.getItems().clear();
        passengerTableView.getItems().addAll(passengers);

        int verifiedCount = 0;
        for (Passenger passenger : passengers) {
            if (passenger.isVerified()) verifiedCount++;
        }

        Launch launch = BinFileManager.findLaunch(trip.getLaunchID());
        if (launch == null) {
            capacityLabel.setText("-");
        } else {
            capacityLabel.setText(String.valueOf(launch.getCapacity()));
        }
        totalLabel.setText(String.valueOf(passengers.size()));
        verifiedLabel.setText(String.valueOf(verifiedCount));
    }

    @javafx.fxml.FXML
    public void verifyPassengerOnClick(ActionEvent actionEvent) {
        Passenger passenger = passengerTableView.getSelectionModel().getSelectedItem();
        if (passenger == null) {
            messageText.setText("Please select a passenger from the table!");
            return;
        }

        if (passenger.getName().trim().isEmpty() || !passenger.getPhone().matches("01\\d{9}")) {
            messageText.setText("Passenger information is incomplete or the phone number is wrong!");
            return;
        }

        if (passenger.isVerified()) {
            messageText.setText(passenger.getName() + " is already verified.");
            return;
        }

        captain.verifyPassenger(passenger);
        loadPassengers(tripComboBox.getValue());
        messageText.setText(passenger.getName() + " (" + passenger.getTicketNo() + ") verified.");
    }

    @javafx.fxml.FXML
    public void checkLoadOnClick(ActionEvent actionEvent) {
        Trip trip = tripComboBox.getValue();
        if (trip == null) {
            messageText.setText("Please select a trip!");
            return;
        }

        loadPassengers(trip);

        int notVerified = 0;
        for (Passenger passenger : BinFileManager.findPassengersOfTrip(trip.getTripID())) {
            if (!passenger.isVerified()) notVerified++;
        }

        if (!captain.verifyPassengerAndLoad(trip)) {
            messageText.setText("OVERLOADED: passengers are more than the launch capacity. Departure must not proceed!");
        } else if (notVerified > 0) {
            messageText.setText("Load is within capacity, but " + notVerified + " passenger(s) are not verified yet.");
        } else {
            messageText.setText("Load is within capacity and all passengers are verified.");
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
