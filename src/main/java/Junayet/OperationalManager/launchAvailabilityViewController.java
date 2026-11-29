
package Junayet.OperationalManager;

import com.example.finalproject.Launch;
import com.example.finalproject.Route;
import com.example.finalproject.LaunchRouteAssignment;
import com.example.finalproject.TripSchedule;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.property.SimpleStringProperty;

import java.io.File;
import java.io.FileInputStream;
import java.io.ObjectInputStream;
import java.io.EOFException;

import java.time.LocalDate;
import java.util.ArrayList;

public class launchAvailabilityViewController {

    @FXML
    private DatePicker availabilityDatePicker;

    @FXML
    private ComboBox<String> availabilityRouteComboBox;

    @FXML
    private Label availabilityErrorLabel;

    @FXML
    private TableView<LaunchAvailabilityRow> availabilityTableView;

    @FXML
    private TableColumn<LaunchAvailabilityRow, Integer> availabilityLaunchIDTC;

    @FXML
    private TableColumn<LaunchAvailabilityRow, String> availabilityLaunchNameTC;

    @FXML
    private TableColumn<LaunchAvailabilityRow, String> availabilityStatusTC;

    @FXML
    private Label selectedLaunchDetailsLabel;


    private ArrayList<Launch> launchList = new ArrayList<>();
    private ArrayList<Route> routeList = new ArrayList<>();
    private ArrayList<LaunchRouteAssignment> assignmentList =
            new ArrayList<>();
    private ArrayList<TripSchedule> scheduleList = new ArrayList<>();


    // Temporary table row class for displaying availability information

    public class LaunchAvailabilityRow {

        private Launch launch;
        private String availabilityStatus;
        private String reason;

        public LaunchAvailabilityRow(
                Launch launch,
                String availabilityStatus,
                String reason) {

            this.launch = launch;
            this.availabilityStatus = availabilityStatus;
            this.reason = reason;
        }

        public int getLaunchID() {
            return launch.getLaunchID();
        }

        public String getLaunchName() {
            return launch.getLaunchName();
        }

        public String getAvailabilityStatus() {
            return availabilityStatus;
        }

        public Launch getLaunch() {
            return launch;
        }

        public String getReason() {
            return reason;
        }
    }


    @FXML
    public void initialize() {

        availabilityLaunchIDTC.setCellValueFactory(
                new PropertyValueFactory<>("launchID"));

        availabilityLaunchNameTC.setCellValueFactory(
                new PropertyValueFactory<>("launchName"));

        availabilityStatusTC.setCellValueFactory(
                cellData -> new SimpleStringProperty(
                        cellData.getValue().getAvailabilityStatus()));

        loadLaunches();
        loadRoutes();
        loadAssignments();
        loadSchedules();

        loadRouteComboBox();

        // Show details when a launch is selected from the table

        availabilityTableView.setOnMouseClicked(event -> {
            showSelectedLaunchDetails();
        });
    }


    // Load launches

    private void loadLaunches() {

        launchList.clear();

        File file = new File("Launches.bin");

        if (!file.exists()) {
            return;
        }

        try {
            ObjectInputStream input =
                    new ObjectInputStream(new FileInputStream(file));

            while (true) {
                Launch launch = (Launch) input.readObject();
                launchList.add(launch);
            }

        } catch (EOFException e) {
            // End of file reached
        } catch (Exception e) {
            availabilityErrorLabel.setText(
                    "Error loading launch records.");
        }
    }


    // Load routes

    private void loadRoutes() {

        routeList.clear();

        File file = new File("Routes.bin");

        if (!file.exists()) {
            return;
        }

        try {
            ObjectInputStream input =
                    new ObjectInputStream(new FileInputStream(file));

            while (true) {
                Route route = (Route) input.readObject();
                routeList.add(route);
            }

        } catch (EOFException e) {
            // End of file reached
        } catch (Exception e) {
            availabilityErrorLabel.setText(
                    "Error loading route records.");
        }
    }


    // Load launch-route assignments

    private void loadAssignments() {

        assignmentList.clear();

        File file = new File("LaunchRouteAssignments.bin");

        if (!file.exists()) {
            return;
        }

        try {
            ObjectInputStream input =
                    new ObjectInputStream(new FileInputStream(file));

            while (true) {
                LaunchRouteAssignment assignment =
                        (LaunchRouteAssignment) input.readObject();

                assignmentList.add(assignment);
            }

        } catch (EOFException e) {
            // End of file reached
        } catch (Exception e) {
            availabilityErrorLabel.setText(
                    "Error loading launch assignments.");
        }
    }


    // Load trip schedules

