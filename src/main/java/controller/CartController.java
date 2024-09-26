package controller;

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
    private TableColumn<Book,Integer> coipesColumn;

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
    private TextField quantity;

    @FXML
    private Label bookName;
    @FXML
    private Button addToCart;
    @FXML
    private Label message;
    @FXML
    private Button remove;

    private BookModel bookModel;
    private ObservableList<Book> cartItems;

    public CartController(BookModel bookModel) {
        this.bookModel =bookModel;
        this.cartItems = FXCollections.observableArrayList(); // Initialize the cartItems list

    }




    public void initialize() {
        bookNameColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getBookName()));
        authorColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getAuthor()));
        coipesColumn.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getNumCopies()).asObject());
        priceColumn.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getPrice()).asObject());
        soldColumn.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getSoldCopies()).asObject());

        cart_bookName.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getBookName()));
        cart_quantity.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getNumCopies()).asObject());

        displayTable();

        bookTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                // Update the Label with the selected book's name
                bookName.setText(newValue.getBookName());
                bookName.setWrapText(true);

            }
        });

        addToCart.setOnAction(event -> {
            addToCart();
        });

        remove.setOnAction(event -> {
            removeItem();
        });


        checkInvalid();

    }

    private void checkInvalid() {

    }

    private void addToCart() {
        Book selectedBook = bookTable.getSelectionModel().getSelectedItem();

        if (selectedBook != null) {
            try {
                // Get the quantity entered by the user
                int cartQuantity = Integer.parseInt(quantity.getText());

                if (cartQuantity > 0 && cartQuantity <= selectedBook.getNumCopies()) {
                    // Check if the book is already in the cart
                    boolean bookExistsInCart = false;

                    for (Book bookInCart : cartItems) {
                        if (bookInCart.getBookName().equals(selectedBook.getBookName())) {
                            // If the book exists, update the quantity
                            int newQuantity = bookInCart.getNumCopies() + cartQuantity;

                            if (newQuantity <= selectedBook.getNumCopies()) {
                                bookInCart.setNumCopies(newQuantity);  // Adjust quantity
                                cartTable.refresh(); // Refresh table to reflect updated quantity
                                message.setText("Add to cart successfully");
                                message.setTextFill(Color.GREEN);
                                message.setWrapText(true);
                            } else {
                                // Handle if the total quantity exceeds available stock
                                message.setText("Not enough stock. Please adjust quantity.");
                                message.setTextFill(Color.RED);
                                message.setWrapText(true);
                            }

                            bookExistsInCart = true;
                            break;
                        }
                    }

                    // If the book does not exist in the cart, add it
                    if (!bookExistsInCart) {
                        Book bookForCart = new Book(selectedBook.getBookName(), selectedBook.getAuthor(), cartQuantity, selectedBook.getPrice(), selectedBook.getSoldCopies());
                        cartItems.add(bookForCart);
                        cartTable.setItems(cartItems); // Refresh table to reflect the new entry
                        message.setText("Add to cart successfully");
                        message.setTextFill(Color.GREEN);
                        message.setWrapText(true);
                    }

                    // Optionally, clear the quantity field after adding to the cart
                    quantity.clear();
                } else {
                    // Handle invalid quantity (e.g., quantity is 0 or exceeds available copies)
                    message.setText("Invalid quantity. Please enter a valid quantity.");
                    message.setTextFill(Color.RED);
                    message.setWrapText(true);
                }
            } catch (NumberFormatException e) {
                // Handle non-numeric input in the quantity field
                System.out.println("Please enter a numeric value for quantity.");
            }
        } else {
            // Handle no book selected
            System.out.println("Please select a book from the list.");
        }
    }



    private void displayTable() {
        try {
            List<Book> allBooks = bookModel.getAllBooks();
            ObservableList<Book> observableBooks = FXCollections.observableArrayList(allBooks);
            bookTable.setItems(observableBooks);  // Set the list of books in the TableView
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void removeItem(){
        Book selectedBook = cartTable.getSelectionModel().getSelectedItem();

        if (selectedBook != null) {
            // Remove the selected book from the cartItems list
            cartItems.remove(selectedBook);

            // Refresh the cartTable to update the UI
            cartTable.refresh();
        }
    }
}
