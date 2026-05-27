package com.bancaffee.model;
import jakarta.persistence.*;
@Entity @Table(name="inventory", schema="management")
public class Inventory { @Id @Column(name="InventoryId") private Integer inventoryId; @Column(name="Status", length=100) private String status; @Column(name="Addr", length=100) private String addr; @Column(name="StoreID", length=10) private String storeId; public Integer getInventoryId(){return inventoryId;} public void setInventoryId(Integer inventoryId){this.inventoryId=inventoryId;} public String getStatus(){return status;} public void setStatus(String status){this.status=status;} public String getAddr(){return addr;} public void setAddr(String addr){this.addr=addr;} public String getStoreId(){return storeId;} public void setStoreId(String storeId){this.storeId=storeId;} }
