package com.jyx.books.api.entity;


import jakarta.persistence.*;
import lombok.Builder;
import lombok.Data;

import java.util.HashSet;
import java.util.Set;

@Entity
@Data
@Builder
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String firstName;
    private String lastName;


    @Builder.Default
    @OneToMany(mappedBy = "customer")
    private Set<BookOrder> bookOrders = new HashSet<>();

    @OneToOne(cascade =  CascadeType.PERSIST)
    private CustomerBox customerBox;

}
