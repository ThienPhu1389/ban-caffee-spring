package com.bancaffee.model;
import jakarta.persistence.*;
@Entity @Table(name="recordtype", schema="management")
public class Recordtype { @Id @Column(name="TypeId") private Integer typeId; @Column(name="TypeName", length=100) private String typeName; public Integer getTypeId(){return typeId;} public void setTypeId(Integer typeId){this.typeId=typeId;} public String getTypeName(){return typeName;} public void setTypeName(String typeName){this.typeName=typeName;} }
