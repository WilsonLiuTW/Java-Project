package controller;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import model.Book;
import model.BookModel;



import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class AdminController {

    @FXML
    private TableColumn<Book, String> AuthorColumn;

    @FXML
    private TableColumn<Book, Integer> CopiesColumn;

    @FXML
    private TableColumn<Book, String> bookNameColumn;

    @FXML
    private Button close;

    @FXML
    private TableColumn<Book, Integer> priceColumn;

    @FXML
    private Button save;

    @FXML
    private TableColumn<Book, Integer> soldColumn;

    @FXML
    private TableView<Book> tableView;

    @FXML
    private TextField quantity;

    @FXML
    private Label bookName;

    @FXML
    private Label message;

    private Stage stage;
    private Stage parentStage;
    private BookModel bookModel;

    public AdminController(Stage parentStage, BookModel bookModel) {
        this.stage = new Stage();
        this.parentStage = parentStage;
        this.bookModel = bookModel;
    }

    @FXML
    public void initialize() {
        // Bind each column id to Book properties using setCellValueFactory
        bookNameColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getBookName()));
        AuthorColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getAuthor()));
        CopiesColumn.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getNumCopies()).asObject());
        priceColumn.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getPrice()).asObject());
        soldColumn.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getSoldCopies()).asObject());

        // Call displayTable to load the data into the TableView
        displayTable();

        // Add a listener to tableview to detect when a row is selected
        tableView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                // Update the Label with the selected book's name
                bookName.setText(newValue.getBookName());

                // Update the TextField with the selected book's quantity (number of copies)
                quantity.setText(String.valueOf(newValue.getNumCopies()));
            }
        });

        close.setOnAction(event -> {
            stage.close();
            parentStage.show();
        });

        save.setOnAction(event -> {

            handleSaveAction();
        });
    }

    private void handleSaveAction() {
        // Get the selected book from the TableView
        Book selectedBook = tableView.getSelectionModel().getSelectedItem();

        if (selectedBook != null) {
            // Get the updated number of copies from the TextField
            int updatedCopies;
            try {
                updatedCopies = Integer.parseInt(quantity.getText());
            } catch (NumberFormatException e) {
                message.setText("Invalid number format");
                message.setTextFill(Color.RED);
                return;
            }

            try {
                // Update the number of copies in the database
                bookModel.updateBookCopies(selectedBook.getBookName(), updatedCopies);

                // Update the table view with the new data
                selectedBook.setNumCopies(updatedCopies);
                tableView.refresh();

                // Show success message to the user
                message.setText("Success: The number of copies has been updated.");
                message.setTextFill(Color.GREEN);
            } catch (SQLException e) {
               message.setText("Failed to update the book copies.");
               message.setTextFill(Color.RED);

            }
        } else {
            message.setText("No book selected.");
        }
    }

    public void displayTable() {
        try {
            List<Book> allBooks = bookModel.getAllBooks();
            ObservableList<Book> observableBooks = FXCollections.observableArrayList(allBooks);
            tableView.setItems(observableBooks);  // Set the list of books in the TableView
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void showStage(Pane root) {
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setResizable(false);
        stage.setTitle("Admin Dashboard");
        stage.show();
    }
}
