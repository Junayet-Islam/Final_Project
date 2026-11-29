
package Junayet.OperationalManager;

import com.example.finalproject.User;
import com.example.finalproject.TripSchedule;
import com.example.finalproject.CrewAssignment;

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
import java.time.LocalTime;

import javafx.fxml.FXML;

import javafx.scene.control.ComboBox;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;


public class crewAssignmentViewController {

    @FXML
    private ComboBox<String> crewTripComboBox;

    @FXML
    private ComboBox<String> captainComboBox;

    @FXML
    private CheckBox crewMember1CheckBox;

    @FXML
    private CheckBox crewMember2CheckBox;

    @FXML
    private CheckBox crewMember3CheckBox;

    @FXML
    private Label errorMessageLabel;

    @FXML
    private TableView<CrewAssignment> crewAssignmentTableView;

    @FXML
    private TableColumn<CrewAssignment, String> crewTripTC;

    @FXML
    private TableColumn<CrewAssignment, String> crewCaptainTC;

    @FXML
    private TableColumn<CrewAssignment, String> crewMembersTC;


    private ArrayList<User> crewMemberList = new ArrayList<>();


    @FXML
    public void initialize() {

        crewTripTC.setCellValueFactory(
                new PropertyValueFactory<>("tripName"));

        crewCaptainTC.setCellValueFactory(
                new PropertyValueFactory<>("captainName"));

        crewMembersTC.setCellValueFactory(
                new PropertyValueFactory<>("crewMembersName"));

        loadScheduledTrips();
        loadCaptains();
        loadCrewMembers();
        loadAssignments();
    }


    // Load scheduled trips into the ComboBox

    private void loadScheduledTrips() {

        crewTripComboBox.getItems().clear();

        ArrayList<TripSchedule> scheduleList = readSchedules();

        for (int i = 0; i < scheduleList.size(); i++) {

            TripSchedule schedule = scheduleList.get(i);

            String tripInfo = schedule.getScheduleID()
                    + " - " + schedule.getLaunchName()
                    + " - " + schedule.getRouteName()
                    + " - " + schedule.getDepartureDate();

            crewTripComboBox.getItems().add(tripInfo);
        }
    }


    // Load active Launch Captains

    private void loadCaptains() {

        captainComboBox.getItems().clear();

        ArrayList<User> userList = readUsers();

        for (int i = 0; i < userList.size(); i++) {

            User user = userList.get(i);

            if (user.getUserRole().equalsIgnoreCase("Launch Captain")
                    && user.getAccountStatus().equalsIgnoreCase("Active")) {

                String captainInfo = user.getUserID()
                        + " - " + user.getName();

                captainComboBox.getItems().add(captainInfo);
            }
        }
    }


    // Load active Crew Members into the three CheckBoxes

    private void loadCrewMembers() {

        crewMemberList.clear();

        ArrayList<User> userList = readUsers();

        for (int i = 0; i < userList.size(); i++) {

            User user = userList.get(i);

            if (user.getUserRole().equalsIgnoreCase("Crew Member")
                    && user.getAccountStatus().equalsIgnoreCase("Active")) {

                crewMemberList.add(user);
            }
        }

        crewMember1CheckBox.setSelected(false);
        crewMember2CheckBox.setSelected(false);
        crewMember3CheckBox.setSelected(false);

        crewMember1CheckBox.setDisable(true);
        crewMember2CheckBox.setDisable(true);
        crewMember3CheckBox.setDisable(true);

        if (crewMemberList.size() > 0) {
            crewMember1CheckBox.setText(
                    crewMemberList.get(0).getName()
                            + " (" + crewMemberList.get(0).getUserID() + ")");

            crewMember1CheckBox.setDisable(false);
        }

        if (crewMemberList.size() > 1) {
            crewMember2CheckBox.setText(
                    crewMemberList.get(1).getName()
                            + " (" + crewMemberList.get(1).getUserID() + ")");

            crewMember2CheckBox.setDisable(false);
        }

        if (crewMemberList.size() > 2) {
            crewMember3CheckBox.setText(
                    crewMemberList.get(2).getName()
                            + " (" + crewMemberList.get(2).getUserID() + ")");

            crewMember3CheckBox.setDisable(false);
        }
    }


    // Get selected scheduled trip

    private TripSchedule getSelectedSchedule() {

        String selectedTrip = crewTripComboBox.getValue();

        if (selectedTrip == null) {
            return null;
        }

        ArrayList<TripSchedule> scheduleList = readSchedules();

        for (int i = 0; i < scheduleList.size(); i++) {

            TripSchedule schedule = scheduleList.get(i);

            String tripInfo = schedule.getScheduleID()
                    + " - " + schedule.getLaunchName()
                    + " - " + schedule.getRouteName()
                    + " - " + schedule.getDepartureDate();

            if (tripInfo.equals(selectedTrip)) {
                return schedule;
            }
        }

        return null;
    }


    // Get selected captain

