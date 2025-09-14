package org.example;

import java.time.LocalDate;

public class Sale {
    private int id;
    private int storeId;
    private int productId;
    private int quantity;
    private LocalDate date;

    public Sale(int id, int storeId, int productId, int quantity, String dateString) {
        this.id = id;
        this.storeId = storeId;
        this.productId = productId;
        this.quantity = quantity;
        this.date = LocalDate.parse(dateString); // Ожидается формат "YYYY-MM-DD"
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getStoreId() {
        return storeId;
    }

    public void setStoreId(int storeId) {
        this.storeId = storeId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    @Override
    public String toString() {
        return "Sale{" + "id=" + id + ", storeId=" + storeId + ", productId=" + productId + ", quantity=" + quantity + ", date=" + date + '}';
    }

}