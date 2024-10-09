package model;

import javafx.beans.property.*;

public class OrderItem {
    private final StringProperty bookName;
    private final IntegerProperty quantity;
    private final DoubleProperty price;

    public OrderItem(String bookName, int quantity, double price) {
        this.bookName = new SimpleStringProperty(bookName);
        this.quantity = new SimpleIntegerProperty(quantity);
        this.price = new SimpleDoubleProperty(price);
    }

    public String getBookName() {
        return bookName.get();
    }

    public StringProperty bookNameProperty() {
        return bookName;
    }

    public int getQuantity() {
        return quantity.get();
    }

    public IntegerProperty quantityProperty() {
        return quantity;
    }

    public double getPrice() {
        return price.get();
    }

    public DoubleProperty priceProperty() {
        return price;
    }
}
