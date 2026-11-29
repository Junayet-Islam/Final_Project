
package Junayet.OperationalManager;

import com.example.finalproject.Launch;
import com.example.finalproject.Route;
import com.example.finalproject.LaunchRouteAssignment;

import javafx.fxml.FXML;

import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.EOFException;
import java.io.IOException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Random;

public class launchRouteManagementViewController {

    @FXML
    private ComboBox<String> assignmentLaunchComboBox;

    @FXML
    private ComboBox<String> assignmentRouteComboBox;

    @FXML
    private Label errorMessageLabel;

    @FXML
    private TableView<LaunchRouteAssignment> assignmentTableView;

    @FXML
    private TableColumn<LaunchRouteAssignment, String> assignmentLaunchTC;

    @FXML
    private TableColumn<LaunchRouteAssignment, String> assignmentRouteTC;

    @FXML
    private TableColumn<LaunchRouteAssignment, String> assignmentStatusTC;


    // Initialize the screen
    @FXML
    public void initialize() {

        // Set TableView columns
        assignmentLaunchTC.setCellValueFactory(
                new PropertyValueFactory<>("launchName")
        );

        assignmentRouteTC.setCellValueFactory(
                new PropertyValueFactory<>("routeName")
        );

        assignmentStatusTC.setCellValueFactory(
                new PropertyValueFactory<>("status")
        );

        // Load available launches and routes
        loadLaunchesIntoComboBox();
        loadRoutesIntoComboBox();

        // Display saved assignments
        loadAssignmentsIntoTable();
    }


    // Load launches into the Launch ComboBox
    private void loadLaunchesIntoComboBox() {

        ArrayList<Launch> launchList = readLaunches();

        assignmentLaunchComboBox.getItems().clear();

        for (int i = 0; i < launchList.size(); i++) {

            Launch launch = launchList.get(i);

            String launchDetails = launch.getLaunchID()
                    + " - " + launch.getLaunchName();

            assignmentLaunchComboBox.getItems().add(launchDetails);
        }
    }


    // Load routes into the Route ComboBox
    private void loadRoutesIntoComboBox() {

        ArrayList<Route> routeList = readRoutes();

        assignmentRouteComboBox.getItems().clear();

        for (int i = 0; i < routeList.size(); i++) {

            Route route = routeList.get(i);

            String routeDetails = route.getRouteID()
                    + " - " + route.getDepartureGhat()
                    + " to " + route.getDestinationGhat();

            assignmentRouteComboBox.getItems().add(routeDetails);
        }
    }


    // Check whether the selected launch is available
    @FXML
    public void checkLaunchAvailabilityButton() {

        Launch selectedLaunch = getSelectedLaunch();

        Route selectedRoute = getSelectedRoute();

        if (selectedLaunch == null || selectedRoute == null) {

            errorMessageLabel.setText(
                    "Please select both a launch and a route."
            );

            return;
        }

        if (!selectedLaunch.getOperationalStatus()
                .equalsIgnoreCase("Operational")) {

            errorMessageLabel.setText(
                    "Selected launch is not operational."
            );

            return;
        }

        ArrayList<LaunchRouteAssignment> assignmentList =
                readAssignments();

        LaunchRouteAssignment temporaryAssignment =
                new LaunchRouteAssignment(
                        0,
                        LocalDate.now(),
                        "Assigned",
                        selectedLaunch,
                        selectedRoute
                );

        if (temporaryAssignment.checkConflict(assignmentList)) {

            errorMessageLabel.setText(
                    "This launch already has an assignment today."
            );

            return;
        }

        errorMessageLabel.setText(
                "Selected launch is available for assignment."
        );
    }


    // Assign the selected launch to the selected route
    @FXML
    public void assignLaunchButton() {

        Launch selectedLaunch = getSelectedLaunch();

        Route selectedRoute = getSelectedRoute();

        // Check selections
        if (selectedLaunch == null || selectedRoute == null) {

            errorMessageLabel.setText(
                    "Please select both a launch and a route."
            );

            return;
        }

        // Check operational status
        if (!selectedLaunch.getOperationalStatus()
                .equalsIgnoreCase("Operational")) {

            errorMessageLabel.setText(
                    "Cannot assign a non-operational launch."
            );

            return;
        }

        // Read existing assignments
        ArrayList<LaunchRouteAssignment> assignmentList =
                readAssignments();

        // Generate unique assignment ID
        int assignmentID = generateAssignmentID(assignmentList);

        // Create new assignment
        LaunchRouteAssignment newAssignment =
                new LaunchRouteAssignment(
                        assignmentID,
                        LocalDate.now(),
                        "Pending",
                        selectedLaunch,
                        selectedRoute
                );

        // Check the assignment
        if (!newAssignment.assignLaunch()) {

            errorMessageLabel.setText(
                    "Unable to create launch assignment."
            );

            return;
        }

        // Check for conflicting assignments
        if (newAssignment.checkConflict(assignmentList)) {

            errorMessageLabel.setText(
                    "This launch already has an assignment today."
            );

            return;
        }

        // Confirm assignment
        if (!newAssignment.confirm()) {

            errorMessageLabel.setText(
                    "Unable to confirm assignment."
            );

            return;
        }

        // Add assignment to the list
        assignmentList.add(newAssignment);

        // Save assignment records
        if (saveAssignments(assignmentList)) {

            errorMessageLabel.setText(
                    "Launch assigned successfully. Assignment ID: "
                            + assignmentID
            );

            loadAssignmentsIntoTable();

        } else {

            errorMessageLabel.setText(
                    "Unable to save launch assignment."
            );
        }
    }