    private User getSelectedCaptain() {

        String selectedCaptain = captainComboBox.getValue();

        if (selectedCaptain == null) {
            return null;
        }

        ArrayList<User> userList = readUsers();

        for (int i = 0; i < userList.size(); i++) {

            User user = userList.get(i);

            String captainInfo = user.getUserID()
                    + " - " + user.getName();

            if (captainInfo.equals(selectedCaptain)) {
                return user;
            }
        }

        return null;
    }


    // Get selected crew member IDs

    private ArrayList<Integer> getSelectedCrewMemberIDs() {

        ArrayList<Integer> selectedIDs = new ArrayList<>();

        if (crewMember1CheckBox.isSelected()
                && crewMemberList.size() > 0) {

            selectedIDs.add(crewMemberList.get(0).getUserID());
        }

        if (crewMember2CheckBox.isSelected()
                && crewMemberList.size() > 1) {

            selectedIDs.add(crewMemberList.get(1).getUserID());
        }

        if (crewMember3CheckBox.isSelected()
                && crewMemberList.size() > 2) {

            selectedIDs.add(crewMemberList.get(2).getUserID());
        }

        return selectedIDs;
    }


    // Check captain and crew availability

    @FXML
    public void checkCrewAvailabilityButton() {

        TripSchedule schedule = getSelectedSchedule();
        User captain = getSelectedCaptain();

        ArrayList<Integer> crewIDs = getSelectedCrewMemberIDs();

        if (schedule == null || captain == null || crewIDs.isEmpty()) {
            errorMessageLabel.setText(
                    "Select a trip, captain and at least one crew member.");
            return;
        }

        if (crewIDs.contains(captain.getUserID())) {
            errorMessageLabel.setText(
                    "Captain cannot also be assigned as a crew member.");
            return;
        }

        if (hasDuplicateCrewIDs(crewIDs)) {
            errorMessageLabel.setText(
                    "A crew member has been selected more than once.");
            return;
        }

        ArrayList<CrewAssignment> assignmentList = readAssignments();

        for (int i = 0; i < assignmentList.size(); i++) {

            CrewAssignment assignment = assignmentList.get(i);

            if (assignment.getScheduleId() == schedule.getScheduleID()
                    && assignment.getAssignmentStatus().equalsIgnoreCase("Assigned")) {

                errorMessageLabel.setText(
                        "This trip already has a crew assignment.");
                return;
            }

            if (hasStaffConflict(assignment, schedule,
                    captain.getUserID(), crewIDs)) {

                errorMessageLabel.setText(
                        "Captain or crew member has an overlapping assignment.");
                return;
            }
        }

        errorMessageLabel.setText(
                "Captain and crew members are available.");
    }


    // Confirm and save crew assignment

    @FXML
    public void confirmCrewAssignmentButton() {

        TripSchedule schedule = getSelectedSchedule();
        User captain = getSelectedCaptain();

        ArrayList<Integer> crewIDs = getSelectedCrewMemberIDs();

        if (schedule == null || captain == null || crewIDs.isEmpty()) {
            errorMessageLabel.setText(
                    "Select a trip, captain and at least one crew member.");
            return;
        }

        if (crewIDs.contains(captain.getUserID())) {
            errorMessageLabel.setText(
                    "Captain cannot also be assigned as a crew member.");
            return;
        }

        if (hasDuplicateCrewIDs(crewIDs)) {
            errorMessageLabel.setText(
                    "A crew member has been selected more than once.");
            return;
        }

        ArrayList<CrewAssignment> assignmentList = readAssignments();

        for (int i = 0; i < assignmentList.size(); i++) {

            CrewAssignment existing = assignmentList.get(i);

            if (existing.getScheduleId() == schedule.getScheduleID()
                    && existing.getAssignmentStatus().equalsIgnoreCase("Assigned")) {

                errorMessageLabel.setText(
                        "This trip already has a crew assignment.");
                return;
            }

            if (hasStaffConflict(existing, schedule,
                    captain.getUserID(), crewIDs)) {

                errorMessageLabel.setText(
                        "Captain or crew member has an overlapping assignment.");
                return;
            }
        }

        String crewNames = "";

        for (int i = 0; i < crewIDs.size(); i++) {

            User crew = findUser(crewIDs.get(i));

            if (crew != null) {

                if (!crewNames.isEmpty()) {
                    crewNames = crewNames + ", ";
                }

                crewNames = crewNames + crew.getName();
            }
        }

        CrewAssignment newAssignment = new CrewAssignment(
                generateAssignmentID(assignmentList),
                schedule.getScheduleID(),
                captain.getUserID(),
                crewIDs,
                "Assigned",
                schedule.getLaunchName() + " - " + schedule.getRouteName(),
                captain.getName(),
                crewNames
        );

        if (!newAssignment.assignStaff()) {
            errorMessageLabel.setText("Unable to assign staff.");
            return;
        }

        assignmentList.add(newAssignment);

        saveAssignments(assignmentList);

        errorMessageLabel.setText(
                "Crew assignment confirmed successfully.");

        loadAssignments();
    }


    // Check if selected crew IDs are duplicated

