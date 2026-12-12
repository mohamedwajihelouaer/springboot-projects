# Billing Service

Part of the **Media Store** projects. A service for customers, orders, and bills that uses **Spring Data REST** to expose JPA repositories as hypermedia (HAL) endpoints.

## Tech Stack

- Java 25, Spring Boot 4.0.8
- Spring Data JPA, Spring Data REST, HAL Explorer
- H2 in-memory database
- Lombok

## Running

```bash
./mvnw spring-boot:run
```

The service starts on `http://localhost:8081/api/v1`. Open that URL in a browser to explore the API with HAL Explorer.

On startup, `DBInitializer` seeds sample customers, orders, and bills.

## Entity Relationship Diagram

```mermaid
erDiagram
    CUSTOMERS ||--o| BILLING_ADDRESSES : "is billed at"
    CUSTOMERS ||--o{ ORDERS : places
    ORDERS ||--|{ ORDER_ITEMS : contains
    ORDERS ||--|| ORDER_DETAILS : has
    ORDERS ||--o| BILLS : "is invoiced by"

    CUSTOMERS {
        bigint id PK
        bigint version
        varchar first_name
        varchar last_name
        varchar email UK
        varchar phone
        bigint billing_address_id FK, UK "nullable"
    }

    BILLING_ADDRESSES {
        bigint id PK
        bigint version
        varchar street
        varchar postal_code
        varchar city
        varchar state "nullable"
        varchar country
    }

    ORDERS {
        bigint id PK
        bigint version
        varchar order_number UK "e.g. ORD-2026-0001"
        timestamp order_date
        varchar status "OrderStatus enum"
        bigint customer_id FK
    }

    ORDER_ITEMS {
        bigint id PK
        bigint version
        bigint order_id FK
        varchar product_sku "reference to the inventory service"
        varchar product_name "snapshot at order time"
        int quantity
        decimal unit_price "snapshot at order time"
    }

    ORDER_DETAILS {
        bigint id PK
        bigint version
        bigint order_id FK, UK
        decimal subtotal
        decimal tax_amount
        decimal total_amount
        varchar shipping_notes "nullable"
    }

    BILLS {
        bigint id PK
        bigint version
        varchar invoice_number UK "e.g. INV-2026-0001"
        timestamp issued_at
        decimal total_amount "snapshot of order total"
        varchar billed_customer_name "snapshot"
        varchar billed_address "snapshot"
        bigint order_id FK, UK
    }
```

### Order Status Lifecycle

```mermaid
stateDiagram-v2
    [*] --> CREATED
    CREATED --> PROCESSING
    CREATED --> CANCELLED
    PROCESSING --> SHIPPED
    PROCESSING --> CANCELLED
    SHIPPED --> DELIVERED
    DELIVERED --> [*]
    CANCELLED --> [*]
```

A bill can only be issued for orders in the `PROCESSING`, `SHIPPED`, or `DELIVERED` state.

### Aggregates and Design Notes

| Aggregate root | Owned parts | REST resource |
|---|---|---|
| `Customer` | `BillingAddress` | `/customers` |
| `Order` | `OrderItem`, `OrderDetails` | `/orders` |
| `Bill` | — | `/bills` |

- **Cascades stay inside an aggregate.** A customer cascades to its billing address, and an order cascades to its items and details. There is no cascade from a customer to its orders, or from an order to its bill.
- **Owned parts have no repository.** Spring Data REST renders them inline in the parent's JSON. Links between aggregates, such as `/orders/1/customer` or `/orders/1/bill`, appear as HAL links.
- **Order items have no foreign key to a product table.** Products belong to the inventory service, so an item stores the product SKU plus the name and price at order time.
- **Bills are immutable snapshots.** The customer name, address, and total are copied when the bill is issued, so a historical invoice doesn't change when the customer updates their profile.
- **One base class:** every entity extends `AbstractEntity`, which holds the generated `id` and the `version` column used for optimistic locking (`@Version`). Entities declare only their own business fields.
- **One-to-one relationships use a unique foreign key** (`customers.billing_address_id`, `order_details.order_id`, `bills.order_id`), so the database rejects a second address, details row, or bill for the same parent.

## Endpoints

All paths are relative to `http://localhost:8081/api/v1`.

| Endpoint | Description |
|---|---|
| `GET /customers` | List customers (each with its billing address) |
| `GET /customers/{id}/orders` | List a customer's orders |
| `GET /customers/search/findByLastName?lastName=Smith` | Find customers by last name |
| `GET /orders` | List orders (each with its items and details) |
| `GET /orders/{id}/bill` | Get an order's bill (404 if the order isn't billed) |
| `GET /orders/search/findByStatus?status=DELIVERED` | Find orders by status |
| `GET /orders/search/findByCustomerId?customerId=1` | Find a customer's orders |
| `GET /bills` | List bills |
| `GET /bills/search/findByInvoiceNumber?invoiceNumber=INV-2026-0001` | Find a bill by invoice number |

Projections on customers: `?projection=fullCustomerName` and `?projection=partialXXX`.
