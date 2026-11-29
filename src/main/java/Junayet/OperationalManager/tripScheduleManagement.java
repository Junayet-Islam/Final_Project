
package Junayet.OperationalManager;

import com.example.finalproject.Launch;
import com.example.finalproject.Route;
import com.example.finalproject.TripSchedule;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;
import java.time.LocalDate;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class tripScheduleManagement {

    @FXML
    private ComboBox<String> scheduleLaunchComboBox;

    @FXML
    private ComboBox<String> scheduleRouteComboBox;

    @FXML
    private DatePicker departureDatePicker;

    @FXML
    private TextField departureTimeTextField;

    @FXML
    private TextField expectedArrivalTimeTextField;

    @FXML
    private Label errorMessageLabel;

    @FXML
    private TableView<TripSchedule> scheduleTableView;

    @FXML
    private TableColumn<TripSchedule, Integer> scheduleIDTC;

    @FXML
    private TableColumn<TripSchedule, String> scheduleLaunchTC;

    @FXML
    private TableColumn<TripSchedule, String> scheduleRouteTC;

    @FXML
    private TableColumn<TripSchedule, LocalDate> scheduleDateTC;

    @FXML
    private TableColumn<TripSchedule, String> scheduleDepartureTimeTC;

    @FXML
    private TableColumn<TripSchedule, String> scheduleArrivalTimeTC;


    @FXML
    public void initialize() {

        scheduleIDTC.setCellValueFactory(
                new PropertyValueFactory<>("scheduleID"));

        scheduleLaunchTC.setCellValueFactory(
                new PropertyValueFactory<>("launchName"));

        scheduleRouteTC.setCellValueFactory(
                new PropertyValueFactory<>("routeName"));

        scheduleDateTC.setCellValueFactory(
                new PropertyValueFactory<>("departureDate"));

        scheduleDepartureTimeTC.setCellValueFactory(
                new PropertyValueFactory<>("departureTime"));

        scheduleArrivalTimeTC.setCellValueFactory(
                new PropertyValueFactory<>("expectedArrivalTime"));

        loadLaunchesIntoComboBox();
        loadRoutesIntoComboBox();
        loadSchedules();
    }


    // Load launch records into the ComboBox

    private void loadLaunchesIntoComboBox() {

        scheduleLaunchComboBox.getItems().clear();

        ArrayList<Launch> launchList = readLaunches();

        for (int i = 0; i < launchList.size(); i++) {

            Launch launch = launchList.get(i);

            if (launch.getOperationalStatus().equalsIgnoreCase("Operational")) {

                String launchInfo = launch.getLaunchID()
                        + " - " + launch.getLaunchName();

                scheduleLaunchComboBox.getItems().add(launchInfo);
            }
        }
    }


    // Load route records into the ComboBox

    private void loadRoutesIntoComboBox() {

        scheduleRouteComboBox.getItems().clear();

        ArrayList<Route> routeList = readRoutes();

        for (int i = 0; i < routeList.size(); i++) {

            Route route = routeList.get(i);

            String routeInfo = route.getRouteID()
                    + " - " + route.getDepartureGhat()
                    + " to " + route.getDestinationGhat();

            scheduleRouteComboBox.getItems().add(routeInfo);
        }
    }


    // Find the selected Launch object

    private Launch getSelectedLaunch() {

        String selectedLaunch = scheduleLaunchComboBox.getValue();

        if (selectedLaunch == null) {
            return null;
        }

        ArrayList<Launch> launchList = readLaunches();

        for (int i = 0; i < launchList.size(); i++) {

            Launch launch = launchList.get(i);

            String launchInfo = launch.getLaunchID()
                    + " - " + launch.getLaunchName();

            if (launchInfo.equals(selectedLaunch)) {
                return launch;
            }
        }

        return null;
    }


    // Find the selected Route object

    private Route getSelectedRoute() {

        String selectedRoute = scheduleRouteComboBox.getValue();

        if (selectedRoute == null) {
            return null;
        }

        ArrayList<Route> routeList = readRoutes();

        for (int i = 0; i < routeList.size(); i++) {

            Route route = routeList.get(i);

            String routeInfo = route.getRouteID()
                    + " - " + route.getDepartureGhat()
                    + " to " + route.getDestinationGhat();

            if (routeInfo.equals(selectedRoute)) {
                return route;
            }
        }

        return null;
    }


    // Create a new trip schedule

    @FXML
    public void createScheduleButton() {

        Launch selectedLaunch = getSelectedLaunch();
        Route selectedRoute = getSelectedRoute();

        LocalDate departureDate = departureDatePicker.getValue();

        String departureTime = departureTimeTextField.getText().trim();
        String arrivalTime = expectedArrivalTimeTextField.getText().trim();

        if (selectedLaunch == null || selectedRoute == null
                || departureDate == null
                || departureTime.isEmpty() || arrivalTime.isEmpty()) {

            errorMessageLabel.setText("Please fill in all the fields.");
            return;
        }

        if (departureDate.isBefore(LocalDate.now())) {
            errorMessageLabel.setText("Departure date cannot be in the past.");
            return;
        }

        if (!isValidTime(departureTime) || !isValidTime(arrivalTime)) {
            errorMessageLabel.setText("Enter time in HH:mm format.");
            return;
        }

        if (arrivalTime.compareTo(departureTime) <= 0) {
            errorMessageLabel.setText(
                    "Expected arrival must be later than departure.");
            return;
        }

        ArrayList<TripSchedule> scheduleList = readSchedules();

        int scheduleID = generateScheduleID(scheduleList);

        TripSchedule newSchedule = new TripSchedule(
                scheduleID,
                departureDate,
                departureTime,
                arrivalTime,
                selectedLaunch,
                selectedRoute
        );

        if (!newSchedule.createSchedule()) {
            errorMessageLabel.setText("Unable to create schedule.");
            return;
        }

        if (newSchedule.checkScheduleConflict(scheduleList)) {
            errorMessageLabel.setText(
                    "This launch already has a schedule at that date and time.");
            return;
        }

        scheduleList.add(newSchedule);

        saveSchedules(scheduleList);

        errorMessageLabel.setText(
                "Schedule created successfully. ID: " + scheduleID);

        loadSchedules();
    }


    // Update the selected trip schedule

    @FXML
    public void updateScheduleButton() {

        TripSchedule selectedSchedule =
                scheduleTableView.getSelectionModel().getSelectedItem();

        if (selectedSchedule == null) {
            errorMessageLabel.setText(
                    "Please select a schedule from the table first.");
            return;
        }

        Launch selectedLaunch = getSelectedLaunch();
        Route selectedRoute = getSelectedRoute();

        LocalDate departureDate = departureDatePicker.getValue();

        String departureTime = departureTimeTextField.getText().trim();
        String arrivalTime = expectedArrivalTimeTextField.getText().trim();

        if (selectedLaunch == null || selectedRoute == null
                || departureDate == null
                || departureTime.isEmpty() || arrivalTime.isEmpty()) {

            errorMessageLabel.setText("Please fill in all the fields.");
            return;
        }

        if (departureDate.isBefore(LocalDate.now())) {
            errorMessageLabel.setText("Departure date cannot be in the past.");
            return;
        }

        if (!isValidTime(departureTime) || !isValidTime(arrivalTime)) {
            errorMessageLabel.setText("Enter time in HH:mm format.");
            return;
        }

        if (arrivalTime.compareTo(departureTime) <= 0) {
            errorMessageLabel.setText(
                    "Expected arrival must be later than departure.");
            return;
        }

        ArrayList<TripSchedule> scheduleList = readSchedules();

        TripSchedule updatedSchedule = new TripSchedule(
                selectedSchedule.getScheduleID(),
                departureDate,
                departureTime,
                arrivalTime,
                selectedLaunch,
                selectedRoute
        );

        if (updatedSchedule.checkScheduleConflict(scheduleList)) {
            errorMessageLabel.setText(
                    "This launch already has a schedule at that date and time.");
            return;
        }

        for (int i = 0; i < scheduleList.size(); i++) {

            if (scheduleList.get(i).getScheduleID()
                    == selectedSchedule.getScheduleID()) {

                scheduleList.get(i).updateSchedule(
                        selectedLaunch,
                        selectedRoute,
                        departureDate,
                        departureTime,
                        arrivalTime
                );

                break;
            }
        }

        saveSchedules(scheduleList);

        errorMessageLabel.setText("Schedule updated successfully.");

        loadSchedules();
    }


    // Validate time format HH:mm

    private boolean isValidTime(String time) {

        if (time.length() != 5 || time.charAt(2) != ':') {
            return false;
        }

        try {
            int hour = Integer.parseInt(time.substring(0, 2));
            int minute = Integer.parseInt(time.substring(3, 5));

            if (hour < 0 || hour > 23 || minute < 0 || minute > 59) {
                return false;
            }

            return true;

        } catch (NumberFormatException e) {
            return false;
        }
    }


    // Generate a unique Schedule ID

    private int generateScheduleID(ArrayList<TripSchedule> scheduleList) {

        Random random = new Random();

        int scheduleID;
        boolean exists;

        do {
            scheduleID = 100000 + random.nextInt(900000);
            exists = false;

            for (int i = 0; i < scheduleList.size(); i++) {

                if (scheduleList.get(i).getScheduleID() == scheduleID) {
                    exists = true;
                    break;
                }
            }

        } while (exists);

        return scheduleID;
    }


    // Read Launches.bin

    private ArrayList<Launch> readLaunches() {

        ArrayList<Launch> launchList = new ArrayList<>();

        File file = new File("Launches.bin");

        if (!file.exists()) {
            return launchList;
        }

        try {
            ObjectInputStream input = new ObjectInputStream(
                    new FileInputStream(file));

            while (true) {
                Launch launch = (Launch) input.readObject();
                launchList.add(launch);
            }

        } catch (EOFException e) {
            // End of file reached.

        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }

        return launchList;
    }


    // Read Routes.bin

    private ArrayList<Route> readRoutes() {

        ArrayList<Route> routeList = new ArrayList<>();

        File file = new File("Routes.bin");

        if (!file.exists()) {
            return routeList;
        }

        try {
            ObjectInputStream input = new ObjectInputStream(
                    new FileInputStream(file));

            while (true) {
                Route route = (Route) input.readObject();
                routeList.add(route);
            }

        } catch (EOFException e) {
            // End of file reached.

        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }

        return routeList;
    }


    // Read TripSchedules.bin

    private ArrayList<TripSchedule> readSchedules() {

        ArrayList<TripSchedule> scheduleList = new ArrayList<>();

        File file = new File("TripSchedules.bin");

        if (!file.exists()) {
            return scheduleList;
        }

        try {
            ObjectInputStream input = new ObjectInputStream(
                    new FileInputStream(file));

            while (true) {
                TripSchedule schedule =
                        (TripSchedule) input.readObject();

                scheduleList.add(schedule);
            }

        } catch (EOFException e) {
            // End of file reached.

        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }

        return scheduleList;
    }


    // Save TripSchedules.bin

    private void saveSchedules(ArrayList<TripSchedule> scheduleList) {

        try {
            ObjectOutputStream output = new ObjectOutputStream(
                    new FileOutputStream("TripSchedules.bin"));

            for (int i = 0; i < scheduleList.size(); i++) {
                output.writeObject(scheduleList.get(i));
            }

            output.close();

        } catch (IOException e) {
            e.printStackTrace();
            errorMessageLabel.setText("Unable to save schedule.");
        }
    }


    // Display schedules in the TableView

    private void loadSchedules() {

        scheduleTableView.getItems().clear();

        ArrayList<TripSchedule> scheduleList = readSchedules();

        for (int i = 0; i < scheduleList.size(); i++) {
            scheduleTableView.getItems().add(scheduleList.get(i));
        }
    }
}
