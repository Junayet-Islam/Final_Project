
package Junayet.SystemAdministration;

import com.example.finalproject.Route;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Random;

public class routeManagementViewController {

    @FXML
    private TextField routeIDTextField;

    @FXML
    private TextField departureGhatTextFIeld;

    @FXML
    private TextField intermediateGhatsTextField;

    @FXML
    private ComboBox<String> destinationGhatComboBox;

    @FXML
    private Label addErrorMessageLabel;

    @FXML
    private TableView<Route> routeTableView;

    @FXML
    private TableColumn<Route, Integer> routeIDTC;

    @FXML
    private TableColumn<Route, String> departureGhatTC;

    @FXML
    private TableColumn<Route, String> destinationGhatTC;

    @FXML
    private TableColumn<Route, String> intermediateGhatTC;

    private final ObservableList<Route> routeList =
            FXCollections.observableArrayList();

    private final File routeFile = new File("Routes.bin");

    @FXML
    public void initialize() {

        destinationGhatComboBox.setEditable(true);

        routeIDTC.setCellValueFactory(
                new PropertyValueFactory<>("routeID"));

        departureGhatTC.setCellValueFactory(
                new PropertyValueFactory<>("departureGhat"));

        destinationGhatTC.setCellValueFactory(
                new PropertyValueFactory<>("destinationGhat"));

        intermediateGhatTC.setCellValueFactory(
                new PropertyValueFactory<>("intermediateGhats"));

        loadRouteTable();
    }

    // Generate a unique six-digit Route ID.
    @FXML
    public void handleRouteManagementGenerateIDButton() {

        try {

            ArrayList<Route> routes = readRoutes();

            Random random = new Random();

            int routeID;
            boolean exists;

            do {
                routeID = random.nextInt(900000) + 100000;
                exists = false;

                for (Route route : routes) {
                    if (route.getRouteID() == routeID) {
                        exists = true;
                        break;
                    }
                }

            } while (exists);

            routeIDTextField.setText(String.valueOf(routeID));
            addErrorMessageLabel.setText("Route ID generated.");

        } catch (Exception e) {
            e.printStackTrace();
            addErrorMessageLabel.setText("Unable to generate Route ID.");
        }
    }

    // Add a new route.
    @FXML
    public void handleAddNewRouteButton() {

        String idText = routeIDTextField.getText().trim();
        String departure = departureGhatTextFIeld.getText().trim();
        String destination = destinationGhatComboBox.getEditor()
                .getText().trim();
        String intermediate = intermediateGhatsTextField.getText().trim();

        if (idText.isEmpty() || departure.isEmpty()
                || destination.isEmpty()) {

            addErrorMessageLabel.setText(
                    "Enter Route ID, departure and destination ghat.");
            return;
        }

        int routeID;

        try {
            routeID = Integer.parseInt(idText);

            if (routeID < 100000 || routeID > 999999) {
                addErrorMessageLabel.setText("Route ID must be six digits.");
                return;
            }

        } catch (NumberFormatException e) {
            addErrorMessageLabel.setText("Route ID must contain numbers only.");
            return;
        }

        if (departure.equalsIgnoreCase(destination)) {
            addErrorMessageLabel.setText(
                    "Departure and destination cannot be the same.");
            return;
        }

        try {

            ArrayList<Route> routes = readRoutes();

            for (Route route : routes) {

                if (route.getRouteID() == routeID) {
                    addErrorMessageLabel.setText("Route ID already exists.");
                    return;
                }
            }

            Route newRoute = new Route(
                    routeID, departure, destination, intermediate
            );

            routes.add(newRoute);

            saveRoutes(routes);
            loadRouteTable();

            addErrorMessageLabel.setText("Route added successfully!");

        } catch (Exception e) {
            e.printStackTrace();
            addErrorMessageLabel.setText("Unable to save route.");
        }
    }

    // Update an existing route using Route ID.
    @FXML
    public void handleUpdateRouteButton() {

        String idText = routeIDTextField.getText().trim();
        String departure = departureGhatTextFIeld.getText().trim();
        String destination = destinationGhatComboBox.getEditor()
                .getText().trim();
        String intermediate = intermediateGhatsTextField.getText().trim();

        if (idText.isEmpty() || departure.isEmpty()
                || destination.isEmpty()) {

            addErrorMessageLabel.setText("Please complete the required fields.");
            return;
        }

        int routeID;

        try {
            routeID = Integer.parseInt(idText);
        } catch (NumberFormatException e) {
            addErrorMessageLabel.setText("Invalid Route ID.");
            return;
        }

        if (departure.equalsIgnoreCase(destination)) {
            addErrorMessageLabel.setText(
                    "Departure and destination cannot be the same.");
            return;
        }

        try {

            ArrayList<Route> routes = readRoutes();

            boolean found = false;

            for (Route route : routes) {

                if (route.getRouteID() == routeID) {

                    route.setDepartureGhat(departure);
                    route.setDestinationGhat(destination);
                    route.setIntermediateGhats(intermediate);

                    found = true;
                    break;
                }
            }

            if (!found) {
                addErrorMessageLabel.setText("Route ID not found.");
                return;
            }

            saveRoutes(routes);
            loadRouteTable();

            addErrorMessageLabel.setText("Route updated successfully!");

        } catch (Exception e) {
            e.printStackTrace();
            addErrorMessageLabel.setText("Unable to update route.");
        }
    }

    // Display all routes in the TableView.
    private void loadRouteTable() {

        try {
            routeList.clear();
            routeList.addAll(readRoutes());

            routeTableView.setItems(routeList);

        } catch (Exception e) {
            e.printStackTrace();
            addErrorMessageLabel.setText("Unable to load route records.");
        }
    }

    // Read all routes from Routes.bin.
    private ArrayList<Route> readRoutes() throws Exception {

        ArrayList<Route> routes = new ArrayList<>();

        if (!routeFile.exists() || routeFile.length() == 0) {
            return routes;
        }

        try (ObjectInputStream ois =
                     new ObjectInputStream(new FileInputStream(routeFile))) {

            while (true) {
                try {
                    routes.add((Route) ois.readObject());
                } catch (EOFException e) {
                    break;
                }
            }
        }

        return routes;
    }

    // Save all routes without overwriting individual records.
    private void saveRoutes(ArrayList<Route> routes) throws Exception {

        try (ObjectOutputStream oos =
                     new ObjectOutputStream(new FileOutputStream(routeFile))) {

            for (Route route : routes) {
                oos.writeObject(route);
            }
        }
    }
}
