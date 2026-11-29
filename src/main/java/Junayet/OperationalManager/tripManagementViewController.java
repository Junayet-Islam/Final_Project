
package Junayet.OperationalManager;

import com.example.finalproject.Trip;
import com.example.finalproject.TripSchedule;
import com.example.finalproject.Route;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.EOFException;

import java.time.LocalDate;
import java.time.LocalTime;

import java.util.ArrayList;

public class tripManagementViewController {

    @FXML
    private TextField tripSearchTextField;

    @FXML
    private TableView<Trip> tripSearchTableView;

    @FXML
    private TableColumn<Trip, Integer> tripIDTC;

    @FXML
    private TableColumn<Trip, String> tripLaunchTC;

    @FXML
    private TableColumn<Trip, String> tripRouteTC;

    @FXML
    private TableColumn<Trip, String> tripDateTC;

    @FXML
    private TableColumn<Trip, String> tripStatusTC;

    @FXML
    private ComboBox<String> updateTripRouteComboBox;

    @FXML
    private DatePicker updateTripDatePicker;

    @FXML
    private TextField updateTripDepartureTimeTextField;

    @FXML
    private TextField updateTripArrivalTimeTextField;

    @FXML
    private Label errorMessageLabel;

    @FXML
    private Label modifyErrorMessageLabel;


    private ArrayList<Trip> tripList = new ArrayList<>();
    private ArrayList<TripSchedule> scheduleList = new ArrayList<>();
    private ArrayList<Route> routeList = new ArrayList<>();

    private Trip selectedTrip;


    @FXML
    public void initialize() {

        tripIDTC.setCellValueFactory(
                new PropertyValueFactory<>("tripID"));

        tripLaunchTC.setCellValueFactory(
                new PropertyValueFactory<>("launchName"));

        tripRouteTC.setCellValueFactory(
                new PropertyValueFactory<>("routeName"));

        tripDateTC.setCellValueFactory(
                new PropertyValueFactory<>("departureDate"));

        tripStatusTC.setCellValueFactory(
                new PropertyValueFactory<>("tripStatus"));

        loadSchedules();
        loadRoutes();
        loadTrips();

        // Create a Trip record for any schedule that does not
        // already have a corresponding Trip record.

        createMissingTrips();

        saveTrips();

        loadRouteComboBox();
    }


