package com.bancaffee.model;

import jakarta.persistence.*;

@Entity
@Table(name = "store")
public class Store {
    @Id
    @Column(name = "StoreID", length = 10, nullable = false)
    private String storeId;
    @Column(name = "StoreName", length = 100)
    private String storeName;
    @Column(name = "StoreAddr", length = 100)
    private String storeAddr;
    @Column(name = "PhoneNum", length = 11)
    private String phoneNum;
    @Column(name = "Store_Status", length = 100)
    private String storeStatus;
    @Column(name = "Email", length = 100)
    private String email;
    public String getStoreId() { return storeId; }
    public void setStoreId(String storeId) { this.storeId = storeId; }
    public String getStoreName() { return storeName; }
    public void setStoreName(String storeName) { this.storeName = storeName; }
    public String getStoreAddr() { return storeAddr; }
    public void setStoreAddr(String storeAddr) { this.storeAddr = storeAddr; }
    public String getPhoneNum() { return phoneNum; }
    public void setPhoneNum(String phoneNum) { this.phoneNum = phoneNum; }
    public String getStoreStatus() { return storeStatus; }
    public void setStoreStatus(String storeStatus) { this.storeStatus = storeStatus; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
