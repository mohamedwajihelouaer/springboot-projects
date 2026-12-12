package com.jyx.billing.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Aggregate root for an order. Owns its line items and its details (totals and shipping info).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "orders")
public class Order extends AbstractEntity {

    // Human-readable business key, separate from the technical id
    @Column(nullable = false, unique = true, length = 30)
    private String orderNumber;

    @Column(nullable = false)
    private LocalDateTime orderDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus status;

    // Owning side: orders.customer_id
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    @ToString.Exclude
    private Customer customer;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @ToString.Exclude
    private List<OrderItem> items = new ArrayList<>();

    // Inverse side: order_details.order_id
    @OneToOne(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude
    private OrderDetails orderDetails;

    // Inverse side: bills.order_id. A bill is its own aggregate, so no cascade.
    @OneToOne(mappedBy = "order")
    @ToString.Exclude
    private Bill bill;

    public void addItem(OrderItem item) {
        items.add(item);
        item.setOrder(this);
    }

    public void removeItem(OrderItem item) {
        items.remove(item);
        item.setOrder(null);
    }

    public void setOrderDetails(OrderDetails orderDetails) {
        this.orderDetails = orderDetails;
        if (orderDetails != null) {
            orderDetails.setOrder(this);
        }
    }

    /** Recomputes subtotal, tax and total in OrderDetails from the current line items. */
    public void recalculateTotals(BigDecimal taxRate) {
        BigDecimal subtotal = items.stream()
                .map(OrderItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (orderDetails == null) {
            setOrderDetails(new OrderDetails());
        }
        orderDetails.applyTotals(subtotal, taxRate);
    }
}
