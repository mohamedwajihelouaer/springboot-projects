package com.jyx.books.api.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.junit.jupiter.api.Assertions.*;

// @SpringBootTest runs everything
@DataJpaTest
class BookOrderRepositoryTest {

    @Autowired
    BookOrderRepository bookOrderRepository;

    @Autowired
    CustomerRepository customerRepository;

    @Autowired
    BookRepository  bookRepository;


    @BeforeEach
    void setUp() {

    }


    @Test
    void  testBookOrders() {
    }
}