    // Load all trip schedules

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
            errorMessageLabel.setText(
                    "Error loading trip schedules.");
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
            errorMessageLabel.setText(
                    "Error loading routes.");
        }
    }


    // Load existing Trip records

    private void loadTrips() {

        tripList.clear();

        File file = new File("Trips.bin");

        if (!file.exists()) {
            return;
        }

        try {
            ObjectInputStream input =
                    new ObjectInputStream(new FileInputStream(file));

            while (true) {
                Trip trip = (Trip) input.readObject();

                // Connect the Trip with the latest schedule record.

                for (int i = 0; i < scheduleList.size(); i++) {

                    if (trip.getTripSchedule().getScheduleID()
                            == scheduleList.get(i).getScheduleID()) {

                        trip.setTripSchedule(scheduleList.get(i));
                        break;
                    }
                }

                tripList.add(trip);
            }

        } catch (EOFException e) {
            // End of file reached
        } catch (Exception e) {
            errorMessageLabel.setText(
                    "Error loading trips.");
        }
    }


    // Create Trip records for schedules that do not have one

    private void createMissingTrips() {

        for (int i = 0; i < scheduleList.size(); i++) {

            TripSchedule schedule = scheduleList.get(i);

            boolean found = false;

            for (int j = 0; j < tripList.size(); j++) {

                if (tripList.get(j).getTripSchedule()
                        .getScheduleID() == schedule.getScheduleID()) {

                    found = true;
                    break;
                }
            }

            if (!found) {

                int tripID = generateTripID();

                Trip trip = new Trip(
                        tripID,
                        "Scheduled",
                        "Not Cancelled",
                        schedule
                );

                tripList.add(trip);
            }
        }
    }


    // Generate a unique six-digit Trip ID

    private int generateTripID() {

        int tripID;
        boolean exists;

        do {
            tripID = 100000 + (int) (Math.random() * 900000);

            exists = false;

            for (int i = 0; i < tripList.size(); i++) {

                if (tripList.get(i).getTripID() == tripID) {
                    exists = true;
                    break;
                }
            }

        } while (exists);

        return tripID;
    }


    // Load routes into the ComboBox

    private void loadRouteComboBox() {

        updateTripRouteComboBox.getItems().clear();

        for (int i = 0; i < routeList.size(); i++) {

            Route route = routeList.get(i);

            String routeName =
                    route.getDepartureGhat() + " - "
                            + route.getDestinationGhat();

            updateTripRouteComboBox.getItems().add(routeName);
        }
    }


    // Search Trip by Trip ID

    @FXML
    public void searchTripButton() {

        errorMessageLabel.setText("");
        modifyErrorMessageLabel.setText("");

        tripSearchTableView.getItems().clear();

        selectedTrip = null;

        String searchText = tripSearchTextField.getText();

        if (searchText == null || searchText.trim().isEmpty()) {

            errorMessageLabel.setText("Enter a Trip ID.");
            return;
        }

        int searchID;

        try {
            searchID = Integer.parseInt(searchText.trim());

        } catch (NumberFormatException e) {

            errorMessageLabel.setText(
                    "Trip ID must be a number.");
            return;
        }

        for (int i = 0; i < tripList.size(); i++) {

            Trip trip = tripList.get(i);

            if (trip.getTripID() == searchID) {

                tripSearchTableView.getItems().add(trip);

                selectedTrip = trip;

                tripSearchTableView.getSelectionModel()
                        .select(trip);

                loadSelectedTripDetails();

                return;
            }
        }

        errorMessageLabel.setText("Trip not found.");
    }


    // Load selected Trip information into the input fields

    private void loadSelectedTripDetails() {

        if (selectedTrip == null) {
            return;
        }

        TripSchedule schedule = selectedTrip.getTripSchedule();

        updateTripRouteComboBox.setValue(
                schedule.getRouteName());

        updateTripDatePicker.setValue(
                schedule.getDepartureDate());

        updateTripDepartureTimeTextField.setText(
                schedule.getDepartureTime());

        updateTripArrivalTimeTextField.setText(
                schedule.getExpectedArrivalTime());

        if (selectedTrip.getTripStatus().equalsIgnoreCase("Cancelled")) {

            modifyErrorMessageLabel.setText(
                    "This trip has already been cancelled.");
        }
    }


    // Save changes to the selected Trip

    @FXML
    public void saveTripChangesButton() {

        modifyErrorMessageLabel.setText("");

        if (selectedTrip == null) {

            modifyErrorMessageLabel.setText(
                    "Search and select a trip first.");
            return;
        }

        if (selectedTrip.getTripStatus().equalsIgnoreCase("Cancelled")) {

            modifyErrorMessageLabel.setText(
                    "Cancelled trips cannot be modified.");
            return;
        }

        String selectedRoute =
                updateTripRouteComboBox.getValue();

        LocalDate selectedDate =
                updateTripDatePicker.getValue();

        String departureTime =
                updateTripDepartureTimeTextField.getText();

        String arrivalTime =
                updateTripArrivalTimeTextField.getText();

        if (selectedRoute == null || selectedDate == null
                || departureTime == null || arrivalTime == null
                || departureTime.trim().isEmpty()
                || arrivalTime.trim().isEmpty()) {

            modifyErrorMessageLabel.setText(
                    "Please complete all fields.");
            return;
        }

        if (selectedDate.isBefore(LocalDate.now())) {

            modifyErrorMessageLabel.setText(
                    "Departure date cannot be in the past.");
            return;
        }

        LocalTime departure;
        LocalTime arrival;

        try {
            departure = LocalTime.parse(departureTime);
            arrival = LocalTime.parse(arrivalTime);

        } catch (Exception e) {

            modifyErrorMessageLabel.setText(
                    "Enter time in HH:mm format.");
            return;
        }

        if (!arrival.isAfter(departure)) {

            modifyErrorMessageLabel.setText(
                    "Arrival time must be after departure time.");
            return;
        }

        Route selectedRouteObject = null;

        for (int i = 0; i < routeList.size(); i++) {

            String routeName =
                    routeList.get(i).getDepartureGhat()
                            + " - "
                            + routeList.get(i).getDestinationGhat();

            if (routeName.equals(selectedRoute)) {

                selectedRouteObject = routeList.get(i);
                break;
            }
        }

        if (selectedRouteObject == null) {

            modifyErrorMessageLabel.setText(
                    "Selected route was not found.");
            return;
        }

        TripSchedule oldSchedule =
                selectedTrip.getTripSchedule();

        // Check for another schedule using the same launch,
        // date and departure time.

        for (int i = 0; i < scheduleList.size(); i++) {

            TripSchedule otherSchedule = scheduleList.get(i);

            if (otherSchedule.getScheduleID()
                    != oldSchedule.getScheduleID()) {

                if (otherSchedule.getLaunch().getLaunchID()
                        == oldSchedule.getLaunch().getLaunchID()
                        && otherSchedule.getDepartureDate()
                        .equals(selectedDate)
                        && otherSchedule.getDepartureTime()
                        .equals(departureTime)) {

                    modifyErrorMessageLabel.setText(
                            "This launch already has a trip at that time.");
                    return;
                }
            }
        }

        // Update the existing TripSchedule

        oldSchedule.setRoute(selectedRouteObject);
        oldSchedule.setDepartureDate(selectedDate);
        oldSchedule.setDepartureTime(departureTime);
        oldSchedule.setExpectedArrivalTime(arrivalTime);

        selectedTrip.modifyTrip(oldSchedule);

        saveSchedules();
        saveTrips();

        tripSearchTableView.refresh();

        modifyErrorMessageLabel.setText(
                "Trip updated successfully.");
    }


    // Cancel the selected Trip

    @FXML
    public void cancelTripButton() {

        modifyErrorMessageLabel.setText("");

        if (selectedTrip == null) {

            modifyErrorMessageLabel.setText(
                    "Search and select a trip first.");
            return;
        }

        if (selectedTrip.getTripStatus().equalsIgnoreCase("Cancelled")) {

            modifyErrorMessageLabel.setText(
                    "This trip is already cancelled.");
            return;
        }

        selectedTrip.cancelTrip();

        saveTrips();

        tripSearchTableView.refresh();

        modifyErrorMessageLabel.setText(
                "Trip cancelled successfully.");
    }


    // Save all Trip records

    private void saveTrips() {

        try {
            ObjectOutputStream output =
                    new ObjectOutputStream(
                            new FileOutputStream("Trips.bin"));

            for (int i = 0; i < tripList.size(); i++) {
                output.writeObject(tripList.get(i));
            }

            output.close();

        } catch (Exception e) {

            modifyErrorMessageLabel.setText(
                    "Error saving trip records.");
        }
    }


    // Save all updated TripSchedule records

    private void saveSchedules() {

        try {
            ObjectOutputStream output =
                    new ObjectOutputStream(
                            new FileOutputStream("TripSchedules.bin"));

            for (int i = 0; i < scheduleList.size(); i++) {
                output.writeObject(scheduleList.get(i));
            }

            output.close();

        } catch (Exception e) {

            modifyErrorMessageLabel.setText(
                    "Error saving trip schedules.");
        }
    }

}
