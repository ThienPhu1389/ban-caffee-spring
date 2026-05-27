package com.bancaffee.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
public class Order {
    @Id
    @Column(name = "OrderId", length = 10, nullable = false)
    private String orderId;

    @Column(name = "Status", length = 50, nullable = false)
    private String status = "Tiếp nhận";

    @Column(name = "RecivingDate", nullable = false)
    private LocalDateTime recivingDate = LocalDateTime.now();

    @Column(name = "UpdateStatusDate", nullable = false)
    private LocalDateTime updateStatusDate = LocalDateTime.now();

    @Column(name = "CompleteDate")
    private LocalDateTime completeDate;

    @Column(name = "CustomerId", length = 10, insertable = false, updatable = false)
    private String customerId;

    @Column(name = "SysUserId")
    private Integer sysUserId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CustomerId")
    private Customer customer;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderDetail> orderDetails = new ArrayList<>();

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    @Transient
    public String getDisplayStatus() {
        if ("Tiếp nhận".equals(status)) return "Chờ xác nhận";
        return status;
    }

    @Transient
    public boolean isCancelable() {
        return "Tiếp nhận".equals(status);
    }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getRecivingDate() { return recivingDate; }
    public void setRecivingDate(LocalDateTime recivingDate) { this.recivingDate = recivingDate; }
    public LocalDateTime getUpdateStatusDate() { return updateStatusDate; }
    public void setUpdateStatusDate(LocalDateTime updateStatusDate) { this.updateStatusDate = updateStatusDate; }
    public LocalDateTime getCompleteDate() { return completeDate; }
    public void setCompleteDate(LocalDateTime completeDate) { this.completeDate = completeDate; }
    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public Integer getSysUserId() { return sysUserId; }
    public void setSysUserId(Integer sysUserId) { this.sysUserId = sysUserId; }
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
    public List<OrderDetail> getOrderDetails() { return orderDetails; }
    public void setOrderDetails(List<OrderDetail> orderDetails) { this.orderDetails = orderDetails; }
}
