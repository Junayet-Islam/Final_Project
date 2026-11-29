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
import java.time.LocalTime;


public class CrewGoal1ViewDutyController {
    @javafx.fxml.FXML
    private TableView<DutyAssignment> dutyTableView;
    @javafx.fxml.FXML
    private TableColumn<DutyAssignment, Integer> idCol;
    @javafx.fxml.FXML
    private TableColumn<DutyAssignment, Integer> tripCol;
    @javafx.fxml.FXML
    private TableColumn<DutyAssignment, String> roleCol;
    @javafx.fxml.FXML
    private TableColumn<DutyAssignment, LocalTime> reportingCol;
    @javafx.fxml.FXML
    private TableColumn<DutyAssignment, String> statusCol;
    @javafx.fxml.FXML
    private Label launchLabel;
    @javafx.fxml.FXML
    private Label routeLabel;
    @javafx.fxml.FXML
    private Label departureGhatLabel;
    @javafx.fxml.FXML
    private Label destinationGhatLabel;
    @javafx.fxml.FXML
    private Label scheduleLabel;
    @javafx.fxml.FXML
    private Label roleLabel;
    @javafx.fxml.FXML
    private Label reportingLabel;
    @javafx.fxml.FXML
    private Text messageText;

    private CrewMember crew;

    @javafx.fxml.FXML
    public void initialize() {
        crew = (CrewMember) HelloApplication.loggedInUser;

        idCol.setCellValueFactory(new PropertyValueFactory<>("assignmentID"));
        tripCol.setCellValueFactory(new PropertyValueFactory<>("tripID"));
        roleCol.setCellValueFactory(new PropertyValueFactory<>("dutyRole"));
        reportingCol.setCellValueFactory(new PropertyValueFactory<>("reportingTime"));
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        loadTable();
    }

    private void loadTable() {
        dutyTableView.getItems().clear();
        dutyTableView.getItems().addAll(crew.viewAssignedDuty());
    }

    @javafx.fxml.FXML
    public void viewDetailsOnClick(ActionEvent actionEvent) {
        DutyAssignment duty = dutyTableView.getSelectionModel().getSelectedItem();
        if (duty == null) {
            messageText.setText("Please select a duty assignment from the table!");
            return;
        }

        Trip trip = BinFileManager.findTrip(duty.getTripID());
        if (trip == null) {
            messageText.setText("Trip " + duty.getTripID() + " not found!");
            return;
        }

        Launch launch = BinFileManager.findLaunch(trip.getLaunchID());
        Route route = BinFileManager.findRoute(trip.getRouteID());

        if (launch == null) {
            launchLabel.setText("-");
        } else {
            launchLabel.setText(launch.toString());
        }

        if (route == null) {
            routeLabel.setText("-");
            departureGhatLabel.setText("-");
            destinationGhatLabel.setText("-");
        } else {
            routeLabel.setText(route + " (via " + String.join(", ", route.getIntermediateGhats()) + ")");
            departureGhatLabel.setText(route.getDepartureGhat());
            destinationGhatLabel.setText(route.getDestinationGhat());
        }

        scheduleLabel.setText(trip.getTravelDate() + "  " + trip.getDepartureTime() + " -> " + trip.getArrivalTime());
        roleLabel.setText(duty.getDutyRole());
        reportingLabel.setText(duty.getReportingTime().toString());
        messageText.setText("");
    }

    @javafx.fxml.FXML
    public void acknowledgeDutyOnClick(ActionEvent actionEvent) {
        DutyAssignment duty = dutyTableView.getSelectionModel().getSelectedItem();
        if (duty == null) {
            messageText.setText("Please select a duty assignment from the table!");
            return;
        }

        if (!duty.getStatus().equals("Assigned")) {
            messageText.setText("This duty is already " + duty.getStatus() + ".");
            return;
        }

        crew.acknowledgeDuty(duty);
        loadTable();
        messageText.setText("Duty #" + duty.getAssignmentID() + " acknowledged for Trip " + duty.getTripID() + ".");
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
