
package Junayet.OperationalManager;

import com.example.finalproject.User;

import java.io.IOException;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class operationalManagerDashboardViewController {

    @FXML
    private BorderPane operationalManagerBorderPane;

    @FXML
    private AnchorPane operationalManagerDashboardBodyAnchorePane;

    @FXML
    private Label saLoggedinUsernameLabel;

    // Receive logged-in user's information
    public void setLoggedInUser(User user) {
        saLoggedinUsernameLabel.setText(user.getName());
    }

    @FXML
    public void initialize() {
    }

    // Logout
    @FXML
    public void handleLogoutButtonOnAction(ActionEvent actionEvent) {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/example/finalproject/login.fxml"
                    )
            );

            Scene scene = new Scene(loader.load());

            Stage stage = (Stage) ((Node) actionEvent.getSource())
                    .getScene().getWindow();

            stage.setTitle("NodiFlow - Login");
            stage.setScene(scene);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Dashboard navigation
    @FXML
    public void handleOperationalManagerDashBoardButton(ActionEvent actionEvent) {
    }

    @FXML
    public void launchManagementButton(ActionEvent actionEvent) {
    }

    @FXML
    public void launchRouteAssignmentButton(ActionEvent actionEvent) {
    }

    @FXML
    public void scheduleManagementButton(ActionEvent actionEvent) {
    }

    @FXML
    public void crewAssignmentButton(ActionEvent actionEvent) {
    }

    @FXML
    public void tripManagementButton(ActionEvent actionEvent) {
    }

    @FXML
    public void launchAvailabilityButton(ActionEvent actionEvent) {
    }

    @FXML
    public void tripBookingStatusButton(ActionEvent actionEvent) {
    }

    @FXML
    public void operationsReportsButton(ActionEvent actionEvent) {
    }

    @FXML
    public void handleProfileButtonOnAction(ActionEvent actionEvent) {
    }
}
