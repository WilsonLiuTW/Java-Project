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
    private TableColumn<Book, String> warning;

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
    private CartDao cartDao;
    private String currentUserName;


    public CartController(BookModel bookModel, CartDao cartDao, String currentUserName) {
        this.bookModel = bookModel;
        this.cartDao = cartDao;
        this.currentUserName =currentUserName;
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

    }
}
