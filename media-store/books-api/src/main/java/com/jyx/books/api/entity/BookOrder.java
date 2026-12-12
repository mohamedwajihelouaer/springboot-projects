package com.jyx.books.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor
@Data
public class BookOrder {


    public BookOrder(Long id, Customer customer) {
        this.id = id;
        this.setCustomer(customer);
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private    Long id;

    @ManyToOne
    private Customer customer;

    // override setter for persisting in tests
    public void setCustomer(Customer customer) {
        this.customer = customer;
        customer.getBookOrders().add(this);
    }

}
