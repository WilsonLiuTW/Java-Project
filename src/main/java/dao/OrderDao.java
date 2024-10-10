package dao;

import model.Order;
import model.Book;

import java.sql.SQLException;
import java.util.List;

public interface OrderDao {

    void setup() throws SQLException;

    String createOrder(String username, double totalAmount, List<Book> cartItems) throws SQLException;

    List<Order> getAllOrders(String username) throws SQLException;

}