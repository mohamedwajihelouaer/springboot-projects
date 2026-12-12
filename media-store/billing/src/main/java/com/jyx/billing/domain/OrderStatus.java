package com.jyx.billing.domain;

/**
 * Order lifecycle: CREATED → PROCESSING → SHIPPED → DELIVERED, or CANCELLED before shipping.
 */
public enum OrderStatus {
    CREATED,
    PROCESSING,
    SHIPPED,
    DELIVERED,
    CANCELLED;

    /** A bill is issued once an order is confirmed for processing, and never for cancelled orders. */
    public boolean isBillable() {
        return this == PROCESSING || this == SHIPPED || this == DELIVERED;
    }
}
