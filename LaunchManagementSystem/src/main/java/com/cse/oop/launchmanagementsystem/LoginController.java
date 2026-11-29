package com.cse.oop.launchmanagementsystem;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;

public class LoginController {
    @javafx.fxml.FXML
    private TextField userIdTextField;
    @javafx.fxml.FXML
    private PasswordField passwordField;
    @javafx.fxml.FXML
    private Text errorMessageText;

    @javafx.fxml.FXML
    public void initialize() {
    }

    @javafx.fxml.FXML
    public void loginOnClick(ActionEvent actionEvent) throws IOException {
        if (userIdTextField.getText().trim().isEmpty()) {
            errorMessageText.setText("User ID can't be empty!");
            return;
        }

        if (passwordField.getText().isEmpty()) {
            errorMessageText.setText("Password can't be empty!");
            return;
        }

        int userId;
        try {
            userId = Integer.parseInt(userIdTextField.getText().trim());
        } catch (NumberFormatException e) {
            errorMessageText.setText("User ID must be a number!");
            return;
        }

        ArrayList<User> users = BinFileManager.readAll(BinFileManager.USERS_FILE);
        for (User user : users) {
            if (user.login(userId, passwordField.getText())) {
                HelloApplication.loggedInUser = user;

                String fxml = "crew-dashboard.fxml";
                if (user instanceof LaunchCaptain) {
                    fxml = "captain-dashboard.fxml";
                }

                FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource(fxml));
                Scene scene = new Scene(fxmlLoader.load());
                Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
                stage.setScene(scene);
                stage.show();
                return;
            }
        }

        errorMessageText.setText("Wrong user ID or password!");
    }
}
