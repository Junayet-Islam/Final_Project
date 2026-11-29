
package Junayet.OperationalManager;

import com.example.finalproject.Launch;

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
import java.io.IOException;

import java.util.ArrayList;
import java.util.Random;

public class launchManagementViewController {

    @FXML
    private TextField launchNameTextField;

    @FXML
    private TextField launchCapacityTextField;

    @FXML
    private ComboBox<String> launchStatusComboBox;

    @FXML
    private Label errorMessageLabel;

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


    // Initialize the Launch Management screen
    @FXML
    public void initialize() {

        // Set the table columns
        launchIDTC.setCellValueFactory(
                new PropertyValueFactory<>("launchID")
        );

        launchNameTC.setCellValueFactory(
                new PropertyValueFactory<>("launchName")
        );

        launchCapacityTC.setCellValueFactory(
                new PropertyValueFactory<>("capacity")
        );

        launchStatusTC.setCellValueFactory(
                new PropertyValueFactory<>("operationalStatus")
        );

        // Add operational status options
        launchStatusComboBox.getItems().add("Operational");
        launchStatusComboBox.getItems().add("Under Maintenance");
        launchStatusComboBox.getItems().add("Out of Service");

        // Load existing launches
        loadLaunches();
    }


    // Register a new launch
    @FXML
    public void registerLaunchButton() {

        String launchName = launchNameTextField.getText().trim();
        String capacityText = launchCapacityTextField.getText().trim();
        String launchStatus = launchStatusComboBox.getValue();

        // Check empty fields
        if (launchName.isEmpty() || capacityText.isEmpty()
                || launchStatus == null) {

            errorMessageLabel.setText("Please complete all fields.");
            return;
        }

        // Validate capacity
        int capacity;

        try {

            capacity = Integer.parseInt(capacityText);

            if (capacity <= 0) {
                errorMessageLabel.setText("Capacity must be greater than zero.");
                return;
            }

        } catch (NumberFormatException e) {

            errorMessageLabel.setText("Capacity must contain numbers only.");
            return;
        }

        // Read existing launch records
        ArrayList<Launch> launchList = readLaunches();

        // Generate a unique Launch ID
        int launchID = generateLaunchID(launchList);

        // Create a new Launch object
        Launch newLaunch = new Launch(
                launchID,
                launchName,
                capacity,
                launchStatus
        );

        // Add the new launch to the list
        launchList.add(newLaunch);

        // Save all launch records
        if (saveLaunches(launchList)) {

            errorMessageLabel.setText(
                    "Launch registered successfully. Launch ID: " + launchID
            );

            // Refresh the table
            loadLaunches();

        } else {

            errorMessageLabel.setText("Unable to save launch record.");
        }
    }


    // Generate a unique six-digit Launch ID
    private int generateLaunchID(ArrayList<Launch> launchList) {

        Random random = new Random();

        int launchID;
        boolean alreadyExists;

        do {

            launchID = 100000 + random.nextInt(900000);

            alreadyExists = false;

            for (int i = 0; i < launchList.size(); i++) {

                if (launchList.get(i).getLaunchID() == launchID) {

                    alreadyExists = true;
                    break;
                }
            }

        } while (alreadyExists);

        return launchID;
    }


    // Read all launches from Launches.bin
    private ArrayList<Launch> readLaunches() {

        ArrayList<Launch> launchList = new ArrayList<>();

        File launchFile = new File("Launches.bin");

        if (!launchFile.exists() || launchFile.length() == 0) {
            return launchList;
        }

        try {

            FileInputStream fis = new FileInputStream(launchFile);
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


    // Save all launches into Launches.bin
    private boolean saveLaunches(ArrayList<Launch> launchList) {

        try {

            FileOutputStream fos = new FileOutputStream("Launches.bin");
            ObjectOutputStream oos = new ObjectOutputStream(fos);

            for (int i = 0; i < launchList.size(); i++) {

                oos.writeObject(launchList.get(i));
            }

            oos.close();

            return true;

        } catch (IOException e) {

            e.printStackTrace();

            return false;
        }
    }


    // Load existing launches into the TableView
    private void loadLaunches() {

        ArrayList<Launch> launchList = readLaunches();

        launchTableView.getItems().clear();

        for (int i = 0; i < launchList.size(); i++) {

            launchTableView.getItems().add(launchList.get(i));
        }
    }

}
