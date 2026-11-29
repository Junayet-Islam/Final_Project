
package Junayet.SystemAdministration;

import com.example.finalproject.User;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;

public class updateExistingUserViewController {

    @FXML
    private TextField updateUserIDTextField;

    @FXML
    private TextField updateUserNameTextFIeld;

    @FXML
    private TextField updateUserEmailTextField;

    @FXML
    private Label updateUserErrorMessageLabel;

    private Integer selectedUserID = null;

    // Initially, users cannot edit information before searching.
    @FXML
    public void initialize() {
        updateUserNameTextFIeld.setDisable(true);
        updateUserEmailTextField.setDisable(true);
    }

    // Search for an existing user using User ID.
    @FXML
    public void handleUpdateUserSearchFieldButtonOnAction() {

        selectedUserID = null;

        updateUserNameTextFIeld.clear();
        updateUserEmailTextField.clear();

        updateUserNameTextFIeld.setDisable(true);
        updateUserEmailTextField.setDisable(true);

        String inputID = updateUserIDTextField.getText().trim();

        if (inputID.isEmpty()) {
            updateUserErrorMessageLabel.setText("Please enter User ID.");
            return;
        }

        int userID;

        try {
            userID = Integer.parseInt(inputID);
        } catch (NumberFormatException e) {
            updateUserErrorMessageLabel.setText("User ID must contain numbers only.");
            return;
        }

        File userFile = new File("Users.bin");

        if (!userFile.exists() || userFile.length() == 0) {
            updateUserErrorMessageLabel.setText("No user records found.");
            return;
        }

        try {
            ArrayList<User> users = readUsers(userFile);

            for (User user : users) {

                if (user.getUserID() == userID) {

                    selectedUserID = userID;

                    updateUserNameTextFIeld.setText(user.getName());
                    updateUserEmailTextField.setText(user.getEmail());

                    updateUserNameTextFIeld.setDisable(false);
                    updateUserEmailTextField.setDisable(false);

                    updateUserErrorMessageLabel.setText("User found. You can edit the information.");
                    return;
                }
            }

            updateUserErrorMessageLabel.setText("User ID not found.");

        } catch (Exception e) {
            e.printStackTrace();
            updateUserErrorMessageLabel.setText("Unable to read user records.");
        }
    }

    // Save the updated user information.
    @FXML
    public void handleUpdateUserSaveButtonOnAction() {

        if (selectedUserID == null) {
            updateUserErrorMessageLabel.setText("Please search for a user first.");
            return;
        }

        String updatedName = updateUserNameTextFIeld.getText().trim();
        String updatedEmail = updateUserEmailTextField.getText().trim();

        if (updatedName.isEmpty() || updatedEmail.isEmpty()) {
            updateUserErrorMessageLabel.setText("Name and Email cannot be empty.");
            return;
        }

        File userFile = new File("Users.bin");

        try {

            ArrayList<User> users = readUsers(userFile);

            boolean userFound = false;


            for (User user : users) {

                if (user.getUserID() == selectedUserID) {

                    user.setName(updatedName);
                    user.setEmail(updatedEmail);

                    userFound = true;
                    break;
                }
            }

            if (!userFound) {
                updateUserErrorMessageLabel.setText("User record no longer exists.");
                return;
            }

            try (ObjectOutputStream oos =
                         new ObjectOutputStream(new FileOutputStream(userFile))) {

                for (User user : users) {
                    oos.writeObject(user);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            updateUserErrorMessageLabel.setText("Unable to update user information.");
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
