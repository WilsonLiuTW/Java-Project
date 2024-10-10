package controller;

import dao.CartDao;
import dao.OrderDao;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import model.Book;
import model.BookModel;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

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
    private OrderDao orderDao;
    private String currentUsername;
    private double totalAmount;
    private BookModel bookModel;

    public CreditCardController(CartDao cartDao, OrderDao orderDao, String currentUsername, double totalAmount,BookModel bookModel) {
        this.cartDao = cartDao;
        this.orderDao = orderDao;
        this.currentUsername = currentUsername;
        this.totalAmount = totalAmount;
        this.bookModel =bookModel;
    }

    @FXML
    public void initialize() {
        confirm.setOnAction(event -> processPayment());
    }

    private void processPayment() {
        if (validatePaymentInfo()) {
            try {
                List<Book> cartItems = cartDao.getCartItems(currentUsername);
                String orderId = orderDao.createOrder(currentUsername, totalAmount, cartItems);

                // Update stock and clear cart
                updateStockAndClearCart(cartItems);

                paymentSuccessful = true;

                ((Stage) confirm.getScene().getWindow()).close();
            } catch (SQLException e) {
                System.out.println("Error processing order: " + e.getMessage());
            }
        }
    }

    private void updateStockAndClearCart(List<Book> cartItems) throws SQLException {
        for (Book cartItem : cartItems) {
            Book stockBook = bookModel.getBookDao().getBook(cartItem.getBookName());
            int newCopies = stockBook.getNumCopies() - cartItem.getNumCopies();
            int newSold = stockBook.getSoldCopies() + cartItem.getNumCopies();
            bookModel.updateBookCopies(cartItem.getBookName(), newCopies);
            bookModel.updateSoldCopies(cartItem.getBookName(), newSold);
        }
        cartDao.clearCart(currentUsername);
    }
    private boolean validatePaymentInfo() {
        boolean isValid = true;
        clearMessages();

        if (!creditcard.getText().matches("\\d{16}")) {
            card_message.setText("Invalid card number! Must be 16 digits.");
            card_message.setTextFill(Color.RED);
            isValid = false;
        }

        if (date.getValue() == null || !date.getValue().isAfter(LocalDate.now())) {
            date_message.setText("Invalid expiry date. Must be a future date.");
            date_message.setTextFill(Color.RED);
            isValid = false;
        }

        if (!cvv.getText().matches("\\d{3}")) {
            cvv_message.setText("Invalid CVV. Must be 3 digits.");
            cvv_message.setTextFill(Color.RED);
            isValid = false;
        }

        return isValid;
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