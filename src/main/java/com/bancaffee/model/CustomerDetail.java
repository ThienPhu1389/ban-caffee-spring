package com.bancaffee.model;

import jakarta.persistence.*;

@Entity
@Table(
        name = "CustomerDetail",
        schema = "customers",
        uniqueConstraints = {
                @UniqueConstraint(name = "UQ_CustomerDetail_Email", columnNames = "Email"),
                @UniqueConstraint(name = "UQ_CustomerDetail_PhoneNum", columnNames = "PhoneNum")
        }
)
public class CustomerDetail {
    @Id
    @Column(name = "CustomerId", length = 10, nullable = false)
    private String customerId;

    @Column(name = "FullName", length = 50)
    private String fullName;

    // Theo StoreManageMent.bacpac: customers.CustomerDetail.IdNumber = CHAR(11), nullable.
    @Column(name = "IdNumber", length = 11)
    private String idNumber;

    @Column(name = "Gender", length = 5)
    private String gender;

    @Column(name = "PhoneNum", length = 10)
    private String phoneNum;

    @Column(name = "Email", length = 50)
    private String email;

    @Column(name = "Avatar", length = 500, nullable = false)
    private String avatar = "/img/avatar-fb.jpg";

    @Column(name = "Addr", length = 100)
    private String addr;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "CustomerId", nullable = false)
    private Customer customer;

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getIdNumber() { return idNumber; }
    public void setIdNumber(String idNumber) { this.idNumber = idNumber; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getPhoneNum() { return phoneNum; }
    public void setPhoneNum(String phoneNum) { this.phoneNum = phoneNum; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }
    public String getAddr() { return addr; }
    public void setAddr(String addr) { this.addr = addr; }
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
}
