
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
import java.security.Permission;
import java.util.ArrayList;
import java.util.Random;

public class manageUserRoleViewController {

    @FXML
    private TextField roleUserIDTextField;

    @FXML
    private Label roleUserNameLabel;

    @FXML
    private Label currentRoleLabel;

    @FXML
    private ComboBox<String> newRoleComboBox;

    private Integer selectedUserID = null;

    @FXML
    public void initialize() {
        newRoleComboBox.getItems().addAll(
                "System Administrator",
                "Operations Manager",
                "Ticketing Officer",
                "Online Booking Officer",
                "Launch Captain",
                "Crew Member",
                "Passenger",
                "Finance Officer"
        );

        newRoleComboBox.setDisable(true);
    }

    // Search for a user.
    @FXML
    public void handleUpdateUserSearchFieldButtonOnAction() {

        selectedUserID = null;
        roleUserNameLabel.setText("");
        currentRoleLabel.setText("");
        newRoleComboBox.getSelectionModel().clearSelection();
        newRoleComboBox.setDisable(true);

        String inputID = roleUserIDTextField.getText().trim();

        if (inputID.isEmpty()) {
            currentRoleLabel.setText("Enter User ID first.");
            return;
        }

        int userID;

        try {
            userID = Integer.parseInt(inputID);
        } catch (NumberFormatException e) {
            currentRoleLabel.setText("Invalid User ID.");
            return;
        }

        File userFile = new File("Users.bin");

        if (!userFile.exists() || userFile.length() == 0) {
            currentRoleLabel.setText("No user records found.");
            return;
        }

        try {
            ArrayList<User> users = readUsers(userFile);

            for (User user : users) {

                if (user.getUserID() == userID) {

                    selectedUserID = userID;

                    roleUserNameLabel.setText(user.getName());
                    currentRoleLabel.setText(user.getUserRole());

                    newRoleComboBox.setDisable(false);
                    return;
                }
            }

            currentRoleLabel.setText("User ID not found.");

        } catch (Exception e) {
            e.printStackTrace();
            currentRoleLabel.setText("Unable to read user records.");
        }
    }

    // Change and save the user's role.
    @FXML
    public void handleRoleChangeButtonOnAction() {

        if (selectedUserID == null) {
            currentRoleLabel.setText("Search for a user first.");
            return;
        }

        String newRole = newRoleComboBox.getValue();

        if (newRole == null) {
            currentRoleLabel.setText("Select a new role.");
            return;
        }

        File userFile = new File("Users.bin");

        try {
            ArrayList<User> users = readUsers(userFile);

            boolean userFound = false;

            for (int i = 0; i < users.size(); i++) {

                User oldUser = users.get(i);

                if (oldUser.getUserID() == selectedUserID) {

                    userFound = true;

                    // If the role is already the same, no conversion is needed.
                    if (oldUser.getUserRole().equalsIgnoreCase(newRole)) {
                        currentRoleLabel.setText("User already has this role.");
                        return;
                    }

                    User updatedUser;

                    if (newRole.equalsIgnoreCase("System Administrator")) {

                        int newAdminID = generateUniqueAdminID(users);

                        updatedUser = new SystemAdministrator(
                                oldUser.getUserID(),
                                oldUser.getName(),
                                oldUser.getEmail(),
                                oldUser.getPassword(),
                                oldUser.getAccountStatus(),
                                newRole,
                                newAdminID,
                                new ArrayList<Permission>()
                        );

                    } else {

                        updatedUser = new User(
                                oldUser.getUserID(),
                                oldUser.getName(),
                                oldUser.getEmail(),
                                oldUser.getPassword(),
                                oldUser.getAccountStatus(),
                                newRole
                        );
                    }

                    users.set(i, updatedUser);
                    break;
                }
            }

            if (!userFound) {
                currentRoleLabel.setText("User record no longer exists.");
                return;
            }

            // Save every user, including the modified user.
            try (ObjectOutputStream oos =
                         new ObjectOutputStream(new FileOutputStream(userFile))) {

                for (User user : users) {
                    oos.writeObject(user);
                }
            }

            currentRoleLabel.setText(newRole);
            newRoleComboBox.getSelectionModel().clearSelection();

            System.out.println("User role updated successfully.");

        } catch (Exception e) {
            e.printStackTrace();
            currentRoleLabel.setText("Unable to update user role.");
        }
    }

    // Generate a unique six-digit Admin ID.
    private int generateUniqueAdminID(ArrayList<User> users) {

        Random random = new Random();

        while (true) {

            int adminID = random.nextInt(900000) + 100000;

            boolean exists = false;

            for (User user : users) {

                if (user instanceof SystemAdministrator) {

                    SystemAdministrator admin =
                            (SystemAdministrator) user;

                    if (admin.getAdminID() == adminID) {
                        exists = true;
                        break;
                    }
                }
            }

            if (!exists) {
                return adminID;
            }
        }
    }

    // Read all users from Users.bin.
    private ArrayList<User> readUsers(File userFile)
            throws Exception {

        ArrayList<User> users = new ArrayList<>();

        try (ObjectInputStream ois =
                     new ObjectInputStream(new FileInputStream(userFile))) {

            while (true) {
                try {
                    users.add((User) ois.readObject());
                } catch (EOFException e) {
                    break;
                }
            }
        }

        return users;
    }
}
