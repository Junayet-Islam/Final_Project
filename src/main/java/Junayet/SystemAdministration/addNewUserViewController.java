package Junayet.SystemAdministration;

import com.example.finalproject.AppendableObjectOutputStream;
import com.example.finalproject.User;
import javafx.event.ActionEvent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.*;
import java.util.ArrayList;

public class addNewUserViewController
{
    @javafx.fxml.FXML
    private TableView<User> addUserTableView;
    @javafx.fxml.FXML
    private TableColumn<User, Integer> addUserIdTC;
    @javafx.fxml.FXML
    private TextField addUserPasswordTextField;
    @javafx.fxml.FXML
    private Label addErrorMessageLabel;
    @javafx.fxml.FXML
    private TextField addUserEmailTextField;
    @javafx.fxml.FXML
    private TableColumn<User, String> addUserNameTC;
    @javafx.fxml.FXML
    private TableColumn<User, String> addUserRoleTC;
    @javafx.fxml.FXML
    private ComboBox<String> addAccountStatusComboBox;
    @javafx.fxml.FXML
    private ComboBox<String> addUserRoleComboBox;
    @javafx.fxml.FXML
    private TableColumn<User, String> addUserEmailTC;
    @javafx.fxml.FXML
    private TextField addUserNameTextField;
    @javafx.fxml.FXML
    private TableColumn<User, String> addAccountStatusTC;

    @javafx.fxml.FXML
    public void initialize() {
//        private String userID;
//        private String name, email, password, accountStatus, userRole;

        addUserIdTC.setCellValueFactory(new PropertyValueFactory<>("userID"));
        addUserNameTC.setCellValueFactory(new PropertyValueFactory<>("name"));
        addUserEmailTC.setCellValueFactory(new PropertyValueFactory<>("email"));
        addUserRoleTC.setCellValueFactory(new PropertyValueFactory<>("userRole"));
        addAccountStatusTC.setCellValueFactory(new PropertyValueFactory<>("accountStatus"));

        addUserRoleComboBox.getItems().addAll("System Administrator", "Operation Manager","Ticketing Officer", "Online Booking Officer", "Launch Captain", "Crew Member", "Passenger", "Finance Officer");
        addAccountStatusComboBox.getItems().addAll(    "Active", "Inactive", "Suspended");

    }



    ArrayList<User> userArrayList = new ArrayList<>();

    @javafx.fxml.FXML
    public void handleAddNewUserButton(ActionEvent actionEvent) {

        String name = addUserNameTextField.getText().trim();
        String email = addUserEmailTextField.getText().trim();
        String password = addUserPasswordTextField.getText().trim();
        String userRole = addUserRoleComboBox.getValue();
        String accountStatus = addAccountStatusComboBox.getValue();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()
                || userRole == null || accountStatus == null) {

            addErrorMessageLabel.setText("Please fill in all fields.");
            return;
        }

        try {

            File user = new File("Users.bin");


            int userID = 0;
            boolean idExists = true;

            while (idExists) {

                userID = new java.util.Random().nextInt(900000) + 100000;
                idExists = false;

                if (user.exists() && user.length() > 0) {

                    FileInputStream fis = new FileInputStream(user);
                    ObjectInputStream ois = new ObjectInputStream(fis);

                    try {
                        while (true) {

                            User existingUser = (User) ois.readObject();

                            if (existingUser.getUserID() == userID) {
                                idExists = true;
                                break;
                            }
                        }
                    } catch (EOFException e) {
                        // End of file reached
                    }

                    ois.close();
                }
            }

            // Generate Admin ID only for System Administrator
            int adminID = 0;

            if (userRole.equals("System Administrator")) {

                boolean adminIdExists = true;

                while (adminIdExists) {

                    adminID = new java.util.Random().nextInt(900000) + 100000;
                    adminIdExists = false;

                    if (user.exists() && user.length() > 0) {

                        FileInputStream fis = new FileInputStream(user);
                        ObjectInputStream ois = new ObjectInputStream(fis);

                        try {
                            while (true) {

                                User existingUser = (User) ois.readObject();

                                if (existingUser instanceof SystemAdministrator) {

                                    SystemAdministrator existingAdmin =
                                            (SystemAdministrator) existingUser;

                                    if (existingAdmin.getAdminID() == adminID) {
                                        adminIdExists = true;
                                        break;
                                    }
                                }
                            }
                        } catch (EOFException e) {
                            // End of file reached
                        }

                        ois.close();
                    }
                }


                SystemAdministrator admin = new SystemAdministrator(
                        userID, name, email, password,
                        accountStatus, userRole, adminID,
                        new ArrayList<>()
                );

                userArrayList.add(admin);

            } else {


                User newUser = new User(
                        userID, name, email, password, accountStatus, userRole
                );

                userArrayList.add(newUser);
            }

            // Save accounts in Users.bin
            FileOutputStream fos;
            ObjectOutputStream oos;

            if (user.exists() && user.length() > 0) {

                fos = new FileOutputStream(user, true);
                oos = new AppendableObjectOutputStream(fos);

            } else {

                fos = new FileOutputStream(user);
                oos = new ObjectOutputStream(fos);
            }

            for (User u : userArrayList) {
                oos.writeObject(u);
            }

            oos.close();
            userArrayList.clear();

            // Display saved accounts in TableView
            FileInputStream fis = new FileInputStream(user);
            ObjectInputStream ois = new ObjectInputStream(fis);

            addUserTableView.getItems().clear();



                try {
                    while (true) {
                    User savedUser = (User) ois.readObject();
                    addUserTableView.getItems().add(savedUser);
            }}
            catch (EOFException e) {
                // End of file reached
            }
                ois.close();



            if (userRole.equals("System Administrator")) {
                addErrorMessageLabel.setText("Account created! User ID: " + userID + " | Admin ID: " + adminID);
            } else {
                addErrorMessageLabel.setText("Account created! User ID: " + userID);
            }

        } catch (Exception e) {
            e.printStackTrace();
            addErrorMessageLabel.setText("An error occurred while creating the account.");
        }
    }


}
