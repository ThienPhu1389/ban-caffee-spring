package com.bancaffee.dto;

import com.bancaffee.model.CartItem;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class CheckoutForm {
    @NotBlank(message = "Vui lòng nhập người nhận")
    private String receiverName;
    @NotBlank(message = "Vui lòng nhập số điện thoại")
    private String receiverPhone;
    @NotBlank(message = "Vui lòng nhập địa chỉ")
    private String receiverAddress;
    @Pattern(regexp = "COD|CARD|EWALLET", message = "Phương thức thanh toán không hợp lệ")
    private String paymentMethod = "COD";
    private String note;
    private List<CartItem> cartItems = new ArrayList<>();
    private BigDecimal grandTotal = BigDecimal.ZERO;

    public String getReceiverName() { return receiverName; }
    public void setReceiverName(String receiverName) { this.receiverName = receiverName; }
    public String getReceiverPhone() { return receiverPhone; }
    public void setReceiverPhone(String receiverPhone) { this.receiverPhone = receiverPhone; }
    public String getReceiverAddress() { return receiverAddress; }
    public void setReceiverAddress(String receiverAddress) { this.receiverAddress = receiverAddress; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public List<CartItem> getCartItems() { return cartItems; }
    public void setCartItems(List<CartItem> cartItems) { this.cartItems = cartItems; }
    public BigDecimal getGrandTotal() { return grandTotal; }
    public void setGrandTotal(BigDecimal grandTotal) { this.grandTotal = grandTotal; }
}
