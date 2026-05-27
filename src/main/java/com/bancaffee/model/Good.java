package com.bancaffee.model;
import jakarta.persistence.*;
@Entity @Table(name="goods", schema="management")
public class Good { @Id @Column(name="GoodId", length=10) private String goodId; @Column(name="GoodName", length=100) private String goodName; @Column(name="UnitName", length=20) private String unitName; public String getGoodId(){return goodId;} public void setGoodId(String goodId){this.goodId=goodId;} public String getGoodName(){return goodName;} public void setGoodName(String goodName){this.goodName=goodName;} public String getUnitName(){return unitName;} public void setUnitName(String unitName){this.unitName=unitName;} }
