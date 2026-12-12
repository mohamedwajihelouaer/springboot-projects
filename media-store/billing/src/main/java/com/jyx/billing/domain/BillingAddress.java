package com.jyx.billing.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

/**
 * Part of the Customer aggregate (no repository of its own), so it is rendered inline in customer JSON.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "billing_addresses")
public class BillingAddress extends AbstractEntity {

    @Column(nullable = false)
    private String street;

    // String, not a number: postal codes can have leading zeros and letters (e.g. "01234", "SW1A 1AA")
    @Column(nullable = false, length = 20)
    private String postalCode;

    @Column(nullable = false)
    private String city;

    private String state;

    @Column(nullable = false)
    private String country;

    // Inverse side: Customer owns the FK. Ignored in JSON to avoid infinite recursion.
    @OneToOne(mappedBy = "billingAddress")
    @JsonIgnore
    @ToString.Exclude
    private Customer customer;

    public String asSingleLine() {
        return street + ", " + postalCode + " " + city
                + (state != null ? ", " + state : "")
                + ", " + country;
    }
}
