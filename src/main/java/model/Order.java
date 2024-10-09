package model;

import java.util.Date;
import java.util.List;
import javafx.beans.property.*;
import javafx.collections.FXCollections;

public class Order {
    private final StringProperty orderId;
    private final ObjectProperty<Date> orderDate;
    private final DoubleProperty totalAmount;
    private final ListProperty<OrderItem> items;

    public Order(String orderId, Date orderDate, double totalAmount, List<OrderItem> items) {
        this.orderId = new SimpleStringProperty(orderId);
        this.orderDate = new SimpleObjectProperty<>(orderDate);
        this.totalAmount = new SimpleDoubleProperty(totalAmount);
        this.items = new SimpleListProperty<>(FXCollections.observableArrayList(items));
    }

    public String getOrderId() {
        return orderId.get();
    }

    public StringProperty orderIdProperty() {
        return orderId;
    }

    public Date getOrderDate() {
        return orderDate.get();
    }

    public ObjectProperty<Date> orderDateProperty() {
        return orderDate;
    }

    public double getTotalAmount() {
        return totalAmount.get();
    }

    public DoubleProperty totalAmountProperty() {
        return totalAmount;
    }

    public List<OrderItem> getItems() {
        return items.get();
    }

    public ListProperty<OrderItem> itemsProperty() {
        return items;
    }

    public void setItems(List<OrderItem> currentItems) {
    }
}