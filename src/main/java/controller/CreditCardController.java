package controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import java.time.LocalDate;

public class CreditCardController {
    @FXML
    private Label card_message;
    @FXML
    private Label date_message;
    @FXML
    private Label cvv_message;

    @FXML
    private Button confirm;

    @FXML
    private TextField creditcard;

    @FXML
    private TextField cvv;

    @FXML
    private DatePicker date;

    @FXML
    public void initialize() {
        System.out.println("initialize credit card");
        confirm.setOnAction(event -> processPayment());



    }

    private void processPayment() {
        if (!creditcard.getText().matches("\\d{16}")) {
            card_message.setText("invalid card number!");
            card_message.setTextFill(Color.RED);
        }
        if (date.getValue() == null || date.getValue().isBefore(LocalDate.now())) {
            date_message.setText("Invalid expiry date. Must be a future date.");
            date_message.setTextFill(Color.RED);
        }
        if (!cvv.getText().matches("\\d{3}")) {
            cvv_message.setText("Invalid CVV. Must be 3 digits.");
            cvv_message.setTextFill(Color.RED);
            
        }
    }



}