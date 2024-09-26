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
import javafx.scene.text.Text;
import javafx.stage.Stage;
import model.Book;
import model.BookModel;

import java.awt.event.ActionEvent;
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
        // Todo: Bind each column id to Book properties using setCellValueFactory
        bookNameColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getBookName()));
        AuthorColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getAuthor()));
        CopiesColumn.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getNumCopies()).asObject());
        priceColumn.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getPrice()).asObject());
        soldColumn.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getSoldCopies()).asObject());

        // Todo:Call displayTable to load the data into the TableView
        displayTable();

        //Todo: Add a listener to tableview to detect when a row is selected
        tableView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                // Todo: Update the Label with the selected book's name
                bookName.setText(newValue.getBookName());

                // Todo:Update the TextField with the selected book's quantity (number of copies)
                quantity.setText(String.valueOf(newValue.getNumCopies()));
            }
        });


        close.setOnAction(event -> {
            stage.close();
            parentStage.show();

        });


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

    @FXML
    public void handleSaveAction(ActionEvent event) {
    }

    public void showStage(Pane root) {
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setResizable(false);
        stage.setTitle("Admin DashBoard");
        stage.show();
    }
}
