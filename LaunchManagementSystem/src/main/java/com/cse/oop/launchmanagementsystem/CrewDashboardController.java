package com.cse.oop.launchmanagementsystem;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.IOException;

public class CrewDashboardController {
    @javafx.fxml.FXML
    private Text welcomeText;

    @javafx.fxml.FXML
    public void initialize() {
        CrewMember crew = (CrewMember) HelloApplication.loggedInUser;
        welcomeText.setText("Welcome, " + crew.getName() + "  |  Role: " + crew.getDutyRole());
    }

    @javafx.fxml.FXML
    public void goal1OnClick(ActionEvent actionEvent) throws IOException {
        openScene(actionEvent, "crew-goal1-view-duty.fxml");
    }

    @javafx.fxml.FXML
    public void goal2OnClick(ActionEvent actionEvent) throws IOException {
        openScene(actionEvent, "crew-goal2-crew-checklist.fxml");
    }

    @javafx.fxml.FXML
    public void goal3OnClick(ActionEvent actionEvent) throws IOException {
        openScene(actionEvent, "crew-goal3-boarding.fxml");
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
