
package com.example.finalproject;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.ObjectInputStream;

public class LoginViewController {

    @FXML
    private TextField userIdTextFIeld;

    @FXML
    private Label errorMessageLabel;

    @FXML
    private PasswordField loginPasswordPasswordField;

    @FXML
    public void initialize() {
    }

    @FXML
    public void handleLoginButton(ActionEvent actionEvent) {

        String inputtedUserID = userIdTextFIeld.getText().trim();
        String inputtedPassword = loginPasswordPasswordField.getText();

        // Check whether the fields are empty
        if (inputtedUserID.isBlank() || inputtedPassword.isBlank()) {
            errorMessageLabel.setText("Please enter User ID and Password.");
            return;
        }

        // Convert the entered User ID into an integer
        int userID;

        try {
            userID = Integer.parseInt(inputtedUserID);

        } catch (NumberFormatException e) {
            errorMessageLabel.setText("User ID must contain numbers only.");
            return;
        }

        // Check whether Users.bin exists
        File userFile = new File("Users.bin");

        if (!userFile.exists() || userFile.length() == 0) {
            errorMessageLabel.setText("No user accounts found.");
            return;
        }

        try {
            FileInputStream fis = new FileInputStream(userFile);
            ObjectInputStream ois = new ObjectInputStream(fis);

            User loggedInUser = null;

            // Read the saved user accounts
            while (true) {
                try {
                    User existingUser = (User) ois.readObject();

                    if (existingUser.getUserID() == userID) {
                        loggedInUser = existingUser;
                        break;
                    }

                } catch (EOFException e) {
                    break;
                }
            }

            ois.close();

            // Check whether the User ID exists
            if (loggedInUser == null) {
                errorMessageLabel.setText("User ID not found.");
                return;
            }

            // Check the password
            if (!loggedInUser.getPassword().equals(inputtedPassword)) {
                errorMessageLabel.setText("Incorrect password.");
                return;
            }

            // Check account status
            if (!loggedInUser.getAccountStatus().equalsIgnoreCase("Active")) {
                errorMessageLabel.setText("Your account is not active.");
                return;
            }

            // Open the System Administrator dashboard
            if (loggedInUser.getUserRole().equalsIgnoreCase("System Administrator")) {

                FXMLLoader loader = new FXMLLoader(
                        getClass().getResource(
                                "/Junayet/SystemAdministration/systemAdministratorDashboard.fxml"
                        )
                );

                Scene dashboardScene = new Scene(loader.load());

                Junayet.SystemAdministration.SystemAdministratorDashBoardViewController controller =
                        loader.getController();

                controller.setLoggedInUser(loggedInUser);

                Stage stage = (Stage) ((Node) actionEvent.getSource())
                        .getScene().getWindow();

                stage.setTitle("NodiFlow - System Administrator");
                stage.setScene(dashboardScene);
                stage.show();

            }

            // Open the Operations Manager dashboard
            else if (loggedInUser.getUserRole().equalsIgnoreCase("Operations Manager")) {

                FXMLLoader loader = new FXMLLoader(
                        getClass().getResource(
                                "/Junayet/OperationalManager/operationalManagerDashboard.fxml"
                        )
                );

                Scene dashboardScene = new Scene(loader.load());

                Junayet.OperationalManager.operationalManagerDashboardViewController controller =
                        loader.getController();

                controller.setLoggedInUser(loggedInUser);

                Stage stage = (Stage) ((Node) actionEvent.getSource())
                        .getScene().getWindow();

                stage.setTitle("NodiFlow - Operations Manager");
                stage.setScene(dashboardScene);
                stage.show();

            }

            // Other roles are not connected yet
            else {
                errorMessageLabel.setText("Dashboard for this role is not available yet.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            errorMessageLabel.setText("Unable to read user records.");
        }
    }
}
