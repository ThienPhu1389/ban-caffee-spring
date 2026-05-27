package com.bancaffee.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class RegisterForm {
    @NotBlank(message = "Vui lòng nhập email")
    @Email(message = "Email không đúng định dạng")
    @Size(max = 50, message = "Email tối đa 50 ký tự")
    private String email;

    @NotBlank(message = "Vui lòng nhập mật khẩu")
    @Size(min = 6, max = 50, message = "Mật khẩu phải từ 6 đến 50 ký tự")
    private String password;

    @NotBlank(message = "Vui lòng nhập họ tên")
    @Size(max = 50, message = "Họ tên tối đa 50 ký tự")
    private String fullname;

    @Size(max = 100, message = "Địa chỉ tối đa 100 ký tự")
    private String address;

    @NotBlank(message = "Vui lòng nhập số điện thoại")
    @Pattern(regexp = "^(0[0-9]{9})$", message = "Số điện thoại phải gồm 10 số và bắt đầu bằng 0")
    private String phone;

    // Trong database thật: IdNumber CHAR(11), cho phép null.
    @Pattern(regexp = "^$|^[0-9]{9,11}$", message = "CMND/CCCD phải gồm 9 đến 11 số theo cấu trúc database")
    private String cccd;

    @Pattern(regexp = "^$|Nam|Nữ|Khác", message = "Giới tính không hợp lệ")
    private String gender;

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = trim(email); }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getFullname() { return fullname; }
    public void setFullname(String fullname) { this.fullname = trim(fullname); }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = trim(address); }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = digits(phone); }
    public String getCccd() { return cccd; }
    public void setCccd(String cccd) { this.cccd = digits(cccd); }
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
