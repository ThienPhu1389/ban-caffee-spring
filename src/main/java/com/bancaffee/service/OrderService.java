package com.bancaffee.service;

import com.bancaffee.model.Cart;
import com.bancaffee.model.CartItem;
import com.bancaffee.model.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class OrderService {
    private final JdbcTemplate jdbcTemplate;
    public OrderService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public Order createOrder(Cart cart, String customerId) {
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("Không tìm thấy khách hàng đang đăng nhập");
        }
        if (cart == null || cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new IllegalArgumentException("Giỏ hàng đang trống");
        }

        String normalizedCustomerId = customerId.trim();
        Integer customerCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(1) FROM customers.Customer WHERE CustomerId = ?",
                Integer.class,
                normalizedCustomerId
        );
        if (customerCount == null || customerCount == 0) {
            throw new IllegalArgumentException("Không tìm thấy khách hàng trong database");
        }

        String orderId = generateOrderId();
        LocalDateTime now = LocalDateTime.now();

        jdbcTemplate.update(
                "INSERT INTO dbo.orders (OrderId, Status, RecivingDate, UpdateStatusDate, CustomerId) VALUES (?, ?, ?, ?, ?)",
                orderId,
                "Tiếp nhận",
                now,
                now,
                normalizedCustomerId
        );

        for (CartItem item : cart.getItems()) {
            String productId = item.getProductId() == null ? null : item.getProductId().trim();
            if (productId == null || productId.isBlank()) {
                throw new IllegalArgumentException("Sản phẩm trong giỏ hàng không hợp lệ");
            }
            if (item.getQuantity() <= 0) {
                throw new IllegalArgumentException("Số lượng sản phẩm phải lớn hơn 0");
            }

            Integer productCount = jdbcTemplate.queryForObject(
                    "SELECT COUNT(1) FROM dbo.products WHERE ProductId = ?",
                    Integer.class,
                    productId
            );
            if (productCount == null || productCount == 0) {
                throw new IllegalArgumentException("Không tìm thấy sản phẩm: " + productId);
            }

            jdbcTemplate.update(
                    "INSERT INTO dbo.order_detail (OrderId, ProductId, Quantity) VALUES (?, ?, ?)",
                    orderId,
                    productId,
                    item.getQuantity()
            );
        }

        Order order = new Order();
        order.setOrderId(orderId);
        order.setStatus("Tiếp nhận");
        order.setRecivingDate(now);
        order.setUpdateStatusDate(now);
        order.setCustomerId(normalizedCustomerId);
        return order;
    }

    @Transactional
    public void cancelOrder(String orderId, String customerId) {
        if (orderId == null || orderId.isBlank() || customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("Thông tin hủy đơn không hợp lệ.");
        }
        Integer updated = jdbcTemplate.update(
                "UPDATE dbo.orders SET Status = N'Đã hủy', UpdateStatusDate = ? WHERE OrderId = ? AND CustomerId = ? AND Status = N'Tiếp nhận'",
                LocalDateTime.now(),
                orderId.trim(),
                customerId.trim()
        );
        if (updated == null || updated == 0) {
            throw new IllegalArgumentException("Chỉ được hủy đơn khi đơn đang ở trạng thái Chờ xác nhận.");
        }
    }

    private String generateOrderId() {
        String orderId;
        do {
            String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
            orderId = "DH" + suffix;
        } while (Boolean.TRUE.equals(jdbcTemplate.queryForObject(
                "SELECT CASE WHEN EXISTS (SELECT 1 FROM dbo.orders WHERE OrderId = ?) THEN CAST(1 AS bit) ELSE CAST(0 AS bit) END",
                Boolean.class,
                orderId
        )));
        return orderId;
    }
}
