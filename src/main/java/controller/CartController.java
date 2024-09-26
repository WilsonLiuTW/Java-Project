package controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import model.Book;
import model.BookModel;

import java.sql.SQLException;
import java.util.List;

public class CartController {
    @FXML
    private ListView<String> allItemListView;
    private BookModel bookModel;


    public void setBookModel(BookModel bookModel) {
        this.bookModel =bookModel;
//        displayAllBooks();

    }
//    private void displayAllBooks() {
//        try {
//            List<Book> books = bookModel.getAllBooks(); // Get book names
//            ObservableList<String> observableBookNames = FXCollections.observableArrayList(books); // Convert to ObservableList
//
//            allItemListView.setItems(observableBookNames); // Set items in the ListView
//        } catch (SQLException e) {
//            e.printStackTrace();
//            // Optionally handle the error in the UI
//        }


}
