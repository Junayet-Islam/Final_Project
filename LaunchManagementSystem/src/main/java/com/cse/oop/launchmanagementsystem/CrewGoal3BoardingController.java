package com.cse.oop.launchmanagementsystem;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;


public class CrewGoal3BoardingController {
    @javafx.fxml.FXML
    private ComboBox<DutyAssignment> dutyComboBox;
    @javafx.fxml.FXML
    private TextField ticketTextField;
    @javafx.fxml.FXML
    private Text messageText;
    @javafx.fxml.FXML
    private Text countText;
    @javafx.fxml.FXML
    private TableView<Passenger> passengerTableView;
    @javafx.fxml.FXML
    private TableColumn<Passenger, String> nameCol;
    @javafx.fxml.FXML
    private TableColumn<Passenger, String> ticketCol;
    @javafx.fxml.FXML
    private TableColumn<Passenger, String> seatCol;
    @javafx.fxml.FXML
    private TableColumn<Passenger, String> boardingCol;

    private CrewMember crew;
    private Passenger verifiedPassenger;

    @javafx.fxml.FXML
    public void initialize() {
        crew = (CrewMember) HelloApplication.loggedInUser;

        for (DutyAssignment duty : crew.viewAssignedDuty()) {
            dutyComboBox.getItems().add(duty);
        }

        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        ticketCol.setCellValueFactory(new PropertyValueFactory<>("ticketNo"));
        seatCol.setCellValueFactory(new PropertyValueFactory<>("seatOrCabin"));
        boardingCol.setCellValueFactory(new PropertyValueFactory<>("boardingStatus"));
    }

    private void loadPassengers() {
        DutyAssignment duty = dutyComboBox.getValue();
        if (duty == null) {
            return;
        }

        ArrayList<Passenger> passengers = BinFileManager.findPassengersOfTrip(duty.getTripID());
        passengerTableView.getItems().clear();
        passengerTableView.getItems().addAll(passengers);

        int boarded = 0;
        for (Passenger passenger : passengers) {
            if (passenger.isBoarded()) boarded++;
        }
        countText.setText("Boarded: " + boarded + "   Pending: " + (passengers.size() - boarded)
                + "   Total: " + passengers.size());
    }

    @javafx.fxml.FXML
    public void dutySelectedOnAction(ActionEvent actionEvent) {
        loadPassengers();
        messageText.setText("");
    }

    @javafx.fxml.FXML
    public void verifyTicketOnClick(ActionEvent actionEvent) {
        verifiedPassenger = null;

        DutyAssignment duty = dutyComboBox.getValue();
        if (duty == null) {
            messageText.setText("Please select your duty / trip first!");
            return;
        }

        if (ticketTextField.getText().trim().isEmpty()) {
            messageText.setText("Ticket number field can't be empty!");
            return;
        }

        Passenger passenger = BinFileManager.findPassengerByTicket(ticketTextField.getText());
        if (passenger == null) {
            messageText.setText("Ticket not found!");
            return;
        }

        if (!passenger.verifyTicket(duty.getTripID())) {
            messageText.setText("INVALID: ticket " + passenger.getTicketNo() + " belongs to Trip "
                    + passenger.getTripID() + " or is not active!");
            return;
        }

        verifiedPassenger = passenger;
        messageText.setText("Valid ticket: " + passenger.getName() + " | " + passenger.getSeatOrCabin() + ", "
                + passenger.getDeck() + " | " + passenger.getBoardingStatus());
    }

    @javafx.fxml.FXML
    public void markBoardedOnClick(ActionEvent actionEvent) {
        if (verifiedPassenger == null
                || !verifiedPassenger.getTicketNo().equalsIgnoreCase(ticketTextField.getText().trim())) {
            messageText.setText("Please verify the ticket first!");
            return;
        }

        String error = crew.recordPassengerBoarding(verifiedPassenger, dutyComboBox.getValue().getTripID());
        if (!error.isEmpty()) {
            messageText.setText(error);
            return;
        }

        messageText.setText(verifiedPassenger.getName() + " boarded successfully. Enter the next ticket number.");
        verifiedPassenger = null;
        ticketTextField.clear();
        loadPassengers();
    }

    @javafx.fxml.FXML
    public void backToDashboardOnClick(ActionEvent actionEvent) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("crew-dashboard.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        stage.setScene(scene);
        stage.show();
    }
}
