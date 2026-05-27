package com.bancaffee.service;

import com.bancaffee.model.Cart;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

@Service
public class CartService {
    public Cart getCart(HttpSession session) {
        Cart cart = (Cart) session.getAttribute("Cart");
        if (cart == null) {
            cart = new Cart();
            session.setAttribute("Cart", cart);
        }
        return cart;
    }
    public void saveCart(HttpSession session, Cart cart) { session.setAttribute("Cart", cart); }
    public void clear(HttpSession session) { session.removeAttribute("Cart"); }
}
