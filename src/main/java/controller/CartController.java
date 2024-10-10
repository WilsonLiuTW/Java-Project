package controller;

import dao.CartDao;
import dao.OrderDao;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;
import model.Book;
import model.BookModel;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class CartController {
    @FXML
    private TableColumn<Book, String> authorColumn;

    @FXML
    private TableColumn<Book, String> bookNameColumn;

    @FXML
    private TableView<Book> bookTable;

    @FXML
    private TableColumn<Book, Integer> coipesColumn;

    @FXML
    private TableColumn<Book, Integer> priceColumn;

    @FXML
    private TableColumn<Book, Integer> soldColumn;

    @FXML
    private TableView<Book> cartTable;

    @FXML
    private TableColumn<Book, String> cart_bookName;

    @FXML
    private TableColumn<Book, Integer> cart_quantity;
    @FXML
    private TableColumn<Book, String> warning;

    @FXML
    private TextField quantity;
    @FXML
    private TextField adjust_quantity;

    @FXML
    private Label bookName;
    @FXML
    private Button addToCart;
    @FXML
    private Button save;
    @FXML
    private Button checkout;

    @FXML
    private Label message;
    @FXML
    private Label cart_message;
    @FXML
    private Label total;
    @FXML
    private Button remove;

    private BookModel bookModel;
    private String currentUserName;
    private CartDao cartDao;
    private OrderDao orderDao;


    public CartController(BookModel bookModel, String currentUserName, CartDao cartDao,OrderDao orderDao) {
        this.bookModel = bookModel;
        this.currentUserName = currentUserName;
        this.cartDao =cartDao;
        this.orderDao =orderDao;
    }


    public void initialize() {
        setupBookTable();
        setupCartTable();
        loadBooks();
        loadCartItems();
        calculateAndDisplayTotalPrice();

        bookTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                // Update the Label with the selected book's name
                bookName.setText(newValue.getBookName());
                bookName.setWrapText(true);

            }
        });
        addToCart.setOnAction(event -> addToCart());
        save.setOnAction(event -> adjustCartItemQuantity());
        remove.setOnAction(event -> removeItem());
        checkout.setOnAction(event -> handleCheckout());


    }


    private void setupBookTable() {
        bookNameColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getBookName()));
        authorColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getAuthor()));
        coipesColumn.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getNumCopies()).asObject());
        priceColumn.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getPrice()).asObject());
        soldColumn.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getSoldCopies()).asObject());
    }

    private void setupCartTable() {
        if (cart_bookName != null) {
            cart_bookName.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getBookName()));
        }

        if (cart_quantity != null) {
            cart_quantity.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getNumCopies()).asObject());
        }

        if (warning != null) {
            warning.setCellValueFactory(cellData -> {
                Book cartItem = cellData.getValue();
                try {
                    Book actualBook = bookModel.getBookDao().getBook(cartItem.getBookName());
                    if (cartItem.getNumCopies() > actualBook.getNumCopies()) {
                        return new SimpleStringProperty("Out of Stock");
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                }
                return new SimpleStringProperty("");
            });
        } else {
            System.out.println("Warning column is null. Check FXML file and field injection.");
        }
    }

    private void loadBooks() {
        try {
            List<Book> allBooks = bookModel.getAllBooks();
            bookTable.setItems(FXCollections.observableArrayList(allBooks));

        } catch (SQLException e) {
            System.out.println("Error loading books: " + e.getMessage());
        }
    }

    private void loadCartItems() {
        try {
            List<Book> cartItems = cartDao.getCartItems(currentUserName);
            cartTable.setItems(FXCollections.observableArrayList(cartItems));
            cartTable.prefHeightProperty().bind(Bindings.size(cartTable.getItems()).multiply(cartTable.getFixedCellSize()).add(28));

            calculateAndDisplayTotalPrice();
            updateCheckoutButtonState();
        } catch (SQLException e) {
            System.out.println("Error loading cart items: " + e.getMessage());
        }
    }

    private void addToCart() {
        Book selectedBook = bookTable.getSelectionModel().getSelectedItem();
        try {
            int quantityToAdd = Integer.parseInt(quantity.getText());
            if (quantityToAdd <= 0) {
                message.setText("Please enter a valid quantity");
                message.setTextFill(Color.RED);
                return;
            }

            // Check if the book is already in the cart
            List<Book> cartItems = cartDao.getCartItems(currentUserName);
            Book existingCartItem = cartItems.stream()
                    .filter(item -> item.getBookName().equals(selectedBook.getBookName()))
                    .findFirst()
                    .orElse(null);

            int totalQuantity = quantityToAdd;
            if (existingCartItem != null) {
                totalQuantity += existingCartItem.getNumCopies();
            }

            if (totalQuantity > selectedBook.getNumCopies()) {
                showTemporaryMessage(message, "Unable to add. Requested quantity exceeds available stock.", Color.RED, 1.5);
                message.setTextFill(Color.RED);
                return;
            }

            if (existingCartItem != null) {
                // Update existing cart item
                cartDao.updateCartItemQuantity(currentUserName, selectedBook.getBookName(), totalQuantity);
                showTemporaryMessage(message, "Updated existing item in cart successfully", Color.GREEN, 1.5);
                message.setTextFill(Color.GREEN);
            } else {
                // Add new cart item
                cartDao.addToCart(currentUserName, selectedBook.getBookName(), quantityToAdd);
                showTemporaryMessage(message, "Added to cart successfully", Color.GREEN, 1.5);


            }

            loadCartItems();
            quantity.clear();
            calculateAndDisplayTotalPrice();
            updateCheckoutButtonState();
        } catch (NumberFormatException e) {
            message.setText("Please enter a valid number for quantity");
        } catch (SQLException e) {
            message.setText("Error updating cart: " + e.getMessage());
        }
    }
    private void removeItem() {
        Book selectedBook = cartTable.getSelectionModel().getSelectedItem();
        if (selectedBook == null) {
            System.out.println("Please select an item to remove from cart");
            return;
        }

        try {
            cartDao.removeFromCart(currentUserName, selectedBook.getBookName());
            loadCartItems();
            calculateAndDisplayTotalPrice();
            updateCheckoutButtonState();
            showTemporaryMessage(cart_message,"Item removed from cart",Color.GREEN,1.5);
            message.setTextFill(Color.GREEN);
            System.out.println("Removed " + selectedBook.getBookName() + " from cart");
        } catch (SQLException e) {
            System.out.println("Error removing item from cart: " + e.getMessage());
        }
    }
    private void adjustCartItemQuantity(){
        Book selectedBook = cartTable.getSelectionModel().getSelectedItem();
        if (selectedBook == null) {
            cart_message.setText("Please select an item from the cart to adjust");
            cart_message.setTextFill(Color.RED);

            return;
        }

        try {
            int newQuantity = Integer.parseInt(adjust_quantity.getText());
            if (newQuantity <= 0) {
                cart_message.setText("Please enter a valid quantity");
                cart_message.setTextFill(Color.RED);
                return;
            }

            // Check if new quantity exceeds available stock
            Book actualBook = bookModel.getBookDao().getBook(selectedBook.getBookName());
            if (newQuantity > actualBook.getNumCopies()) {
                showTemporaryMessage(cart_message, "Unable to adjust. Requested quantity exceeds available stock.", Color.RED, 1.5);
                cart_message.setTextFill(Color.RED);
                return;
            }

            // Update the cart
            cartDao.updateCartItemQuantity(currentUserName, selectedBook.getBookName(), newQuantity);

            // Refresh the cart view
            loadCartItems();
            calculateAndDisplayTotalPrice();
            updateCheckoutButtonState();
            showTemporaryMessage(cart_message, "Cart updated successfully", Color.GREEN, 1.5);
            adjust_quantity.clear();
        } catch (NumberFormatException e) {
            cart_message.setText("Please enter a valid number for quantity");
            cart_message.setTextFill(Color.RED);
        } catch (SQLException e) {
            cart_message.setText("Error updating cart: " + e.getMessage());
            cart_message.setTextFill(Color.RED);
        }

    }
    private void calculateAndDisplayTotalPrice() {
        double totalPrice = 0.0;
        for (Book book : cartTable.getItems()) {
            totalPrice += book.getPrice() * book.getNumCopies();
        }
        total.setText(String.format("Total: $%.2f", totalPrice));
    }

    private void handleCheckout() {
        // Get the total price from the existing label
        String totalText = total.getText().replace("Total: $", "");
        double totalPrice = Double.parseDouble(totalText);

        // Create confirmation alert
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Checkout");
        confirmAlert.setHeaderText(String.format("Total price is $%.2f. Are you sure you want to checkout?", totalPrice));

        // Show the alert and wait for response
        Optional<ButtonType> result = confirmAlert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            // User clicked OK, proceed to credit card view
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/CreditCardView.fxml"));
                CreditCardController creditCardController = new CreditCardController(cartDao,orderDao,currentUserName,totalPrice,bookModel);
                loader.setController(creditCardController);
                Parent root =loader.load();
                Stage stage = new Stage();

                // Set up the stage listener
                stage.setOnHidden(event -> {
                    if (creditCardController.isPaymentSuccessful()) {
                        refreshTables();
                    }
                });
                stage.setScene(new Scene(root));
                stage.setTitle("Enter Credit Card Information");
                stage.showAndWait();
            } catch (IOException e) {
                cart_message.setText("Error processing checkout: " + e.getMessage());
                cart_message.setTextFill(Color.RED);
                e.printStackTrace();
            }
        } else {
            // User clicked Cancel or closed the dialog
            cart_message.setText("Checkout cancelled.");
            cart_message.setTextFill(Color.BLUE);
        }
    }
    public void refreshTables() {
        try {
            // Refresh cart items
            List<Book> updatedCartItems = cartDao.getCartItems(currentUserName);
            cartTable.setItems(FXCollections.observableArrayList(updatedCartItems));

            // Refresh book table
            List<Book> allBooks = bookModel.getAllBooks();
            bookTable.setItems(FXCollections.observableArrayList(allBooks));

            calculateAndDisplayTotalPrice();
            updateCheckoutButtonState();
            cart_message.setText("Order Placed Successfully");
            cart_message.setTextFill(Color.GREEN);


        } catch (SQLException e) {
            e.printStackTrace();
            cart_message.setText("Error refreshing tables: " + e.getMessage());
            cart_message.setTextFill(Color.RED);
        }
    }
    private void showTemporaryMessage(Label messageLabel, String messageText, Color color, double durationInSeconds) {
        messageLabel.setText(messageText);
        messageLabel.setTextFill(color);

        Timeline timeline = new Timeline(new KeyFrame(
                Duration.seconds(durationInSeconds),
                evt -> messageLabel.setText("")
        ));
        timeline.play();
    }

    private boolean isAnyItemOutOfStock() {
        for (Book cartItem : cartTable.getItems()) {
            try {
                Book actualBook = bookModel.getBookDao().getBook(cartItem.getBookName());
                if (cartItem.getNumCopies() > actualBook.getNumCopies()) {
                    return true;
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return false;
    }
    private void updateCheckoutButtonState() {
        checkout.setDisable(isAnyItemOutOfStock() || cartTable.getItems().isEmpty());
    }
}