    private boolean hasDuplicateCrewIDs(ArrayList<Integer> crewIDs) {

        for (int i = 0; i < crewIDs.size(); i++) {

            for (int j = i + 1; j < crewIDs.size(); j++) {

                if (crewIDs.get(i).equals(crewIDs.get(j))) {
                    return true;
                }
            }
        }

        return false;
    }


    // Find a User by ID

    private User findUser(int userID) {

        ArrayList<User> userList = readUsers();

        for (int i = 0; i < userList.size(); i++) {

            if (userList.get(i).getUserID() == userID) {
                return userList.get(i);
            }
        }

        return null;
    }


    // Check overlapping assignment for the selected staff

    private boolean hasStaffConflict(CrewAssignment existing,
                                     TripSchedule selectedSchedule,
                                     int captainID,
                                     ArrayList<Integer> crewIDs) {

        if (!existing.getAssignmentStatus().equalsIgnoreCase("Assigned")) {
            return false;
        }

        TripSchedule existingSchedule =
                findSchedule(existing.getScheduleId());

        if (existingSchedule == null) {
            return false;
        }

        if (!existingSchedule.getDepartureDate()
                .equals(selectedSchedule.getDepartureDate())) {
            return false;
        }

        if (!timesOverlap(existingSchedule, selectedSchedule)) {
            return false;
        }

        if (existing.getCaptainId() == captainID) {
            return true;
        }

        if (existing.getCrewMemberIds().contains(captainID)) {
            return true;
        }

        if (crewIDs.contains(existing.getCaptainId())) {
            return true;
        }

        for (int i = 0; i < crewIDs.size(); i++) {

            if (existing.getCrewMemberIds().contains(crewIDs.get(i))) {
                return true;
            }
        }

        return false;
    }


    // Check whether two scheduled trips overlap

    private boolean timesOverlap(TripSchedule first,
                                 TripSchedule second) {

        LocalTime firstStart =
                LocalTime.parse(first.getDepartureTime());

        LocalTime firstEnd =
                LocalTime.parse(first.getExpectedArrivalTime());

        LocalTime secondStart =
                LocalTime.parse(second.getDepartureTime());

        LocalTime secondEnd =
                LocalTime.parse(second.getExpectedArrivalTime());

        return firstStart.isBefore(secondEnd)
                && secondStart.isBefore(firstEnd);
    }


    // Find schedule by ID

    private TripSchedule findSchedule(int scheduleID) {

        ArrayList<TripSchedule> scheduleList = readSchedules();

        for (int i = 0; i < scheduleList.size(); i++) {

            if (scheduleList.get(i).getScheduleID() == scheduleID) {
                return scheduleList.get(i);
            }
        }

        return null;
    }


    // Generate unique assignment ID

    private int generateAssignmentID(
            ArrayList<CrewAssignment> assignmentList) {

        Random random = new Random();

        int assignmentID;
        boolean exists;

        do {
            assignmentID = 100000 + random.nextInt(900000);
            exists = false;

            for (int i = 0; i < assignmentList.size(); i++) {

                if (assignmentList.get(i).getAssignmentId()
                        == assignmentID) {

                    exists = true;
                    break;
                }
            }

        } while (exists);

        return assignmentID;
    }


    // Read Users.bin

    private ArrayList<User> readUsers() {

        ArrayList<User> userList = new ArrayList<>();

        File file = new File("Users.bin");

        if (!file.exists()) {
            return userList;
        }

        try {
            ObjectInputStream input = new ObjectInputStream(
                    new FileInputStream(file));

            while (true) {
                User user = (User) input.readObject();
                userList.add(user);
            }

        } catch (EOFException e) {
            // End of file reached.

        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }

        return userList;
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


    // Read CrewAssignments.bin

    private ArrayList<CrewAssignment> readAssignments() {

        ArrayList<CrewAssignment> assignmentList = new ArrayList<>();

        File file = new File("CrewAssignments.bin");

        if (!file.exists()) {
            return assignmentList;
        }

        try {
            ObjectInputStream input = new ObjectInputStream(
                    new FileInputStream(file));

            while (true) {
                CrewAssignment assignment =
                        (CrewAssignment) input.readObject();

                assignmentList.add(assignment);
            }

        } catch (EOFException e) {
            // End of file reached.

        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }

        return assignmentList;
    }


    // Save CrewAssignments.bin

    private void saveAssignments(
            ArrayList<CrewAssignment> assignmentList) {

        try {
            ObjectOutputStream output = new ObjectOutputStream(
                    new FileOutputStream("CrewAssignments.bin"));

            for (int i = 0; i < assignmentList.size(); i++) {
                output.writeObject(assignmentList.get(i));
            }

            output.close();

        } catch (IOException e) {
            e.printStackTrace();
            errorMessageLabel.setText("Unable to save crew assignment.");
        }
    }


    // Display assigned crew records

    private void loadAssignments() {

        crewAssignmentTableView.getItems().clear();

        ArrayList<CrewAssignment> assignmentList = readAssignments();

        for (int i = 0; i < assignmentList.size(); i++) {
            crewAssignmentTableView.getItems().add(
                    assignmentList.get(i));
        }
    }
}
