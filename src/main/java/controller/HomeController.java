package controller;

import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import model.Book;
import model.BookModel;

import java.sql.SQLException;
import java.util.List;

public class HomeController {
    private BookModel bookModel;

    @FXML
    private TableColumn<Book, String> bookName;

    @FXML
    private TableColumn<Book, Integer> sold;

    @FXML
    private TableView<Book> top5BookTable;

    public void setBookModel(BookModel bookModel) {
        this.bookModel = bookModel;
        displayTable();

    }
    public void displayTable(){
        try {
            List<Book> top5Books = bookModel.getTop5PopularBooks();
            ObservableList<Book> observableBooks = FXCollections.observableArrayList(top5Books);

            top5BookTable.setFixedCellSize(50);
            // Set the items in the TableView
            top5BookTable.setItems(observableBooks);
            // Set the cell value factory for the book name column
            bookName.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getBookName()));
            sold.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getSoldCopies()).asObject());
            top5BookTable.prefHeightProperty().bind(Bindings.size(top5BookTable.getItems()).multiply(top5BookTable.getFixedCellSize()).add(28));

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}




