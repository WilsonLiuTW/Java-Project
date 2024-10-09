package controller;

import dao.CartDao;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import java.time.LocalDate;

public class CreditCardController {
    @FXML private Label card_message;
    @FXML private Label date_message;
    @FXML private Label cvv_message;
    @FXML private Button confirm;
    @FXML private TextField creditcard;
    @FXML private TextField cvv;
    @FXML private DatePicker date;

    private boolean paymentSuccessful = false;
    private CartDao cartDao;
    private String currentUsername;
    private double totalAmount;

    public CreditCardController(CartDao cartDao, String currentUsername, double totalAmount) {
        this.cartDao = cartDao;
        this.currentUsername = currentUsername;
        this.totalAmount = totalAmount;
    }




    @FXML
    public void initialize() {
        confirm.setOnAction(event -> processPayment());
    }

    private void processPayment() {
        boolean isValid = true;

        // Clear previous messages
        clearMessages();

        // Check credit card number
        if (!creditcard.getText().matches("\\d{16}")) {
            card_message.setText("Invalid card number! Must be 16 digits.");
            card_message.setTextFill(Color.RED);
            isValid = false;
        }

        // Check expiry date
        if (date.getValue() == null || !date.getValue().isAfter(LocalDate.now())) {
            date_message.setText("Invalid expiry date. Must be a future date.");
            date_message.setTextFill(Color.RED);
            isValid = false;
        }

        // Check CVV
        if (!cvv.getText().matches("\\d{3}")) {
            cvv_message.setText("Invalid CVV. Must be 3 digits.");
            cvv_message.setTextFill(Color.RED);
            isValid = false;
        }

        // If all validations pass
        if (isValid) {
            paymentSuccessful = true;
            System.out.println("Payment processed successfully!");
            // Close the window or perform further actions
            ((Stage) confirm.getScene().getWindow()).close();
        }
    }

    private void clearMessages() {
        card_message.setText("");
        date_message.setText("");
        cvv_message.setText("");
    }

    public boolean isPaymentSuccessful() {
        return paymentSuccessful;
    }
}