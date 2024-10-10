package dao;

import model.Order;
import model.OrderItem;
import model.Book;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OrderDaoImpl implements OrderDao {
    private static final String ORDERS_TABLE = "orders";
    private static final String ORDER_ITEMS_TABLE = "order_items";

    @Override
    public void setup() throws SQLException {
        try (Connection connection = Database.getConnection();
             Statement stmt = connection.createStatement()) {

            // Create orders table
            String createOrdersTable = "CREATE TABLE IF NOT EXISTS " + ORDERS_TABLE + " ("
                    + "order_id VARCHAR(20) PRIMARY KEY,"
                    + "username VARCHAR(10) NOT NULL,"
                    + "total_amount REAL NOT NULL,"
                    + "order_date TIMESTAMP NOT NULL,"
                    + "FOREIGN KEY (username) REFERENCES users(username))";
            stmt.execute(createOrdersTable);

            // Create order_items table
            String createOrderItemsTable = "CREATE TABLE IF NOT EXISTS " + ORDER_ITEMS_TABLE + " ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "order_id TEXT NOT NULL,"
                    + "book_name TEXT NOT NULL,"
                    + "quantity INTEGER NOT NULL,"
                    + "price REAL NOT NULL,"
                    + "FOREIGN KEY (order_id) REFERENCES orders(order_id),"
                    + "FOREIGN KEY (book_name) REFERENCES books(bookname))";
            stmt.execute(createOrderItemsTable);
        }
    }

    @Override
    public String createOrder(String username, double totalAmount, List<Book> cartItems) throws SQLException {
        String orderId = generateOrderId();
        Connection conn = Database.getConnection();
        conn.setAutoCommit(false);
        try {
            // Insert order details
            String orderSql = "INSERT INTO " + ORDERS_TABLE + " (order_id, username, total_amount, order_date) VALUES (?, ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(orderSql)) {
                pstmt.setString(1, orderId);
                pstmt.setString(2, username);
                pstmt.setDouble(3, totalAmount);
                pstmt.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
                pstmt.executeUpdate();
            }

            // Insert order items
            String itemSql = "INSERT INTO " + ORDER_ITEMS_TABLE + " (order_id, book_name, quantity, price) VALUES (?, ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(itemSql)) {
                for (Book book : cartItems) {
                    pstmt.setString(1, orderId);
                    pstmt.setString(2, book.getBookName());
                    pstmt.setInt(3, book.getNumCopies());
                    pstmt.setDouble(4, book.getPrice());
                    pstmt.addBatch();
                }
                pstmt.executeBatch();
            }

            conn.commit();
            return orderId;
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    @Override
    public List<Order> getAllOrders(String username) throws SQLException {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.order_id, o.order_date, o.total_amount, " +
                "oi.book_name, oi.quantity, oi.price " +
                "FROM " + ORDERS_TABLE + " o " +
                "JOIN " + ORDER_ITEMS_TABLE + " oi ON o.order_id = oi.order_id " +
                "WHERE o.username = ? " +
                "ORDER BY o.order_date DESC";

        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                String currentOrderId = null;
                Order currentOrder = null;
                List<OrderItem> currentItems = new ArrayList<>();

                while (rs.next()) {
                    String orderId = rs.getString("order_id");
                    if (!orderId.equals(currentOrderId)) {
                        if (currentOrder != null) {
                            currentOrder.setItems(currentItems);
                            orders.add(currentOrder);
                        }
                        currentOrderId = orderId;
                        currentOrder = new Order(
                                orderId,
                                rs.getTimestamp("order_date").toLocalDateTime(),
                                rs.getDouble("total_amount"),
                                new ArrayList<>()
                        );
                        currentItems = new ArrayList<>();
                    }
                    currentItems.add(new OrderItem(
                            rs.getString("book_name"),
                            rs.getInt("quantity"),
                            rs.getDouble("price")
                    ));
                }

                // Add the last order if it exists
                if (currentOrder != null) {
                    currentOrder.setItems(currentItems);
                    orders.add(currentOrder);
                }
            }
        }
        return orders;
    }


    private String generateOrderId() {
        return "ORDER" + System.currentTimeMillis();
    }
}