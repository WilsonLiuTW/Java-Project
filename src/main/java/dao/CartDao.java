package dao;

import model.Book;
import java.sql.SQLException;
import java.util.List;

public interface CartDao {
    void setup() throws SQLException;
    void addToCart(String userName, String bookName, int quantity) throws SQLException;
    void removeFromCart(String userName, String bookName) throws SQLException;
    void updateCartItemQuantity(String userName, String bookName, int newQuantity) throws SQLException;
    List<Book> getCartItems(String userName) throws SQLException;
    void clearCart(String userName) throws SQLException;
    void checkout(String userName) throws SQLException;
    String createOrder(String username, double totalAmount, List<Book> cartItems) throws SQLException;


}