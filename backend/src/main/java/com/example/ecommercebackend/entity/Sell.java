package com.example.ecommercebackend.entity;

import com.example.ecommercebackend.exception.BadRequestException;
import com.example.ecommercebackend.exception.ExceptionMessage;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "sells")
public class Sell {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sells_seq")
    @SequenceGenerator(name = "sells_seq", sequenceName = "sells_seq", allocationSize = 1)
    private int id;

    @ManyToOne
    @JoinColumn(name = "product_id", referencedColumnName = "id", nullable = false)
    private Product product;  // Burada Product entity'si ile ilişkilendirdik
    private Integer orderItemId;

    private BigDecimal price;
    private BigDecimal paidPrice;
    private Integer quantity;

    private String paymentTransactionId;
    private String basketId;

    private Instant sellDate = Instant.now();
    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private Boolean isRefund;
    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private Boolean isCancel;

    public Sell(Product product, Integer orderItemId, BigDecimal price, BigDecimal paidPrice, Integer quantity, String paymentTransactionId, String basketId, Boolean isRefund, Boolean isCancel) {
        this.product = product;
        this.orderItemId = orderItemId;
        this.price = price;
        this.paidPrice = paidPrice;
        this.quantity = quantity;
        this.paymentTransactionId = paymentTransactionId;
        this.basketId = basketId;
        this.isRefund = isRefund;
        this.isCancel = isCancel;
    }

    public Sell() {

    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        if (quantity < 0)
            throw new BadRequestException("Quantity "+ ExceptionMessage.NOT_NEGATIVE.getMessage());
        this.quantity = quantity;
    }

    public Instant getSellDate() {
        return sellDate;
    }

    public void setSellDate(Instant sellDate) {
        this.sellDate = sellDate;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getPaymentTransactionId() {
        return paymentTransactionId;
    }

    public void setPaymentTransactionId(String paymentTransactionId) {
        this.paymentTransactionId = paymentTransactionId;
    }

    public BigDecimal getPaidPrice() {
        return paidPrice;
    }

    public void setPaidPrice(BigDecimal paidPrice) {
        this.paidPrice = paidPrice;
    }

    public String getBasketId() {
        return basketId;
    }

    public void setBasketId(String basketId) {
        this.basketId = basketId;
    }

    public Integer getOrderItemId() {
        return orderItemId;
    }

    public void setOrderItemId(Integer orderItemId) {
        this.orderItemId = orderItemId;
    }

    public Boolean getRefund() {
        return isRefund;
    }

    public void setRefund(Boolean refund) {
        isRefund = refund;
    }

    public Boolean getCancel() {
        return isCancel;
    }

    public void setCancel(Boolean cancel) {
        isCancel = cancel;
    }
}
