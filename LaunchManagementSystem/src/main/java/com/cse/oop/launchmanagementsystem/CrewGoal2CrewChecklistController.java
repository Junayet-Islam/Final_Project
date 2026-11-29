package com.cse.oop.launchmanagementsystem;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;


public class CrewGoal2CrewChecklistController {
    @javafx.fxml.FXML
    private ComboBox<DutyAssignment> dutyComboBox;
    @javafx.fxml.FXML
    private ComboBox<String> areaComboBox;
    @javafx.fxml.FXML
    private ComboBox<String> lifeJacketComboBox;
    @javafx.fxml.FXML
    private ComboBox<String> lifebuoyComboBox;
    @javafx.fxml.FXML
    private ComboBox<String> exitComboBox;
    @javafx.fxml.FXML
    private ComboBox<String> extinguisherComboBox;
    @javafx.fxml.FXML
    private ComboBox<String> areaReadyComboBox;
    @javafx.fxml.FXML
    private TextArea issueTextArea;
    @javafx.fxml.FXML
    private ListView<String> failedItemsListView;
    @javafx.fxml.FXML
    private Text messageText;

    private CrewMember crew;
    private SafetyChecklist currentChecklist;

    @javafx.fxml.FXML
    public void initialize() {
        crew = (CrewMember) HelloApplication.loggedInUser;

        for (DutyAssignment duty : crew.viewAssignedDuty()) {
            dutyComboBox.getItems().add(duty);
        }

        areaComboBox.getItems().addAll("Upper Deck", "Middle Deck", "Lower Deck", "Cabin Area", "Main Entrance");
        lifeJacketComboBox.getItems().addAll("OK", "Missing", "Damaged");
        lifebuoyComboBox.getItems().addAll("OK", "Missing", "Damaged");
        exitComboBox.getItems().addAll("OK", "Blocked", "Damaged");
        extinguisherComboBox.getItems().addAll("OK", "Missing", "Expired");
        areaReadyComboBox.getItems().addAll("OK", "Not Ready");
    }


    private SafetyChecklist makeChecklist() {
        DutyAssignment duty = dutyComboBox.getValue();
        if (duty == null) {
            messageText.setText("Please select your duty / trip!");
            return null;
        }

        if (areaComboBox.getValue() == null) {
            messageText.setText("Please select your assigned area!");
            return null;
        }

        int checklistID;
        if (currentChecklist != null && currentChecklist.getTripID() == duty.getTripID()) {
            checklistID = currentChecklist.getChecklistID();
        } else {
            checklistID = BinFileManager.nextId(BinFileManager.CHECKLISTS_FILE);
        }

        SafetyChecklist checklist = new SafetyChecklist(checklistID, duty.getTripID(), crew.getUserID(), "CREW", areaComboBox.getValue());
        checklist.setItem("Life jackets", lifeJacketComboBox.getValue());
        checklist.setItem("Lifebuoys", lifebuoyComboBox.getValue());
        checklist.setItem("Emergency exits", exitComboBox.getValue());
        checklist.setItem("Fire extinguishers", extinguisherComboBox.getValue());
        checklist.setItem("Passenger area readiness", areaReadyComboBox.getValue());
        checklist.setIssueDescription(issueTextArea.getText().trim());
        return checklist;
    }

    @javafx.fxml.FXML
    public void checkItemsOnClick(ActionEvent actionEvent) {
        SafetyChecklist checklist = makeChecklist();
        if (checklist == null) {
            return;
        }

        ArrayList<String> failed = checklist.getFailedItems();
        failedItemsListView.getItems().clear();
        failedItemsListView.getItems().addAll(failed);

        if (failed.isEmpty()) {
            messageText.setText("No incomplete items. You can submit the checklist.");
        } else {
            messageText.setText(failed.size() + " item(s) incomplete or failed.");
        }
    }

    @javafx.fxml.FXML
    public void submitChecklistOnClick(ActionEvent actionEvent) {
        SafetyChecklist checklist = makeChecklist();
        if (checklist == null) {
            return;
        }

        ArrayList<String> failed = checklist.getFailedItems();
        for (String item : failed) {
            if (item.endsWith("not checked")) {
                messageText.setText("Please select a status for every checklist item!");
                return;
            }
        }

        if (!failed.isEmpty() && issueTextArea.getText().trim().isEmpty()) {
            messageText.setText("Please describe the safety issue for the failed items!");
            return;
        }

        currentChecklist = checklist;
        boolean passed = crew.completeCrewChecklist(checklist, dutyComboBox.getValue());

        failedItemsListView.getItems().clear();
        failedItemsListView.getItems().addAll(failed);

        if (passed) {
            messageText.setText("Checklist Completed. Crew readiness confirmed for Trip " + checklist.getTripID() + ".");
        } else {
            messageText.setText("Checklist saved with failed items. Correct them and submit again.");
        }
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
