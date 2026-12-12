package com.jyx.billing.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Invoice issued for exactly one order. Customer name, address and amount are copied at issue time,
 * so a historical bill does not change when the customer later updates their profile.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "bills")
public class Bill extends AbstractEntity {

    @Column(nullable = false, unique = true, length = 30)
    private String invoiceNumber;

    @Column(nullable = false)
    private LocalDateTime issuedAt;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    // Point-in-time snapshot fields so historical bills stay immutable
    @Column(nullable = false)
    private String billedCustomerName;

    private String billedAddress;

    // Owning side: bills.order_id (unique → at most one bill per order)
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", unique = true, nullable = false)
    @ToString.Exclude
    private Order order;

    public static Bill issueFor(Order order, String invoiceNumber, LocalDateTime issuedAt) {
        if (!order.getStatus().isBillable()) {
            throw new IllegalStateException("Order " + order.getOrderNumber() + " is " + order.getStatus() + " and cannot be billed");
        }
        Customer customer = order.getCustomer();
        BillingAddress address = customer.getBillingAddress();

        Bill bill = Bill.builder()
                .invoiceNumber(invoiceNumber)
                .issuedAt(issuedAt)
                .totalAmount(order.getOrderDetails().getTotalAmount())
                .billedCustomerName(customer.getFirstName() + " " + customer.getLastName())
                .billedAddress(address != null ? address.asSingleLine() : null)
                .order(order)
                .build();
        order.setBill(bill);
        return bill;
    }
}
