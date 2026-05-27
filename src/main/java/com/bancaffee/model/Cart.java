package com.bancaffee.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Cart implements Serializable {
    private List<CartItem> items = new ArrayList<>();
    public List<CartItem> getItems() { return items; }
    public void setItems(List<CartItem> items) { this.items = items; }
    public int quantity() { return items.stream().mapToInt(CartItem::getQuantity).sum(); }
    public BigDecimal totalMoney() { return items.stream().map(CartItem::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add); }
    public void addItem(CartItem item) {
        items.stream().filter(x -> x.getProductId().equals(item.getProductId())).findFirst()
                .ifPresentOrElse(x -> x.setQuantity(x.getQuantity() + item.getQuantity()), () -> items.add(item));
    }
    public void removeItem(String id) { items.removeIf(x -> x.getProductId().equals(id)); }
    public void updateQuantity(String id, int newQuantity) {
        if (newQuantity <= 0) removeItem(id);
        else items.stream().filter(x -> x.getProductId().equals(id)).findFirst().ifPresent(x -> x.setQuantity(newQuantity));
    }
}
