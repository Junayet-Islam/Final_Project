package com.cse.oop.launchmanagementsystem;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.IOException;

public class CaptainDashboardController {
    @javafx.fxml.FXML
    private Text welcomeText;

    @javafx.fxml.FXML
    public void initialize() {
        LaunchCaptain captain = (LaunchCaptain) HelloApplication.loggedInUser;
        welcomeText.setText("Welcome, " + captain.getName() + "  |  License: " + captain.getLicenseNo());
    }

    @javafx.fxml.FXML
    public void goal1OnClick(ActionEvent actionEvent) throws IOException {
        openScene(actionEvent, "captain-goal1-view-trip.fxml");
    }

    @javafx.fxml.FXML
    public void goal2OnClick(ActionEvent actionEvent) throws IOException {
        openScene(actionEvent, "captain-goal2-safety-check.fxml");
    }

    @javafx.fxml.FXML
    public void goal3OnClick(ActionEvent actionEvent) throws IOException {
        openScene(actionEvent, "captain-goal3-verify-passenger.fxml");
    }

    @javafx.fxml.FXML
    public void goal4OnClick(ActionEvent actionEvent) throws IOException {
        openScene(actionEvent, "captain-goal4-record-departure.fxml");
    }

    @javafx.fxml.FXML
    public void goal5OnClick(ActionEvent actionEvent) throws IOException {
        openScene(actionEvent, "captain-goal5-route-progress.fxml");
    }

    @javafx.fxml.FXML
    public void goal6OnClick(ActionEvent actionEvent) throws IOException {
        openScene(actionEvent, "captain-goal6-report-incident.fxml");
    }

    @javafx.fxml.FXML
    public void logoutOnClick(ActionEvent actionEvent) throws IOException {
        HelloApplication.loggedInUser.logout();
        openScene(actionEvent, "login.fxml");
    }

    private void openScene(ActionEvent actionEvent, String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource(fxml));
        Scene scene = new Scene(fxmlLoader.load());
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        stage.setScene(scene);
        stage.show();
    }
}
