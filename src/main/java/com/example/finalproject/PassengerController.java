
package com.example.finalproject;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.time.LocalDate;

public class PassengerController {

    // Search fields
    @FXML
    private TextField destinationField;

    @FXML
    private DatePicker travelDatePicker;

    // Launch table
    @FXML
    private TableView<Launch> launchTable;

    @FXML
    private TableColumn<Launch, String> launchNameColumn;

    @FXML
    private TableColumn<Launch, String> routeColumn;

    @FXML
    private TableColumn<Launch, String> departureColumn;

    @FXML
    private TableColumn<Launch, String> fareColumn;

    @FXML
    private TableColumn<Launch, String> seatsColumn;

    // Booking fields
    @FXML
    private TextField passengerNameField;

    @FXML
    private TextField phoneField;

    @FXML
    private TextField selectedLaunchField;

    @FXML
    private TextField seatField;

    @FXML
    private TextField fareField;

    private final ObservableList<Launch> launchList =
            FXCollections.observableArrayList();
    private final ObservableList<Booking> bookingList =
            FXCollections.observableArrayList();

    private int ticketCounter = 1001;

    // Booking history table
    @FXML
    private TableView<Booking> bookingTable;

    @FXML
    private TableColumn<Booking, String> ticketIdColumn;

    @FXML
    private TableColumn<Booking, String> bookedLaunchColumn;

    @FXML
    private TableColumn<Booking, String> bookedSeatColumn;

    @FXML
    private TableColumn<Booking, String> bookedFareColumn;

    @FXML
    private TableColumn<Booking, String> statusColumn;

    @FXML
    private TableColumn<Booking, String> dateColumn;

