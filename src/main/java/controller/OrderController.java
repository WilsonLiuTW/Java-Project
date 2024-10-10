package controller;

import dao.OrderDao;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.collections.FXCollections;
import javafx.stage.FileChooser;
import model.Order;
import model.OrderItem;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class OrderController {
    @FXML private Accordion orderAccordion;
    @FXML private Label statusLabel;
    @FXML private Button exportAllButton;

    private OrderDao orderDao;
    private String username;
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public OrderController(OrderDao orderDao, String username) {
        this.orderDao = orderDao;
        this.username = username;
    }

    @FXML
    public void initialize() {
        loadOrders();
        exportAllButton.setOnAction(event -> handleExportAll());

    }

    private void loadOrders() {
        try {
            List<Order> orders = orderDao.getAllOrders(username);
            for (Order order : orders) {
                TitledPane orderPane = createOrderPane(order);
                orderAccordion.getPanes().add(orderPane);
            }
        } catch (Exception e) {
            statusLabel.setText("Error loading orders: " + e.getMessage());
        }
    }

    private TitledPane createOrderPane(Order order) {
        String title = String.format("%s             %s         Total: $%.2f",
                order.getOrderId(),
                order.getOrderDate().format(dateFormatter),
                order.getTotalAmount());

        VBox content = new VBox(10);

        TableView<OrderItem> detailsTable = new TableView<>();
        setupOrderDetailsTable(detailsTable);

        // Only set the items that belong to this order
        detailsTable.setItems(FXCollections.observableArrayList(order.getItems()));

        // Adjust the table height to fit its content
        detailsTable.setFixedCellSize(25);
        detailsTable.prefHeightProperty().bind(Bindings.size(detailsTable.getItems())
                .multiply(detailsTable.getFixedCellSize()).add(30));

        Button exportButton = new Button("Export");
        exportButton.setOnAction(e -> exportOrder(order));

        content.getChildren().addAll(detailsTable, exportButton);

        return new TitledPane(title, content);
    }

    private void setupOrderDetailsTable(TableView<OrderItem> table) {
        TableColumn<OrderItem, String> bookNameCol = new TableColumn<>("Book Name");
        bookNameCol.setCellValueFactory(cellData -> cellData.getValue().bookNameProperty());

        TableColumn<OrderItem, Integer> quantityCol = new TableColumn<>("Quantity");
        quantityCol.setCellValueFactory(cellData -> cellData.getValue().quantityProperty().asObject());

        TableColumn<OrderItem, Double> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(cellData -> cellData.getValue().priceProperty().asObject());

        table.getColumns().addAll(bookNameCol, quantityCol, priceCol);
    }

    private void exportOrder(Order order) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Order Details");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        File file = fileChooser.showSaveDialog(orderAccordion.getScene().getWindow());

        if (file != null) {
            exportOrderToCSV(order, file);
            statusLabel.setText("Order exported successfully");
        }
    }

    private void exportOrderToCSV(Order order, File file) {
        try (PrintWriter writer = new PrintWriter(file)) {
            writer.println("Order Number," + order.getOrderId());
            writer.println("Order Date," + order.getOrderDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
            writer.println("Total Amount,$" + String.format("%.2f", order.getTotalAmount()));
            writer.println();
            writer.println("Book Name,Quantity,Price");
            for (OrderItem item : order.getItems()) {
                writer.printf("%s,%d,%.2f%n", item.getBookName(), item.getQuantity(), item.getPrice());
            }
            writer.flush();
        } catch (IOException e) {
            statusLabel.setText("Error exporting order: " + e.getMessage());
        }
    }

    private void handleExportAll() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save All Orders");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        File file = fileChooser.showSaveDialog(exportAllButton.getScene().getWindow());

        if (file != null) {
            try {
                List<Order> allOrders = orderDao.getAllOrders(username);
                exportAllOrdersToCSV(allOrders, file);
                statusLabel.setText("All orders exported successfully");
            } catch (Exception e) {
                statusLabel.setText("Error exporting orders: " + e.getMessage());
            }
        }
    }

    private void exportAllOrdersToCSV(List<Order> orders, File file) throws IOException {
        try (FileWriter writer = new FileWriter(file)) {
            writer.write("Order Number,Date & Time,Total Price,Book Name,Quantity,Price\n");

            for (Order order : orders) {
                for (OrderItem item : order.getItems()) {
                    writer.write(String.format("%s,%s,$%.2f,%s,%d,%.2f\n",
                            order.getOrderId(),
                            order.getOrderDate().format(dateFormatter),
                            order.getTotalAmount(),
                            item.getBookName(),
                            item.getQuantity(),
                            item.getPrice()));
                }
            }
        }
    }

}