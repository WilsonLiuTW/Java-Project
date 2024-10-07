package dao;

import model.Book;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class BookDaoImpl implements BookDao {
    private final String TABLE_NAME = "books";
    private final String CART_TABLE = "cart";

    public BookDaoImpl() {
    }

    @Override
    public void setup() throws SQLException {
        // SQL query to check if the table already exists in SQLite
        String checkTableSql = "SELECT name FROM sqlite_master WHERE type='table' AND name=?";


        try (Connection connection = Database.getConnection();
             PreparedStatement checkTableStmt = connection.prepareStatement(checkTableSql);
             Statement stmt = connection.createStatement()) {

            // Check if the books table already exists in SQLite
            checkTableStmt.setString(1, TABLE_NAME);
            ResultSet rs = checkTableStmt.executeQuery();

            if (!rs.next()) {
                // If the table does not exist, create it
                String createTableSql = "CREATE TABLE " + TABLE_NAME + " ("
                        + "bookname TEXT NOT NULL,"
                        + "author TEXT NOT NULL,"
                        + "numofcopy INT,"
                        + "price INT,"
                        + "numofsold INT,"
                        + "PRIMARY KEY (bookname))";
                stmt.executeUpdate(createTableSql);
                System.out.println("Table '" + TABLE_NAME + "' created.");

                // After creating the table, insert the initial book inventory
                List<Book> books = new ArrayList<>();
                books.add(new Book("Absolute Java", "Savitch", 10, 50, 142));
                books.add(new Book("JAVA: How to Program", "Deitel and Deitel", 100, 70, 475));
                books.add(new Book("Computing Concepts with JAVA 8 Essentials", "Horstman", 500, 89, 60));
                books.add(new Book("Java Software Solutions", "Lewis and Loftus", 500, 99, 12));
                books.add(new Book("Java Program Design", "Cohoon and Davidson", 2, 29, 86));
                books.add(new Book("Clean Code", "Robert Martin", 100, 45, 300));
                books.add(new Book("Gray Hat C#", "Brandon Perry", 300, 68, 178));
                books.add(new Book("Python Basics", "David Amos", 1000, 49, 79));
                books.add(new Book("Bayesian Statistics The Fun Way", "Will Kurt", 600, 42, 155));

                // Insert the books into the table
                inventory(books);  // Call the inventory method to add these books
            } else {
                // If the table exists, do nothing
                System.out.println("Table '" + TABLE_NAME + "' already exists. Skipping table creation and book insertion.");
            }

            //check cart table exists
            checkTableStmt.setString(1,CART_TABLE);
            rs = checkTableStmt.executeQuery();

            if(!rs.next()){
                // If the cart table does not exist, create it
                String createCartTableSql = "CREATE TABLE " + CART_TABLE + " ("
                        + "user_id INTEGER NOT NULL,"
                        + "book_name TEXT NOT NULL,"
                        + "quantity INT NOT NULL,"
                        + "PRIMARY KEY (user_id, book_name),"
                        + "FOREIGN KEY (book_name) REFERENCES " + TABLE_NAME + "(bookname),"
                        + "FOREIGN KEY (user_id) REFERENCES users(id))";
                stmt.executeUpdate(createCartTableSql);
                System.out.println("Table '" + CART_TABLE + "' created.");
            }
        }
    }

    @Override
    public Book getBook(String bookName) throws SQLException {
        String sql = "SELECT * FROM " + TABLE_NAME + " WHERE bookname = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {

            pstmt.setString(1, bookName);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return new Book(
                        rs.getString("bookname"),
                        rs.getString("author"),
                        rs.getInt("numofcopy"),
                        rs.getInt("price"),
                        rs.getInt("numofsold")
                );
            }
        }
        return null;
    }

    @Override
    public void inventory(List<Book> books) throws SQLException {
        String insertSql = "INSERT INTO " + TABLE_NAME + " (bookname, author, numofcopy, price, numofsold) VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = Database.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(insertSql)) {

            // Loop through each book and add to the batch
            for (Book book : books) {
                pstmt.setString(1, book.getBookName());
                pstmt.setString(2, book.getAuthor());
                pstmt.setInt(3, book.getNumCopies());
                pstmt.setInt(4, book.getPrice());
                pstmt.setInt(5, book.getSoldCopies());
                pstmt.addBatch();  // Add to batch
            }

            // Execute the batch insert
            pstmt.executeBatch();
        }
    }

    @Override
    public List<Book> getTop5PopularBooks() throws SQLException {
        List<Book> books = new ArrayList<>();
        String query = "SELECT * FROM " + TABLE_NAME + " ORDER BY numofsold DESC LIMIT 5";

        try (Connection connection = Database.getConnection();
             PreparedStatement stmt = connection.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Book book = new Book();
                book.setBookName(rs.getString("bookname"));
                book.setAuthor(rs.getString("author"));
                book.setSoldCopies(rs.getInt("numofsold"));
                books.add(book);
            }

        }
        return books;
    }

    @Override
    public List<Book> getAllBooks() throws SQLException {
        List<Book> books = new ArrayList<>();
        String query = "SELECT * FROM " + TABLE_NAME;

        try (Connection connection = Database.getConnection();
             PreparedStatement stmt = connection.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Book book = new Book();
                book.setBookName(rs.getString("bookname"));
                book.setAuthor(rs.getString("author"));
                book.setNumCopies(rs.getInt("numofcopy"));
                book.setPrice(rs.getInt("price"));
                book.setSoldCopies(rs.getInt("numofsold"));

                books.add(book);
            }
        }
        return books;
    }

    @Override
    public void updateBookCopies(String bookName, int numCopies) throws SQLException {
        String updateSql = "UPDATE " + TABLE_NAME + " SET numofcopy = ? WHERE bookname = ?";

        try (Connection connection = Database.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(updateSql)) {
            pstmt.setInt(1, numCopies);
            pstmt.setString(2, bookName);
            pstmt.executeUpdate(); // Execute the update statement
        }
    }




}





