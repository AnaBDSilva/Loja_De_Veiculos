package com.ubi.pt.LojaComercial.entities;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @OneToOne
    @JoinColumn(name = "cart_id")
    private ShoppingCart shoppingCart;

    private LocalDateTime timestamp;

    private BigDecimal total;

    private String paymentMethod;

    private String expiryDate;

    // indica que é um fichiero grande
    @Column(name = "receipt_pdf", columnDefinition = "bytea")
    private byte[] receiptPdf;

    public Order() {
    }

    public Order(User user, ShoppingCart shoppingCart, LocalDateTime timestamp, BigDecimal total) {
        this.user = user;
        this.shoppingCart = shoppingCart;
        this.timestamp = timestamp;
        this.total = total;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public ShoppingCart getShoppingCart() {
        return shoppingCart;
    }

    public void setShoppingCart(ShoppingCart shoppingCart) {
        this.shoppingCart = shoppingCart;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public byte[] getReceiptPdf() {
        return receiptPdf;
    }

    public void setReceiptPdf(byte[] receiptPdf) {
        this.receiptPdf = receiptPdf;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(String expiryDate) {
        this.expiryDate = expiryDate;
    }

    @Override
    public String toString() {
        return "Order{" + "id=" + id + ", user=" + (user != null ? user.getUserId() : "null") + ", timestamp="
                + timestamp + ", total=" + total + '}';
    }
}