    private void loadSchedules() {

        scheduleList.clear();

        File file = new File("TripSchedules.bin");

        if (!file.exists()) {
            return;
        }

        try {
            ObjectInputStream input =
                    new ObjectInputStream(new FileInputStream(file));

            while (true) {
                TripSchedule schedule =
                        (TripSchedule) input.readObject();

                scheduleList.add(schedule);
            }

        } catch (EOFException e) {
            // End of file reached
        } catch (Exception e) {
            availabilityErrorLabel.setText(
                    "Error loading trip schedules.");
        }
    }


    // Load route names into the ComboBox

    private void loadRouteComboBox() {

        availabilityRouteComboBox.getItems().clear();

        for (int i = 0; i < routeList.size(); i++) {

            Route route = routeList.get(i);

            String routeName =
                    route.getDepartureGhat() + " - "
                            + route.getDestinationGhat();

            availabilityRouteComboBox.getItems().add(routeName);
        }
    }


    // Check launch availability for selected date and route

    @FXML
    public void searchAvailabilityButton() {

        availabilityErrorLabel.setText("");
        selectedLaunchDetailsLabel.setText("");

        availabilityTableView.getItems().clear();

        LocalDate selectedDate =
                availabilityDatePicker.getValue();

        String selectedRouteName =
                availabilityRouteComboBox.getValue();

        if (selectedDate == null || selectedRouteName == null) {

            availabilityErrorLabel.setText(
                    "Please select a travel date and route.");
            return;
        }

        if (selectedDate.isBefore(LocalDate.now())) {

            availabilityErrorLabel.setText(
                    "Travel date cannot be in the past.");
            return;
        }

        Route selectedRoute = null;

        for (int i = 0; i < routeList.size(); i++) {

            Route route = routeList.get(i);

            String routeName =
                    route.getDepartureGhat() + " - "
                            + route.getDestinationGhat();

            if (routeName.equals(selectedRouteName)) {

                selectedRoute = route;
                break;
            }
        }

        if (selectedRoute == null) {

            availabilityErrorLabel.setText(
                    "Selected route was not found.");
            return;
        }

        // Check every launch

        for (int i = 0; i < launchList.size(); i++) {

            Launch launch = launchList.get(i);

            String status = "Available";
            String reason = "Launch is available for the selected route and date.";

            // Check operational status

            if (!launch.getOperationalStatus()
                    .equalsIgnoreCase("Operational")) {

                status = "Unavailable";
                reason = "Launch is not operational.";
            }

            // Check whether the launch is assigned to the selected route

            boolean routeAssigned = false;

            for (int j = 0; j < assignmentList.size(); j++) {

                LaunchRouteAssignment assignment =
                        assignmentList.get(j);

                if (assignment.getLaunch().getLaunchID()
                        == launch.getLaunchID()
                        && assignment.getRoute().getRouteID()
                        == selectedRoute.getRouteID()
                        && !assignment.getStatus()
                        .equalsIgnoreCase("Cancelled")) {

                    routeAssigned = true;
                    break;
                }
            }

            if (!routeAssigned) {

                status = "Unavailable";
                reason = "Launch is not assigned to this route.";
            }

            // Check whether the launch already has a trip
            // scheduled on the selected date

            for (int j = 0; j < scheduleList.size(); j++) {

                TripSchedule schedule = scheduleList.get(j);

                if (schedule.getLaunch().getLaunchID()
                        == launch.getLaunchID()
                        && schedule.getDepartureDate()
                        .equals(selectedDate)) {

                    status = "Unavailable";
                    reason = "Launch already has a scheduled trip on this date.";
                    break;
                }
            }

            LaunchAvailabilityRow row =
                    new LaunchAvailabilityRow(
                            launch,
                            status,
                            reason
                    );

            availabilityTableView.getItems().add(row);
        }

        if (availabilityTableView.getItems().isEmpty()) {

            availabilityErrorLabel.setText(
                    "No launch records found.");
        } else {

            availabilityErrorLabel.setText(
                    "Availability results loaded.");
        }
    }


    // Display the details of the selected launch

    private void showSelectedLaunchDetails() {

        LaunchAvailabilityRow selectedRow =
                availabilityTableView.getSelectionModel()
                        .getSelectedItem();

        if (selectedRow == null) {
            return;
        }

        Launch launch = selectedRow.getLaunch();

        String details = "";

        details = details + "Launch ID: "
                + launch.getLaunchID() + "\n";

        details = details + "Launch Name: "
                + launch.getLaunchName() + "\n";

        details = details + "Capacity: "
                + launch.getCapacity() + "\n";

        details = details + "Operational Status: "
                + launch.getOperationalStatus() + "\n";

        details = details + "Availability: "
                + selectedRow.getAvailabilityStatus() + "\n";

        details = details + "Reason: "
                + selectedRow.getReason();

        selectedLaunchDetailsLabel.setText(details);
    }

}
