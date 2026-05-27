package com.bancaffee.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "products")
public class Product {
    @Id
    @Column(name = "ProductId", length = 10, nullable = false)
    private String productId;

    @Column(name = "Price", nullable = false, precision = 19, scale = 4)
    private BigDecimal price;

    @Column(name = "ProductName", length = 100, nullable = false)
    private String productName;

    @Column(name = "IMG", length = 500)
    private String img;

    @Column(name = "Status", length = 100)
    private String status;

    @Column(name = "Decription", columnDefinition = "text")
    private String decription;

    @Column(name = "SubcategoryId", length = 10, nullable = false, insertable = false, updatable = false)
    private String subcategoryId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "SubcategoryId", nullable = false)
    private SubCategory subcategory;

    @OneToMany(mappedBy = "product", fetch = FetchType.LAZY)
    private List<OrderDetail> orderDetails = new ArrayList<>();

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getImg() { return img; }
    public void setImg(String img) { this.img = img; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getDecription() { return decription; }
    public void setDecription(String decription) { this.decription = decription; }
    public String getSubcategoryId() { return subcategoryId; }
    public void setSubcategoryId(String subcategoryId) { this.subcategoryId = subcategoryId; }
    public SubCategory getSubcategory() { return subcategory; }
    public void setSubcategory(SubCategory subcategory) { this.subcategory = subcategory; }
    public List<OrderDetail> getOrderDetails() { return orderDetails; }
    public void setOrderDetails(List<OrderDetail> orderDetails) { this.orderDetails = orderDetails; }
}
