package com.bancaffee.model;

import jakarta.persistence.*;

@Entity
@IdClass(OrderDetailId.class)
@Table(name = "order_detail")
public class OrderDetail {
    @Id
    @Column(name = "OrderId", length = 10, nullable = false)
    private String orderId;

    @Id
    @Column(name = "ProductId", length = 10, nullable = false)
    private String productId;

    @Column(name = "Quantity", nullable = false)
    private int quantity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "OrderId", nullable = false, insertable = false, updatable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ProductId", nullable = false, insertable = false, updatable = false)
    private Product product;

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }
    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
}
