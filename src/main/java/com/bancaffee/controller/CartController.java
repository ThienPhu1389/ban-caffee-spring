package com.bancaffee.controller;

import com.bancaffee.model.Cart;
import com.bancaffee.model.CartItem;
import com.bancaffee.repository.ProductRepository;
import com.bancaffee.service.CartService;
import com.bancaffee.util.SessionHelper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cart")
public class CartController {
    private final CartService cartService;
    private final ProductRepository productRepository;

    public CartController(CartService cartService, ProductRepository productRepository) {
        this.cartService = cartService;
        this.productRepository = productRepository;
    }

    @GetMapping({"", "/gio-hang"})
    public String gioHang(HttpSession session, Model model) {
        Cart cart = cartService.getCart(session);
        model.addAttribute("cart", cart);
        model.addAttribute("relatedProducts", productRepository.findTop4ByOrderByProductIdDesc());
        return "cart/gio-hang";
    }

    @GetMapping("/add")
    public String addToCart(@RequestParam String id, HttpSession session, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        if (!SessionHelper.isLoggedIn(session)) return "redirect:/user/login";
        String referer = request.getHeader("Referer");
        String redirect = "redirect:" + (referer != null ? referer : "/");
        Cart cart = cartService.getCart(session);
        productRepository.findById(id).ifPresentOrElse(p -> {
            cart.addItem(new CartItem(p));
            cartService.saveCart(session, cart);
            redirectAttributes.addFlashAttribute("successMessage", "Đã thêm sản phẩm vào giỏ hàng.");
        }, () -> redirectAttributes.addFlashAttribute("errorMessage", "Không tìm thấy sản phẩm."));
        return redirect;
    }

    @PostMapping("/update")
    public String updateQuantity(@RequestParam String id, @RequestParam int quantity, HttpSession session, RedirectAttributes redirectAttributes) {
        Cart cart = cartService.getCart(session);
        cart.updateQuantity(id, Math.max(quantity, 0));
        cartService.saveCart(session, cart);
        redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật giỏ hàng.");
        return "redirect:/cart/gio-hang";
    }

    @GetMapping("/remove")
    public String removeFromCart(@RequestParam String id, HttpSession session) {
        Cart cart = cartService.getCart(session);
        cart.removeItem(id);
        cartService.saveCart(session, cart);
        return "redirect:/cart/gio-hang";
    }
}
