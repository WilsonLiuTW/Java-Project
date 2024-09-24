package dao;

import model.Book;


import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

public class BookDaoImpl implements BookDao {
    private final String TABLE_NAME = "books";

    public BookDaoImpl() {
    }

    @Override
    public void setup() throws SQLException {
        try (Connection connection = Database.getConnection();
             Statement stmt = connection.createStatement();) {
            String sql = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " ("
                    + "bookname VARCHAR(10) NOT NULL,"
                    + "author VARCHAR(8) NOT NULL,"
                    + "numofcopy INT,"
                    + "price INT,"
                    + "numofsold INT,"
                    + "PRIMARY KEY (bookname))";
            stmt.executeUpdate(sql);
        }
    }

    @Override
    public Book getBook(String Bookname) throws SQLException {
        return null;
    }

    @Override
    public void addBooks(List<Book> books) throws SQLException {
        String sql = "INSERT INTO " + TABLE_NAME + " (bookname, author, numofcopy, price, numofsold) VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = Database.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            // Loop through each book and add to the batch
            for (Book book : books) {
                stmt.setString(1, book.getBookName());
                stmt.setString(2, book.getAuthor());
                stmt.setInt(3, book.getNumCopies());  // Use setInt for int fields
                stmt.setInt(4, book.getPrice());
                stmt.setInt(5, book.getSoldCopies());
                stmt.addBatch();  // Add to batch
            }

            // Execute the batch insert
            stmt.executeBatch();
        }

    }
}
