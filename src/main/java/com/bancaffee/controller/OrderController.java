package com.bancaffee.controller;

import com.bancaffee.dto.CheckoutForm;
import com.bancaffee.model.Cart;
import com.bancaffee.model.CustomerDetail;
import com.bancaffee.repository.CustomerDetailRepository;
import com.bancaffee.repository.OrderRepository;
import com.bancaffee.service.CartService;
import com.bancaffee.service.OrderService;
import com.bancaffee.util.SessionHelper;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/order")
public class OrderController {
    private final OrderRepository orderRepository;
    private final CustomerDetailRepository detailRepository;
    private final CartService cartService;
    private final OrderService orderService;

    public OrderController(OrderRepository orderRepository, CustomerDetailRepository detailRepository, CartService cartService, OrderService orderService) {
        this.orderRepository = orderRepository;
        this.detailRepository = detailRepository;
        this.cartService = cartService;
        this.orderService = orderService;
    }

    @GetMapping
    public String index() { return "order/index"; }

    @GetMapping("/history")
    public String history(HttpSession session, Model model) {
        String userId = SessionHelper.getCustomerId(session);
        if (userId == null) return "redirect:/user/login";
        model.addAttribute("orders", orderRepository.findByCustomer_CustomerIdOrderByRecivingDateDesc(userId));
        return "order/history";
    }

    @GetMapping("/details")
    public String details(@RequestParam String id, HttpSession session, Model model) {
        String userId = SessionHelper.getCustomerId(session);
        if (userId == null) return "redirect:/user/login";
        return orderRepository.findDetail(id)
                .filter(order -> order.getCustomerId() != null && order.getCustomerId().trim().equals(userId.trim()))
                .map(order -> { model.addAttribute("order", order); return "order/details"; })
                .orElse("error/404");
    }

    @GetMapping("/checkout")
    public String checkout(HttpSession session, Model model) {
        String userId = SessionHelper.getCustomerId(session);
        if (userId == null) return "redirect:/user/login";
        Cart cart = cartService.getCart(session);
        if (cart.getItems().isEmpty()) return "redirect:/";
        CustomerDetail customer = detailRepository.findById(userId).orElse(null);
        CheckoutForm form = new CheckoutForm();
        if (customer != null) {
            form.setReceiverName(customer.getFullName());
            form.setReceiverPhone(customer.getPhoneNum());
            form.setReceiverAddress(customer.getAddr());
        }
        form.setCartItems(cart.getItems());
        form.setGrandTotal(cart.totalMoney());
        model.addAttribute("checkoutForm", form);
        return "order/checkout";
    }

    @PostMapping("/checkout")
    public String checkoutSubmit(@Valid @ModelAttribute CheckoutForm checkoutForm, BindingResult result, HttpSession session, Model model) {
        String userId = SessionHelper.getCustomerId(session);
        if (userId == null) return "redirect:/user/login";
        Cart cart = cartService.getCart(session);
        if (cart.getItems().isEmpty()) return "redirect:/";
        if (result.hasErrors()) {
            checkoutForm.setCartItems(cart.getItems());
            checkoutForm.setGrandTotal(cart.totalMoney());
            return "order/checkout";
        }
        try {
            orderService.createOrder(cart, userId);
            cartService.clear(session);
            return "order/order-success";
        } catch (Exception ex) {
            model.addAttribute("error", "Lỗi đặt hàng: " + ex.getMessage());
            checkoutForm.setCartItems(cart.getItems());
            checkoutForm.setGrandTotal(cart.totalMoney());
            return "order/checkout";
        }
    }
    @PostMapping("/cancel")
    public String cancel(@RequestParam String id, HttpSession session, RedirectAttributes redirectAttributes) {
        String userId = SessionHelper.getCustomerId(session);
        if (userId == null) return "redirect:/user/login";
        try {
            orderService.cancelOrder(id, userId);
            redirectAttributes.addFlashAttribute("successMessage", "Đã hủy đơn hàng thành công.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/order/history";
    }

}
