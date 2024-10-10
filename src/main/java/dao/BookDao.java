package dao;

import java.sql.SQLException;
import java.util.List;

import model.Book;

/**
 * A data access object (DAO) is a pattern that provides an abstract interface
 * to a database or other persistence mechanism.
 * the DAO maps application calls to the persistence layer and provides some specific data operations
 * without exposing details of the database.
 */
public interface BookDao {
    void setup() throws SQLException;
    Book getBook(String Bookname) throws SQLException;

    void inventory(List<Book> book) throws SQLException;

    List<Book> getTop5PopularBooks()throws SQLException;

    List<Book> getAllBooks() throws SQLException;

    void updateSoldCopies(String bookName, int newSoldCopies) throws SQLException;

    void updateBookCopies(String bookName, int numOfCopies) throws SQLException;
}