    // Find selected Launch object
    private Launch getSelectedLaunch() {

        String selectedValue =
                assignmentLaunchComboBox.getValue();

        if (selectedValue == null) {
            return null;
        }

        ArrayList<Launch> launchList = readLaunches();

        for (int i = 0; i < launchList.size(); i++) {

            Launch launch = launchList.get(i);

            String launchDetails = launch.getLaunchID()
                    + " - " + launch.getLaunchName();

            if (launchDetails.equals(selectedValue)) {
                return launch;
            }
        }

        return null;
    }


    // Find selected Route object
    private Route getSelectedRoute() {

        String selectedValue =
                assignmentRouteComboBox.getValue();

        if (selectedValue == null) {
            return null;
        }

        ArrayList<Route> routeList = readRoutes();

        for (int i = 0; i < routeList.size(); i++) {

            Route route = routeList.get(i);

            String routeDetails = route.getRouteID()
                    + " - " + route.getDepartureGhat()
                    + " to " + route.getDestinationGhat();

            if (routeDetails.equals(selectedValue)) {
                return route;
            }
        }

        return null;
    }


    // Generate a unique six-digit Assignment ID
    private int generateAssignmentID(
            ArrayList<LaunchRouteAssignment> assignmentList) {

        Random random = new Random();

        int assignmentID;
        boolean alreadyExists;

        do {

            assignmentID = 100000 + random.nextInt(900000);

            alreadyExists = false;

            for (int i = 0; i < assignmentList.size(); i++) {

                if (assignmentList.get(i).getAssignmentId()
                        == assignmentID) {

                    alreadyExists = true;
                    break;
                }
            }

        } while (alreadyExists);

        return assignmentID;
    }


    // Read Launch records
    private ArrayList<Launch> readLaunches() {

        ArrayList<Launch> launchList = new ArrayList<>();

        File file = new File("Launches.bin");

        if (!file.exists() || file.length() == 0) {
            return launchList;
        }

        try {

            FileInputStream fis = new FileInputStream(file);
            ObjectInputStream ois = new ObjectInputStream(fis);

            while (true) {

                try {

                    Launch launch = (Launch) ois.readObject();

                    launchList.add(launch);

                } catch (EOFException e) {

                    break;
                }
            }

            ois.close();

        } catch (Exception e) {

            e.printStackTrace();
        }

        return launchList;
    }


    // Read Route records
    private ArrayList<Route> readRoutes() {

        ArrayList<Route> routeList = new ArrayList<>();

        File file = new File("Routes.bin");

        if (!file.exists() || file.length() == 0) {
            return routeList;
        }

        try {

            FileInputStream fis = new FileInputStream(file);
            ObjectInputStream ois = new ObjectInputStream(fis);

            while (true) {

                try {

                    Route route = (Route) ois.readObject();

                    routeList.add(route);

                } catch (EOFException e) {

                    break;
                }
            }

            ois.close();

        } catch (Exception e) {

            e.printStackTrace();
        }

        return routeList;
    }


    // Read saved Launch-Route assignments
    private ArrayList<LaunchRouteAssignment> readAssignments() {

        ArrayList<LaunchRouteAssignment> assignmentList =
                new ArrayList<>();

        File file = new File("LaunchRouteAssignments.bin");

        if (!file.exists() || file.length() == 0) {
            return assignmentList;
        }

        try {

            FileInputStream fis = new FileInputStream(file);
            ObjectInputStream ois = new ObjectInputStream(fis);

            while (true) {

                try {

                    LaunchRouteAssignment assignment =
                            (LaunchRouteAssignment) ois.readObject();

                    assignmentList.add(assignment);

                } catch (EOFException e) {

                    break;
                }
            }

            ois.close();

        } catch (Exception e) {

            e.printStackTrace();
        }

        return assignmentList;
    }


    // Save all assignments
    private boolean saveAssignments(
            ArrayList<LaunchRouteAssignment> assignmentList) {

        try {

            FileOutputStream fos =
                    new FileOutputStream("LaunchRouteAssignments.bin");

            ObjectOutputStream oos = new ObjectOutputStream(fos);

            for (int i = 0; i < assignmentList.size(); i++) {

                oos.writeObject(assignmentList.get(i));
            }

            oos.close();

            return true;

        } catch (IOException e) {

            e.printStackTrace();

            return false;
        }
    }


    // Display saved assignments in the TableView
    private void loadAssignmentsIntoTable() {

        ArrayList<LaunchRouteAssignment> assignmentList =
                readAssignments();

        assignmentTableView.getItems().clear();

        for (int i = 0; i < assignmentList.size(); i++) {

            assignmentTableView.getItems().add(
                    assignmentList.get(i)
            );
        }
    }

}
