package dao;

import model.Book;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CartDaoImpl implements CartDao {
    private static final String CART_TABLE = "cart";
    private static final String BOOKS_TABLE = "books";
    private static final String USERS_TABLE = "users";
    private BookDao bookDao;

    public CartDaoImpl(BookDao bookDao) {
        this.bookDao = bookDao;
    }

    @Override
    public void setup() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS " + CART_TABLE + " ("
                + "username VARCHAR(10) NOT NULL,"
                + "bookname TEXT NOT NULL,"
                + "quantity INTEGER NOT NULL,"
                + "PRIMARY KEY (username, bookname),"
                + "FOREIGN KEY (bookname) REFERENCES " + BOOKS_TABLE + "(bookname),"
                + "FOREIGN KEY (username) REFERENCES " + USERS_TABLE + "(username))";

        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        }
    }

    @Override
    public void addToCart(String userName, String bookName, int quantity) throws SQLException {
        String sql = "INSERT OR REPLACE INTO " + CART_TABLE + " (username, bookname, quantity) VALUES (?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, userName);
            pstmt.setString(2, bookName);
            pstmt.setInt(3, quantity);
            pstmt.executeUpdate();
        }
    }

    @Override
    public void removeFromCart(String userName, String bookName) throws SQLException {
        String sql = "DELETE FROM " + CART_TABLE + " WHERE username = ? AND bookname = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, userName);
            pstmt.setString(2, bookName);
            pstmt.executeUpdate();
        }
    }

    @Override
    public void updateCartItemQuantity(String userName, String bookName, int newQuantity) throws SQLException {
        String sql = "UPDATE " + CART_TABLE + " SET quantity = ? WHERE username = ? AND bookname = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, newQuantity);
            pstmt.setString(2, userName);
            pstmt.setString(3, bookName);
            pstmt.executeUpdate();
        }
    }

    @Override
    public List<Book> getCartItems(String userName) throws SQLException {
        List<Book> cartItems = new ArrayList<>();
        String sql = "SELECT c.bookname, c.quantity, b.* FROM " + CART_TABLE + " c "
                + "JOIN " + BOOKS_TABLE + " b ON c.bookname = b.bookname "
                + "WHERE c.username = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, userName);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Book book = new Book(
                            rs.getString("bookname"),
                            rs.getString("author"),
                            rs.getInt("quantity"), // This is the cart quantity
                            rs.getInt("price"),
                            rs.getInt("numofsold")
                    );
                    cartItems.add(book);
                }
            }
        }
        return cartItems;
    }


    @Override
    public void checkout(String userName) throws SQLException {
        Connection conn = Database.getConnection();
        conn.setAutoCommit(false);
        try {
            List<Book> cartItems = getCartItems(userName);
            for (Book cartItem : cartItems) {
                Book actualBook = bookDao.getBook(cartItem.getBookName());
                int newStock = actualBook.getNumCopies() - cartItem.getNumCopies();
                int newSoldCopies = actualBook.getSoldCopies() + cartItem.getNumCopies();

                // Update book stock and sold copies
                String updateBookSql = "UPDATE " + BOOKS_TABLE + " SET numofcopy = ?, numofsold = ? WHERE bookname = ?";
                try (PreparedStatement pstmt = conn.prepareStatement(updateBookSql)) {
                    pstmt.setInt(1, newStock);
                    pstmt.setInt(2, newSoldCopies);
                    pstmt.setString(3, cartItem.getBookName());
                    pstmt.executeUpdate();
                }
            }

            // Clear the user's cart
            clearCart(userName);

            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    @Override
    public void clearCart(String username) throws SQLException {
        String sql = "DELETE FROM cart WHERE username = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.executeUpdate();
        }


    }


}