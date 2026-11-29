package com.cse.oop.launchmanagementsystem;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.IOException;

public class CaptainGoal2SafetyCheckController {
    @javafx.fxml.FXML
    private ComboBox<Trip> tripComboBox;
    @javafx.fxml.FXML
    private ComboBox<String> engineComboBox;
    @javafx.fxml.FXML
    private ComboBox<String> navigationComboBox;
    @javafx.fxml.FXML
    private ComboBox<String> fireSafetyComboBox;
    @javafx.fxml.FXML
    private ComboBox<String> alarmComboBox;
    @javafx.fxml.FXML
    private ComboBox<String> communicationComboBox;
    @javafx.fxml.FXML
    private TextField lifeJacketTextField;
    @javafx.fxml.FXML
    private TextField lifebuoyTextField;
    @javafx.fxml.FXML
    private ListView<String> failedItemsListView;
    @javafx.fxml.FXML
    private Text messageText;

    private LaunchCaptain captain;
    private SafetyChecklist currentChecklist;

    @javafx.fxml.FXML
    public void initialize() {
        captain = (LaunchCaptain) HelloApplication.loggedInUser;

        for (Trip trip : captain.viewAssignedTrip()) {
            String status = trip.getStatus();
            if (status.equals("Scheduled") || status.equals("Verified") || status.equals("Ready")) {
                tripComboBox.getItems().add(trip);
            }
        }

        engineComboBox.getItems().addAll("OK", "Faulty", "Missing");
        navigationComboBox.getItems().addAll("OK", "Faulty", "Missing");
        fireSafetyComboBox.getItems().addAll("OK", "Faulty", "Missing");
        alarmComboBox.getItems().addAll("OK", "Faulty", "Missing");
        communicationComboBox.getItems().addAll("OK", "Faulty", "Missing");
    }

    @javafx.fxml.FXML
    public void checkSafetyOnClick(ActionEvent actionEvent) {
        Trip trip = tripComboBox.getValue();
        if (trip == null) {
            messageText.setText("Please select a trip!");
            return;
        }

        if (engineComboBox.getValue() == null || navigationComboBox.getValue() == null
                || fireSafetyComboBox.getValue() == null || alarmComboBox.getValue() == null
                || communicationComboBox.getValue() == null) {
            messageText.setText("Please select a status for every equipment item!");
            return;
        }

        int lifeJackets;
        int lifebuoys;
        try {
            lifeJackets = Integer.parseInt(lifeJacketTextField.getText().trim());
            lifebuoys = Integer.parseInt(lifebuoyTextField.getText().trim());
        } catch (NumberFormatException e) {
            messageText.setText("Life jacket and lifebuoy counts must be whole numbers!");
            return;
        }

        if (lifeJackets < 0 || lifebuoys < 0) {
            messageText.setText("Counts can't be negative!");
            return;
        }


        int checklistID;
        if (currentChecklist != null && currentChecklist.getTripID() == trip.getTripID()) {
            checklistID = currentChecklist.getChecklistID();
        } else {
            checklistID = BinFileManager.nextId(BinFileManager.CHECKLISTS_FILE);
        }

        currentChecklist = new SafetyChecklist(checklistID, trip.getTripID(), captain.getUserID(), "CAPTAIN", "Whole Launch");
        currentChecklist.setItem("Engine", engineComboBox.getValue());
        currentChecklist.setItem("Navigation equipment", navigationComboBox.getValue());
        currentChecklist.setItem("Fire-safety equipment", fireSafetyComboBox.getValue());
        currentChecklist.setItem("Emergency alarm", alarmComboBox.getValue());
        currentChecklist.setItem("Communication equipment", communicationComboBox.getValue());
        currentChecklist.setLifeJacketCount(lifeJackets);
        currentChecklist.setLifebuoyCount(lifebuoys);

        boolean passed = captain.performSafetyCheck(currentChecklist);

        failedItemsListView.getItems().clear();
        failedItemsListView.getItems().addAll(currentChecklist.getFailedItems());

        if (passed) {
            messageText.setText("All safety requirements passed. You can approve the safety check.");
        } else {
            messageText.setText("Safety check FAILED. Correct the failed items and check again.");
        }
    }

    @javafx.fxml.FXML
    public void approveSafetyOnClick(ActionEvent actionEvent) {
        if (currentChecklist == null) {
            messageText.setText("Please click 'Check Safety Requirements' first!");
            return;
        }

        Trip trip = tripComboBox.getValue();
        if (trip == null || trip.getTripID() != currentChecklist.getTripID()) {
            messageText.setText("Trip changed. Please check safety requirements again!");
            return;
        }

        if (captain.approveSafetyCheck(currentChecklist, trip)) {
            messageText.setText("Launch Ready for Departure. Checklist #" + currentChecklist.getChecklistID() + " approved.");
        } else {
            messageText.setText("Can't approve: some items failed!");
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
