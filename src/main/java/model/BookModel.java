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
//        List<Book> books = new ArrayList<>();
//        books.add(new Book("Absolute Java", "Savitch", 10, 50, 142));
//        books.add(new Book("JAVA: How to Program", "Deitel and Deitel", 100, 70, 475));
//        books.add(new Book("Computing Concepts with JAVA 8 Essentials", "Horstman", 500, 89, 60));
//        books.add(new Book("Java Software Solutions", "Lewis and Loftus", 500, 99, 12));
//        books.add(new Book("Java Program Design", "Cohoon and Davidson", 2, 29, 86));
//        books.add(new Book("Clean Code", "Robert Martin", 100, 45, 300));
//        books.add(new Book("Gray Hat C#", "Brandon Perry", 300, 68, 178));
//        books.add(new Book("Python Basics", "David Amos", 1000, 49, 79));
//        books.add(new Book("Bayesian Statistics The Fun Way", "Will Kurt", 600, 42, 155));

//        bookDao.addBooks(books);
    }

}

