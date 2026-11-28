
package com.example.finalproject;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class FinanceController {

    @FXML
    private TextField ticketIdField;

    @FXML
    private TextField amountField;

    @FXML
    private TextField paymentMethodField;

    @FXML
    private TextField searchTicketField;

    @FXML
    private TableView<PaymentRecord> paymentTable;

    @FXML
    private TableColumn<PaymentRecord, String> ticketIdColumn;

    @FXML
    private TableColumn<PaymentRecord, String> amountColumn;

    @FXML
    private TableColumn<PaymentRecord, String> paymentMethodColumn;

    @FXML
    private TableColumn<PaymentRecord, String> statusColumn;

    private ObservableList<PaymentRecord> paymentList =
            FXCollections.observableArrayList();

    @FXML
    public void initialize() {

        ticketIdColumn.setCellValueFactory(
                new PropertyValueFactory<>("ticketId"));

        amountColumn.setCellValueFactory(
                new PropertyValueFactory<>("amount"));

        paymentMethodColumn.setCellValueFactory(
                new PropertyValueFactory<>("paymentMethod"));

        statusColumn.setCellValueFactory(
                new PropertyValueFactory<>("status"));

        paymentTable.setItems(paymentList);
    }

    @FXML
    private void recordPayment() {

        String ticketId = ticketIdField.getText().trim();
        String amount = amountField.getText().trim();
        String method = paymentMethodField.getText().trim();

        if (ticketId.isEmpty() || amount.isEmpty() || method.isEmpty()) {
            showMessage("Please fill in all fields.");
            return;
        }

        try {
            double paymentAmount = Double.parseDouble(amount);

            if (paymentAmount <= 0) {
                showMessage("Amount must be greater than zero.");
                return;
            }

            PaymentRecord payment = new PaymentRecord(
                    ticketId, amount, method, "Recorded");

            paymentList.add(payment);

            showMessage("Payment recorded successfully!");

            ticketIdField.clear();
            amountField.clear();
            paymentMethodField.clear();

        } catch (NumberFormatException e) {
            showMessage("Please enter a valid amount.");
        }
    }

    @FXML
    private void searchPayment() {

        String ticketId = searchTicketField.getText().trim();

        if (ticketId.isEmpty()) {
            showMessage("Please enter a Ticket ID.");
            return;
        }

        for (PaymentRecord payment : paymentList) {

            if (payment.getTicketId().equalsIgnoreCase(ticketId)) {

                paymentTable.getSelectionModel().select(payment);
                paymentTable.scrollTo(payment);

                showMessage("Payment found!");
                return;
            }
        }

        showMessage("No payment found with this Ticket ID.");
    }

    @FXML
    private void calculateTotalRevenue() {

        double total = 0;

        for (PaymentRecord payment : paymentList) {
            total += Double.parseDouble(payment.getAmount());
        }

        showMessage("Total Revenue: " + total + " BDT");
    }

    private void showMessage(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static class PaymentRecord {

        private String ticketId;
        private String amount;
        private String paymentMethod;
        private String status;

        public PaymentRecord(String ticketId, String amount,
                             String paymentMethod, String status) {
            this.ticketId = ticketId;
            this.amount = amount;
            this.paymentMethod = paymentMethod;
            this.status = status;
        }

        public String getTicketId() {
            return ticketId;
        }

        public String getAmount() {
            return amount;
        }

        public String getPaymentMethod() {
            return paymentMethod;
        }

        public String getStatus() {
            return status;
        }

    }

    @FXML
    private void goToPassenger() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("passengerdashboard.fxml"));

            Parent root = loader.load();

            Stage stage = (Stage) paymentTable.getScene().getWindow();

            stage.setScene(new Scene(root));
            stage.setTitle("Passenger Management");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}