package dao;

import model.Book;

import java.sql.SQLException;
import java.util.List;

public interface CartDao {
    void setup() throws SQLException;
    void addToCart(int userId, String bookName, int quantity) throws SQLException;
    void removeFromCart(int userId, String bookName) throws SQLException;
    void updateCartItemQuantity(int userId, String bookName, int newQuantity) throws SQLException;
    List<Book> getCartItems(int userId) throws SQLException;
    void clearCart(int userId) throws SQLException;
    void checkout(int userId) throws SQLException;
}