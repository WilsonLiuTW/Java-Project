package model;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import dao.BookDao;
import dao.BookDaoImpl;
public class BookModel {
    private BookDao bookDao;

    public BookModel(){
        bookDao = new BookDaoImpl();

    }

    public void setup() throws SQLException {
        bookDao.setup();

    }
    public List<Book> getTop5PopularBooks() throws SQLException {
        return bookDao.getTop5PopularBooks();
    }


    public List<Book> getAllBooks() throws SQLException {
        return bookDao.getAllBooks();
    }

    public void updateBookCopies(String bookName, int numOfCopies)throws SQLException {
        bookDao.updateBookCopies(bookName, numOfCopies);

    }

    public BookDao getBookDao() {
        return this.bookDao;
    }

    public void updateSoldCopies(String bookName, int newSoldCopies) throws SQLException {
        bookDao.updateSoldCopies(bookName, newSoldCopies);
    }
}

