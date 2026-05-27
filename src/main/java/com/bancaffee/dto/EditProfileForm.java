package com.bancaffee.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class EditProfileForm {

    @NotBlank(message = "Vui lòng nhập họ tên")
    @Size(max = 50, message = "Họ tên không được quá 50 ký tự")
    private String fullName;

    @NotBlank(message = "Vui lòng nhập số điện thoại")
    @Pattern(regexp = "^0[0-9]{9}$", message = "Số điện thoại phải gồm 10 chữ số và bắt đầu bằng 0")
    private String phone;

    @Size(max = 100, message = "Địa chỉ không được quá 100 ký tự")
    private String address;

    @Email(message = "Email không đúng định dạng")
    @Size(max = 50, message = "Email không được quá 50 ký tự")
    private String email;

    @Pattern(regexp = "^$|^[0-9]{9,11}$", message = "CMND/CCCD phải gồm 9 đến 11 số theo cấu trúc database")
    private String idNumber;

    @Pattern(regexp = "^$|Nam|Nữ|Khác", message = "Giới tính không hợp lệ")
    private String gender;

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = trim(fullName); }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = digits(phone); }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = trim(address); }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = trim(email); }
    public String getIdNumber() { return idNumber; }
    public void setIdNumber(String idNumber) { this.idNumber = digits(idNumber); }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = trim(gender); }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    private String digits(String value) {
        if (value == null) return null;
        return value.trim().replaceAll("\\D", "");
    }
}
