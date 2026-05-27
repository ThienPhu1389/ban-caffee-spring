package com.bancaffee.repository;
import com.bancaffee.model.Order;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;
public interface OrderRepository extends JpaRepository<Order, String> {
    List<Order> findByCustomer_CustomerIdOrderByRecivingDateDesc(String customerId);
    @Query("select o from Order o left join fetch o.orderDetails od left join fetch od.product left join fetch o.customer c left join fetch c.customerDetail where o.orderId = :id")
    Optional<Order> findDetail(@Param("id") String id);
}
