package controller;

import dao.CartDao;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import model.Book;
import model.BookModel;

import java.sql.SQLException;
import java.util.List;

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
    private Label message;
    @FXML
    private Label cart_message;
    @FXML
    private Label total;
    @FXML
    private Button remove;

    private BookModel bookModel;
    private CartDao cartDao;
    private String currentUserName;


    public CartController(BookModel bookModel, CartDao cartDao, String currentUserName) {
        this.bookModel = bookModel;
        this.cartDao = cartDao;
        this.currentUserName = currentUserName;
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
            calculateAndDisplayTotalPrice();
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
                message.setText("Unable to add. Requested quantity exceeds available stock.");
                message.setTextFill(Color.RED);
                return;
            }

            if (existingCartItem != null) {
                // Update existing cart item
                cartDao.updateCartItemQuantity(currentUserName, selectedBook.getBookName(), totalQuantity);
                message.setText("Updated quantity in cart successfully");
                message.setTextFill(Color.GREEN);
            } else {
                // Add new cart item
                cartDao.addToCart(currentUserName, selectedBook.getBookName(), quantityToAdd);
                message.setText("Added to cart successfully");
                message.setTextFill(Color.GREEN);
            }

            loadCartItems();
            quantity.clear();
            calculateAndDisplayTotalPrice();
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
            cart_message.setText("Item removed from cart");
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
                cart_message.setText("Unable to adjust. Requested quantity exceeds available stock.");
                cart_message.setTextFill(Color.RED);
                return;
            }

            // Update the cart
            cartDao.updateCartItemQuantity(currentUserName, selectedBook.getBookName(), newQuantity);

            // Refresh the cart view
            loadCartItems();
            calculateAndDisplayTotalPrice();

            cart_message.setText("Cart updated successfully");
            cart_message.setTextFill(Color.GREEN);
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

}