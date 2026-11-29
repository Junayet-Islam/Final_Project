
package Junayet.SystemAdministration;

import com.example.finalproject.User;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;

public class SystemAdministratorDashBoardViewController {

    @FXML
    private AnchorPane dashboardBodyAnchorePane;

    @FXML
    private Label saLoggedinUsernameLabel;

    private User loggedInUser;
    @FXML
    private BorderPane adminDashboardBoarderPane;



    // Receive the logged-in user's information
    public void setLoggedInUser(User user) {
        loggedInUser = user;
        saLoggedinUsernameLabel.setText(user.getName());
    }

    // Logout and return to the login page
    @FXML
    public void handleLogoutButtonOnAction(ActionEvent event) {

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/finalproject/login.fxml")
            );

            Scene loginScene = new Scene(loader.load());

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

            stage.setTitle("NodiFlow");
            stage.setScene(loginScene);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void handleProfileButtonOnAction(ActionEvent event) {
    }

    @FXML
    public void handleAdminDashBoardButton(ActionEvent event) {
    }

    @FXML
    public void handleDashboardAddNewUserButton(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Junayet/SystemAdministration/addNewUser.fxml"));

            AnchorPane addNewUserPane = loader.load();

            dashboardBodyAnchorePane.getChildren().clear();

            dashboardBodyAnchorePane.getChildren().add(addNewUserPane);

        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    @FXML
    public void handleDashboardUpdateUserButton(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Junayet/SystemAdministration/updateExistingUser.fxml"));

            AnchorPane addNewUserPane = loader.load();

            dashboardBodyAnchorePane.getChildren().clear();

            dashboardBodyAnchorePane.getChildren().add(addNewUserPane);

        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    @FXML
    public void handleDashboardAccountStatusButton(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/Junayet/SystemAdministration/manageAccountStatus.fxml"
                    )
            );

            AnchorPane accountStatusPane = loader.load();

            dashboardBodyAnchorePane.getChildren().clear();
            dashboardBodyAnchorePane.getChildren().add(accountStatusPane);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void handleDashboardManageUserRoleButton(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Junayet/SystemAdministration/manageUserRole.fxml"));

            AnchorPane rolePane = loader.load();

            dashboardBodyAnchorePane.getChildren().clear();
            dashboardBodyAnchorePane.getChildren().add(rolePane);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void handleDashboardLaunchManagementButton(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Junayet/SystemAdministration/manageLaunch.fxml"));

            AnchorPane launchPane = loader.load();

            dashboardBodyAnchorePane.getChildren().clear();
            dashboardBodyAnchorePane.getChildren().add(launchPane);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void handleDashboardRouteManagementButton(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Junayet/SystemAdministration/routeManagement.fxml"));

            AnchorPane routePane = loader.load();

            dashboardBodyAnchorePane.getChildren().clear();
            dashboardBodyAnchorePane.getChildren().add(routePane);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void handleDashboardSystemRecordsButton(ActionEvent event) {
        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Junayet/SystemAdministration/systemRecords.fxml"));

            AnchorPane recordPane = loader.load();

            dashboardBodyAnchorePane.getChildren().clear();
            dashboardBodyAnchorePane.getChildren().add(recordPane);

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    @FXML
    public void handleDashboardSystemReportsButton(ActionEvent event) {

        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Junayet/SystemAdministration/generateReport.fxml"));

            AnchorPane generateReportpane = loader.load();

            dashboardBodyAnchorePane.getChildren().clear();
            dashboardBodyAnchorePane.getChildren().add(generateReportpane);

        } catch (Exception e) {
            e.printStackTrace();

        }
    }
}
