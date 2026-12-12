package com.jyx.billing.repository.order;

import com.jyx.billing.domain.Order;
import com.jyx.billing.domain.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import java.util.List;

@RepositoryRestResource(collectionResourceRel = "orders", path = "orders")
public interface OrderRepository extends JpaRepository<Order, Long> {

    // orders/search/findByStatus?status=DELIVERED
    List<Order> findByStatus(@Param("status") OrderStatus status);

    // orders/search/findByCustomerId?customerId=1
    List<Order> findByCustomerId(@Param("customerId") Long customerId);
}
