package com.bancaffee.dto;
import jakarta.validation.constraints.*;
public class ChangePasswordForm {
    @NotBlank(message = "Vui lòng nhập mật khẩu hiện tại")
    private String oldPassword;
    @NotBlank(message = "Vui lòng nhập mật khẩu mới")
    @Size(min = 6, message = "Mật khẩu mới phải dài ít nhất 6 ký tự")
    private String newPassword;
    private String confirmPassword;
    public String getOldPassword() { return oldPassword; }
    public void setOldPassword(String oldPassword) { this.oldPassword = oldPassword; }
    public String getNewPassword() { return newPassword; }
    public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
}
