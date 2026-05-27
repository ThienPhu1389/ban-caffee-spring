package com.bancaffee.model;
import jakarta.persistence.*;
@Entity @Table(name="sysrole", schema="management")
public class Sysrole { @Id @Column(name="RoleId", length=10) private String roleId; @Column(name="RoleName", length=50) private String roleName; public String getRoleId(){return roleId;} public void setRoleId(String roleId){this.roleId=roleId;} public String getRoleName(){return roleName;} public void setRoleName(String roleName){this.roleName=roleName;} }
