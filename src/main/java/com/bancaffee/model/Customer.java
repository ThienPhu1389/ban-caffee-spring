package com.bancaffee.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Customer", schema = "customers", uniqueConstraints = @UniqueConstraint(name = "Unique_UserName", columnNames = "UserName"))
public class Customer {
    @Id
    @Column(name = "CustomerId", length = 10, nullable = false)
    private String customerId;

    @Column(name = "UserName", length = 50, nullable = false)
    private String userName;

    @Column(name = "Password", length = 100, nullable = false)
    private String password;

    @Column(name = "Status", length = 50, nullable = false)
    private String status = "Hoạt động";

    @OneToOne(mappedBy = "customer", fetch = FetchType.LAZY)
    private CustomerDetail customerDetail;

    @OneToMany(mappedBy = "customer", fetch = FetchType.LAZY)
    private List<Order> orders = new ArrayList<>();

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public CustomerDetail getCustomerDetail() { return customerDetail; }
    public void setCustomerDetail(CustomerDetail customerDetail) { this.customerDetail = customerDetail; }
    public List<Order> getOrders() { return orders; }
    public void setOrders(List<Order> orders) { this.orders = orders; }
}
