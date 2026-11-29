
package Junayet.SystemAdministration;

import com.example.finalproject.Launch;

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

public class manageLaunchViewController {

    @FXML
    private TextField LaunchIDTextField;

    @FXML
    private TextField LaunchNameTextField;

    @FXML
    private TextField LaunchCapacityTextField;

    @FXML
    private ComboBox<String> launchStatusComboBox;

    @FXML
    private Label addErrorMessageLabel;

    @FXML
    private TableView<Launch> launchTableView;

    @FXML
    private TableColumn<Launch, Integer> launchIDTC;

    @FXML
    private TableColumn<Launch, String> launchNameTC;

    @FXML
    private TableColumn<Launch, Integer> launchCapacityTC;

    @FXML
    private TableColumn<Launch, String> launchStatusTC;

    private final ObservableList<Launch> launchList =
            FXCollections.observableArrayList();

    private final File launchFile = new File("Launches.bin");

    @FXML
    public void initialize() {

        launchStatusComboBox.getItems().addAll(
                "Operational",
                "Under Maintenance",
                "Out of Service"
        );

        launchIDTC.setCellValueFactory(
                new PropertyValueFactory<>("launchID"));

        launchNameTC.setCellValueFactory(
                new PropertyValueFactory<>("launchName"));

        launchCapacityTC.setCellValueFactory(
                new PropertyValueFactory<>("capacity"));

        launchStatusTC.setCellValueFactory(
                new PropertyValueFactory<>("operationalStatus"));

        loadLaunchTable();
    }

    // Generate a unique six-digit Launch ID.
    @FXML
    public void handleLaunchManagementGenerateIDButton() {

        try {

            ArrayList<Launch> launches = readLaunches();

            Random random = new Random();

            int launchID;
            boolean exists;

            do {
                launchID = random.nextInt(900000) + 100000;
                exists = false;

                for (Launch launch : launches) {
                    if (launch.getLaunchID() == launchID) {
                        exists = true;
                        break;
                    }
                }

            } while (exists);

            LaunchIDTextField.setText(String.valueOf(launchID));

            addErrorMessageLabel.setText("Launch ID generated.");

        } catch (Exception e) {
            e.printStackTrace();
            addErrorMessageLabel.setText("Unable to generate Launch ID.");
        }
    }

    // Add a new launch.
    @FXML
    public void handleAddNewLaunchButton() {

        String idText = LaunchIDTextField.getText().trim();
        String name = LaunchNameTextField.getText().trim();
        String capacityText = LaunchCapacityTextField.getText().trim();
        String status = launchStatusComboBox.getValue();

        if (idText.isEmpty() || name.isEmpty()
                || capacityText.isEmpty() || status == null) {

            addErrorMessageLabel.setText("Please complete all fields.");
            return;
        }

        int launchID;
        int capacity;

        try {
            launchID = Integer.parseInt(idText);
            capacity = Integer.parseInt(capacityText);

            if (launchID < 100000 || launchID > 999999) {
                addErrorMessageLabel.setText("Launch ID must be six digits.");
                return;
            }

            if (capacity <= 0) {
                addErrorMessageLabel.setText("Capacity must be greater than zero.");
                return;
            }

        } catch (NumberFormatException e) {
            addErrorMessageLabel.setText("ID and capacity must be numbers.");
            return;
        }

        try {

            ArrayList<Launch> launches = readLaunches();

            // Check duplicate Launch ID.
            for (Launch launch : launches) {

                if (launch.getLaunchID() == launchID) {
                    addErrorMessageLabel.setText("Launch ID already exists.");
                    return;
                }
            }

            Launch newLaunch = new Launch(
                    launchID, name, capacity, status
            );

            launches.add(newLaunch);

            saveLaunches(launches);

            loadLaunchTable();

            addErrorMessageLabel.setText("Launch added successfully!");

        } catch (Exception e) {
            e.printStackTrace();
            addErrorMessageLabel.setText("Unable to save launch.");
        }
    }

    // Update an existing launch using its Launch ID.
    @FXML
    public void handleUpdateLaunchButton() {

        String idText = LaunchIDTextField.getText().trim();
        String name = LaunchNameTextField.getText().trim();
        String capacityText = LaunchCapacityTextField.getText().trim();
        String status = launchStatusComboBox.getValue();

        if (idText.isEmpty() || name.isEmpty()
                || capacityText.isEmpty() || status == null) {

            addErrorMessageLabel.setText("Please complete all fields.");
            return;
        }

        int launchID;
        int capacity;

        try {
            launchID = Integer.parseInt(idText);
            capacity = Integer.parseInt(capacityText);

            if (capacity <= 0) {
                addErrorMessageLabel.setText("Capacity must be greater than zero.");
                return;
            }

        } catch (NumberFormatException e) {
            addErrorMessageLabel.setText("Invalid Launch ID or capacity.");
            return;
        }

        try {

            ArrayList<Launch> launches = readLaunches();

            boolean found = false;

            for (Launch launch : launches) {

                if (launch.getLaunchID() == launchID) {

                    launch.setLaunchName(name);
                    launch.setCapacity(capacity);
                    launch.setOperationalStatus(status);

                    found = true;
                    break;
                }
            }

            if (!found) {
                addErrorMessageLabel.setText("Launch ID not found.");
                return;
            }

            saveLaunches(launches);

            loadLaunchTable();

            addErrorMessageLabel.setText("Launch updated successfully!");

        } catch (Exception e) {
            e.printStackTrace();
            addErrorMessageLabel.setText("Unable to update launch.");
        }
    }

    // Display all launch records in the TableView.
    private void loadLaunchTable() {

        try {

            launchList.clear();
            launchList.addAll(readLaunches());

            launchTableView.setItems(launchList);

        } catch (Exception e) {
            e.printStackTrace();
            addErrorMessageLabel.setText("Unable to load launch records.");
        }
    }

    // Read all launch objects from Launches.bin.
    private ArrayList<Launch> readLaunches() throws Exception {

        ArrayList<Launch> launches = new ArrayList<>();

        if (!launchFile.exists() || launchFile.length() == 0) {
            return launches;
        }

        try (ObjectInputStream ois =
                     new ObjectInputStream(new FileInputStream(launchFile))) {

            while (true) {

                try {
                    Launch launch = (Launch) ois.readObject();
                    launches.add(launch);

                } catch (EOFException e) {
                    break;
                }
            }
        }

        return launches;
    }

    // Save all launch objects without losing existing records.
    private void saveLaunches(ArrayList<Launch> launches)
            throws Exception {

        try (ObjectOutputStream oos =
                     new ObjectOutputStream(new FileOutputStream(launchFile))) {

            for (Launch launch : launches) {
                oos.writeObject(launch);
            }
        }
    }
}
