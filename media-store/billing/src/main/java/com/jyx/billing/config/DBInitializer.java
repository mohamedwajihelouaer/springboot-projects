package com.jyx.billing.config;

import com.jyx.billing.domain.*;
import com.jyx.billing.repository.bill.BillRepository;
import com.jyx.billing.repository.customer.CustomerRepository;
import com.jyx.billing.repository.order.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Seeds the database with sample customers, orders (with items and details) and bills.
 * Runs in a single transaction and does nothing if customers already exist.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DBInitializer implements CommandLineRunner {

    private static final BigDecimal TAX_RATE = new BigDecimal("0.20");

    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;
    private final BillRepository billRepository;

    @Override
    @Transactional
    public void run(String @NonNull ... args) {
        if (customerRepository.count() > 0) {
            log.info("Database already contains data, skipping seeding");
            return;
        }

        // ---- Customers (each with a billing address) ----
        var john = customer("John", "Smith", "john.smith@example.com", "+1 212 555 0101",
                address("12 Main Street", "10001", "New York", "NY", "USA"));
        var jack = customer("Jack", "Stones", "jack.stones@example.com", "+1 415 555 0199",
                address("1 Office Park", "94105", "San Francisco", "CA", "USA"));
        var emma = customer("Emma", "Dubois", "emma.dubois@example.com", "+33 1 23 45 67 89",
                address("8 Rue de Rivoli", "75004", "Paris", null, "France"));
        customerRepository.saveAll(List.of(john, jack, emma));

        // ---- Orders (each with items and computed details) ----
        var orders = List.of(
                order(john, "ORD-2026-0001", LocalDateTime.of(2026, 11, 2, 10, 15), OrderStatus.DELIVERED,
                        "Leave at the front desk",
                        item("BK-9780134685991", "Effective Java, 3rd Edition", 1, "45.99"),
                        item("BK-9781617294945", "Spring in Action, 6th Edition", 2, "39.50")),
                order(john, "ORD-2026-0002", LocalDateTime.of(2026, 12, 1, 18, 40), OrderStatus.SHIPPED,
                        null,
                        item("BR-5051892230100", "Interstellar (Blu-ray)", 1, "14.99")),
                order(jack, "ORD-2026-0003", LocalDateTime.of(2026, 12, 5, 9, 5), OrderStatus.PROCESSING,
                        "Gift wrap please",
                        item("CD-0602547288509", "Random Access Memories (CD)", 1, "12.49"),
                        item("VN-0602547288516", "Random Access Memories (Vinyl)", 1, "34.90"),
                        item("BK-9780132350884", "Clean Code", 1, "37.95")),
                order(jack, "ORD-2026-0004", LocalDateTime.of(2026, 12, 8, 14, 30), OrderStatus.CANCELLED,
                        null,
                        item("BR-5051892123456", "The Dark Knight Trilogy (Blu-ray)", 1, "29.99")),
                order(emma, "ORD-2026-0005", LocalDateTime.of(2026, 12, 10, 11, 0), OrderStatus.CREATED,
                        "Deliver after 6pm",
                        item("BK-9782070612758", "Le Petit Prince", 3, "8.90"))
        );
        orderRepository.saveAll(orders);

        // ---- Bills (only for billable orders) ----
        var bills = orders.stream()
                .filter(order -> order.getStatus().isBillable())
                .map(order -> Bill.issueFor(order,
                        order.getOrderNumber().replace("ORD", "INV"),
                        order.getOrderDate().plusHours(1)))
                .toList();
        billRepository.saveAll(bills);

        log.info("Seeded {} customers, {} orders and {} bills",
                customerRepository.count(), orderRepository.count(), billRepository.count());
    }

    private static Customer customer(String firstName, String lastName, String email, String phone,
                                     BillingAddress billingAddress) {
        var customer = Customer.builder()
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .phone(phone)
                .build();
        customer.setBillingAddress(billingAddress); // keeps both sides of the one-to-one in sync
        return customer;
    }

    private static BillingAddress address(String street, String postalCode, String city, String state,
                                          String country) {
        return BillingAddress.builder()
                .street(street)
                .postalCode(postalCode)
                .city(city)
                .state(state)
                .country(country)
                .build();
    }

    private static Order order(Customer customer, String orderNumber, LocalDateTime orderDate, OrderStatus status,
                               String shippingNotes, OrderItem... items) {
        var order = Order.builder()
                .orderNumber(orderNumber)
                .orderDate(orderDate)
                .status(status)
                .build();
        customer.addOrder(order);
        for (OrderItem item : items) {
            order.addItem(item);
        }
        order.setOrderDetails(OrderDetails.builder().shippingNotes(shippingNotes).build());
        order.recalculateTotals(TAX_RATE);
        return order;
    }

    private static OrderItem item(String sku, String name, int quantity, String unitPrice) {
        return OrderItem.builder()
                .productSku(sku)
                .productName(name)
                .quantity(quantity)
                .unitPrice(new BigDecimal(unitPrice))
                .build();
    }
}