    // Load sample launches when the screen opens
    @FXML
    public void initialize() {

        launchNameColumn.setCellValueFactory(
                new PropertyValueFactory<>("launchName"));

        routeColumn.setCellValueFactory(
                new PropertyValueFactory<>("route"));

        departureColumn.setCellValueFactory(
                new PropertyValueFactory<>("departure"));

        fareColumn.setCellValueFactory(
                new PropertyValueFactory<>("fare"));

        seatsColumn.setCellValueFactory(
                new PropertyValueFactory<>("seats"));

        launchList.addAll(
                new Launch("MV Sundarban", "Dhaka - Barishal",
                        "08:00 AM", "500", "45", "2026-11-29"),

                new Launch("MV Green Line", "Dhaka - Barishal",
                        "10:00 AM", "700", "30", "2026-11-29"),

                new Launch("MV Kirtonkhola", "Dhaka - Barishal",
                        "09:00 PM", "600", "25", "2026-11-30"),

                new Launch("MV Ocean Express", "Dhaka - Chandpur",
                        "07:00 AM", "350", "40", "2026-11-29"),

                new Launch("MV Adventure", "Dhaka - Bhola",
                        "08:30 PM", "550", "35", "2026-11-30")
        );

        launchTable.setItems(launchList);
        // Configure booking history table
        ticketIdColumn.setCellValueFactory(
                new PropertyValueFactory<>("ticketId"));

        bookedLaunchColumn.setCellValueFactory(
                new PropertyValueFactory<>("launchName"));

        bookedSeatColumn.setCellValueFactory(
                new PropertyValueFactory<>("seat"));

        bookedFareColumn.setCellValueFactory(
                new PropertyValueFactory<>("fare"));

        statusColumn.setCellValueFactory(
                new PropertyValueFactory<>("status"));

        dateColumn.setCellValueFactory(
                new PropertyValueFactory<>("bookingDate"));

        bookingTable.setItems(bookingList);

        // Select a launch to fill booking fields
        launchTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, newValue) -> {

                    if (newValue != null) {
                        selectedLaunchField.setText(
                                newValue.getLaunchName());

                        fareField.setText(newValue.getFare());
                    }
                });
    }

    // Search launches
    @FXML
    private void searchLaunches() {

        String destination =
                destinationField.getText().trim().toLowerCase();

        LocalDate date = travelDatePicker.getValue();

        if (destination.isEmpty() || date == null) {
            showMessage("Please enter destination and travel date.");
            return;
        }

        ObservableList<Launch> results =
                FXCollections.observableArrayList();

        for (Launch launch : launchList) {

            if (launch.getRoute().toLowerCase().contains(destination)
                    && launch.getTravelDate().equals(date.toString())) {

                results.add(launch);
            }
        }

        launchTable.setItems(results);

        if (results.isEmpty()) {
            showMessage("No launches found for your search.");
        }
    }

    // Clear search
    @FXML
    private void clearSearch() {

        destinationField.clear();
        travelDatePicker.setValue(null);

        launchTable.setItems(launchList);
    }

    private void showMessage(String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Passenger System");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Launch data class
    public static class Launch {

        private final String launchName;
        private final String route;
        private final String departure;
        private final String fare;
        private final String seats;
        private final String travelDate;

        public Launch(String launchName, String route,
                      String departure, String fare,
                      String seats, String travelDate) {

            this.launchName = launchName;
            this.route = route;
            this.departure = departure;
            this.fare = fare;
            this.seats = seats;
            this.travelDate = travelDate;
        }

        public String getLaunchName() {
            return launchName;
        }

        public String getRoute() {
            return route;
        }

        public String getDeparture() {
            return departure;
        }

        public String getFare() {
            return fare;
        }

        public String getSeats() {
            return seats;
        }

        public String getTravelDate() {
            return travelDate;
        }
    }

    @FXML

    private void bookTicket() {

        String name = passengerNameField.getText().trim();
        String phone = phoneField.getText().trim();
        String launch = selectedLaunchField.getText().trim();
        String seat = seatField.getText().trim();
        String fare = fareField.getText().trim();

        if (name.isEmpty() || phone.isEmpty()
                || launch.isEmpty() || seat.isEmpty()
                || fare.isEmpty()) {

            showMessage("Please complete all booking details.");
            return;
        }

        // Check whether the seat is already booked
        for (Booking booking : bookingList) {

            if (booking.getLaunchName().equals(launch)
                    && booking.getSeat().equalsIgnoreCase(seat)
                    && !booking.getStatus().equals("Cancelled")) {

                showMessage("This seat is already booked!");
                return;
            }
        }

        // Generate ticket ID
        String ticketId = "T" + ticketCounter++;

        // Create booking
        Booking newBooking = new Booking(
                ticketId,
                name,
                phone,
                launch,
                seat,
                fare,
                "Pending Payment",
                LocalDate.now().toString()
        );

        // Add booking to history
        bookingList.add(newBooking);

        showMessage("Ticket booked successfully!\n"
                + "Ticket ID: " + ticketId);

        // Clear booking fields
        passengerNameField.clear();
        phoneField.clear();
        selectedLaunchField.clear();
        seatField.clear();
        fareField.clear();

        launchTable.getSelectionModel().clearSelection();
    }

    public static class Booking {

        private final String ticketId;
        private final String passengerName;
        private final String phone;
        private final String launchName;
        private final String seat;
        private final String fare;
        private String status;
        private final String bookingDate;

        public Booking(String ticketId, String passengerName,
                       String phone, String launchName,
                       String seat, String fare,
                       String status, String bookingDate) {

            this.ticketId = ticketId;
            this.passengerName = passengerName;
            this.phone = phone;
            this.launchName = launchName;
            this.seat = seat;
            this.fare = fare;
            this.status = status;
            this.bookingDate = bookingDate;
        }

        public String getTicketId() {
            return ticketId;
        }

        public String getPassengerName() {
            return passengerName;
        }

        public String getPhone() {
            return phone;
        }

        public String getLaunchName() {
            return launchName;
        }

        public String getSeat() {
            return seat;
        }

        public String getFare() {
            return fare;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }


        public String getBookingDate() {
            return bookingDate;
        }
    }
    @FXML

    private void makePayment() {

        Booking selectedBooking =
                bookingTable.getSelectionModel().getSelectedItem();

        if (selectedBooking == null) {
            showMessage("Please select a ticket from Booking History.");
            return;
        }

        if (!selectedBooking.getStatus().equals("Pending Payment")) {
            showMessage("This ticket cannot be paid for.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Payment");
        confirmation.setHeaderText("Confirm Ticket Payment");
        confirmation.setContentText(
                "Ticket ID: " + selectedBooking.getTicketId()
                        + "\nFare: " + selectedBooking.getFare()
                        + "\n\nConfirm payment?"
        );

        if (confirmation.showAndWait().orElse(ButtonType.CANCEL)
                == ButtonType.OK) {

            selectedBooking.setStatus("Confirmed");
            bookingTable.refresh();

            showMessage("Payment successful! Ticket confirmed.");
        }
    }
    @FXML
    private void viewTicket() {

        Booking booking =
                bookingTable.getSelectionModel().getSelectedItem();

        if (booking == null) {
            showMessage("Please select a ticket first.");
            return;
        }

        showMessage(
                "TICKET DETAILS\n\n"
                        + "Ticket ID: " + booking.getTicketId()
                        + "\nPassenger: " + booking.getPassengerName()
                        + "\nPhone: " + booking.getPhone()
                        + "\nLaunch: " + booking.getLaunchName()
                        + "\nSeat: " + booking.getSeat()
                        + "\nFare: " + booking.getFare()
                        + "\nStatus: " + booking.getStatus()
                        + "\nBooking Date: " + booking.getBookingDate()
        );
    }
    @FXML
    private void cancelTicket() {

        Booking booking =
                bookingTable.getSelectionModel().getSelectedItem();

        if (booking == null) {
            showMessage("Please select a ticket first.");
            return;
        }

        if (booking.getStatus().equals("Cancelled")) {
            showMessage("This ticket is already cancelled.");
            return;
        }


        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Cancel Ticket");
        confirmation.setHeaderText("Cancel Ticket");
        confirmation.setContentText(
                "Are you sure you want to cancel ticket "
                        + booking.getTicketId() + "?"
        );

        if (confirmation.showAndWait().orElse(ButtonType.CANCEL)
                == ButtonType.OK) {

            booking.setStatus("Cancelled");
            bookingTable.refresh();

            showMessage("Ticket cancelled successfully.");

        }
    }
    @FXML
    private void goToFinance(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("financedashboard.fxml"));

            Parent root = loader.load();

            Stage stage = (Stage) ((Node) event.getSource())
                    .getScene().getWindow();

            stage.setScene(new Scene(root));
            stage.setTitle("Finance Officer Management");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}