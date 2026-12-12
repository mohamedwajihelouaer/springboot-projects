package com.jyx.billing.domain;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.rest.core.annotation.RestResource;

import java.util.ArrayList;
import java.util.List;

/**
 * Aggregate root for a customer. Owns its billing address; orders are a separate aggregate.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "customers")
public class Customer extends AbstractEntity {

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Column(nullable = false, unique = true)
    private String email;

    private String phone;

    // Owning side: customers.billing_address_id. The address lives and dies with the customer.
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "billing_address_id", unique = true)
    @RestResource(path = "billingAddress", rel = "address")
    @ToString.Exclude
    private BillingAddress billingAddress;

    // Inverse side: orders.customer_id. No cascade: orders have their own lifecycle and repository,
    // and a customer with order history must not be deleted silently.
    @OneToMany(mappedBy = "customer")
    @Builder.Default
    @ToString.Exclude
    private List<Order> orders = new ArrayList<>();

    public void setBillingAddress(BillingAddress billingAddress) {
        this.billingAddress = billingAddress;
        if (billingAddress != null) {
            billingAddress.setCustomer(this);
        }
    }

    public void addOrder(Order order) {
        orders.add(order);
        order.setCustomer(this);
    }
}
