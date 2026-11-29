
package Junayet.SystemAdministration;

import com.example.finalproject.User;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;

public class manageAccountStatusViewController {

    @FXML
    private TextField accountStatusUserIDTextField;

    @FXML
    private Label manageUserNameLabel;

    @FXML
    private Label manageCurrentStatusLabel;

    @FXML
    private ComboBox<String> manageChangeStatusComboBox;

    private Integer selectedUserID = null;

    // Initialize account status options.
    @FXML
    public void initialize() {

        manageChangeStatusComboBox.getItems().addAll("Active", "Inactive", "Suspended");

        manageChangeStatusComboBox.setDisable(true);
    }

    // Search for a user using User ID.
    @FXML
    public void handleUpdateUserSearchFieldButtonOnAction() {

        selectedUserID = null;
        manageUserNameLabel.setText("");
        manageCurrentStatusLabel.setText("");
        manageChangeStatusComboBox.getSelectionModel().clearSelection();
        manageChangeStatusComboBox.setDisable(true);

        String inputID = accountStatusUserIDTextField.getText().trim();

        if (inputID.isEmpty()) {
            manageUserNameLabel.setText("Please enter User ID.");
            return;
        }

        int userID;

        try {
            userID = Integer.parseInt(inputID);
        } catch (NumberFormatException e) {
            manageUserNameLabel.setText("User ID must contain numbers only.");
            return;
        }

        File userFile = new File("Users.bin");

        if (!userFile.exists() || userFile.length() == 0) {
            manageUserNameLabel.setText("No user records found.");
            return;
        }

        try {

            ArrayList<User> users = readUsers(userFile);

            for (User user : users) {

                if (user.getUserID() == userID) {

                    selectedUserID = userID;
                    manageUserNameLabel.setText(user.getName());
                    manageCurrentStatusLabel.setText(user.getAccountStatus());
                    manageChangeStatusComboBox.setDisable(false);

                    return;
                }
            }

            manageUserNameLabel.setText("User ID not found.");

        } catch (Exception e) {
            e.printStackTrace();
            manageUserNameLabel.setText("Unable to read user records.");
        }
    }

    @FXML
    public void handleManageAccountStatusButtonOnAction() {

        if (selectedUserID == null) {
            manageUserNameLabel.setText("Please search for a user first.");
            return;
        }

        String newStatus = manageChangeStatusComboBox.getValue();

        if (newStatus == null) {
            manageUserNameLabel.setText("Please select a new account status.");
            return;
        }

        File userFile = new File("Users.bin");

        try {

            // Read all existing users.
            ArrayList<User> users = readUsers(userFile);

            boolean userFound = false;

            // Find the selected user and update account status.
            for (User user : users) {

                if (user.getUserID() == selectedUserID) {

                    user.setAccountStatus(newStatus);

                    manageCurrentStatusLabel.setText(newStatus);

                    userFound = true;
                    break;
                }
            }

            if (!userFound) {
                manageUserNameLabel.setText("User record no longer exists.");
                return;
            }

            try (ObjectOutputStream oos =
                         new ObjectOutputStream(new FileOutputStream(userFile))) {

                for (User user : users) {
                    oos.writeObject(user);
                }
            }

            manageUserNameLabel.setText("Status updated successfully!");

        } catch (Exception e) {
            e.printStackTrace();
            manageUserNameLabel.setText("Unable to update account status.");
        }
    }

    private ArrayList<User> readUsers(File userFile)
            throws Exception {

        ArrayList<User> users = new ArrayList<>();

        try (ObjectInputStream ois =
                     new ObjectInputStream(new FileInputStream(userFile))) {

            while (true) {
                try {
                    User user = (User) ois.readObject();
                    users.add(user);

                } catch (EOFException e) {
                    break;
                }
            }
        }

        return users;
    }
}
