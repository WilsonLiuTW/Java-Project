package dao;

import model.Order;
import model.Book;

import java.sql.SQLException;
import java.util.List;

public interface OrderDao {
    // Setup method to initialize the database tables
    void setup() throws SQLException;

    // Create a new order
    String createOrder(String username, double totalAmount, List<Book> cartItems) throws SQLException;

    // Get all orders for a specific user
    List<Order> getAllOrders(String username) throws SQLException;

    // Get a specific order by its ID
    Order getOrderById(String orderId) throws SQLException;

    // Get the latest order for a user
    Order getLatestOrder(String username) throws SQLException;

    // Update an existing order (e.g., update status)
    void updateOrder(Order order) throws SQLException;




}