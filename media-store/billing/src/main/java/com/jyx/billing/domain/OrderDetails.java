package com.jyx.billing.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * One-to-one extension of an Order holding totals and shipping info.
 * Part of the Order aggregate; the unique order_id FK guarantees at most one details row per order.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "order_details")
public class OrderDetails extends AbstractEntity {

    // Owning side: order_details.order_id (unique → strictly one-to-one)
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    @JsonIgnore
    @ToString.Exclude
    private Order order;

    @Column(nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal subtotal = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal taxAmount = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal totalAmount = BigDecimal.ZERO;

    private String shippingNotes;

    void applyTotals(BigDecimal subtotal, BigDecimal taxRate) {
        this.subtotal = subtotal.setScale(2, RoundingMode.HALF_UP);
        this.taxAmount = subtotal.multiply(taxRate).setScale(2, RoundingMode.HALF_UP);
        this.totalAmount = this.subtotal.add(this.taxAmount);
    }
}
