# Spring Boot Projects

![Java](https://img.shields.io/badge/Java-25-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.8-6DB33F?logo=springboot)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36?logo=apachemaven)
![Status](https://img.shields.io/badge/status-work%20in%20progress-yellow)

A collection of hands-on Spring Boot projects for learning and practicing the Spring ecosystem: REST APIs, Spring Data JPA / JDBC / REST, Spring Batch, Retry and Async mecanisms, Spring Security, database migrations, and testing and more

Each project is a **standalone Maven project** with its own `pom.xml` and Maven wrapper, so you can build, run, and open it in an IDE on its own.

---

## Table of Contents

- [Repository Structure](#repository-structure)
- [Projects at a Glance](#projects-at-a-glance)
- [Prerequisites](#prerequisites)
- [Media Store](#media-store)
  - [Books API](#books-api)
  - [Customer Billing Service](#customer-billing-service)
  - [Inventory (Data Loader Batch Processor)](#inventory-data-loader-batch-processor)
- [Roadmap](#roadmap)
- [Learning Notes: Spring Data REST](#learning-notes-spring-data-rest)
- [Author](#author)

---

## Repository Structure

```text
springboot-projects/
├── README.md
└── media-store/              # Related services for an online media store
    ├── books-api/            # Book catalogue REST API (MySQL, Flyway, MapStruct)
    ├── billing/              # Customer billing service (Spring Data REST, H2, Security)
    └── inventory/            # Inventory data loader (Spring Batch, Spring Retry, PostgreSQL)
```

## Projects at a Glance

| Project | Description | Key Technologies | Database | Default Port |
|---|---|---|---|---|
| [Books API](media-store/books-api) | CRUD and search API for a book catalogue | Spring MVC, Data JPA, Flyway, MapStruct, OpenCSV | MySQL 8 (Docker) | `8080` |
| [Billing](media-store/billing) | Customer, order, and bill management exposed through hypermedia | Spring Data REST, HAL Explorer, Spring Security | H2 (in-memory) | `8081` |
| [Inventory](media-store/inventory) | Batch loading of inventory data with resilient retries | Spring Batch, Spring Data JDBC/JPA, Spring Retry, AspectJ | PostgreSQL | — |

## Prerequisites

- **JDK 25**
- **Maven 3.9+**. Optional, because each project ships with a Maven wrapper (`mvnw` / `mvnw.cmd`).
- **Docker** and **Docker Compose**, for the Books API MySQL database.
- An IDE such as IntelliJ IDEA or VS Code with the Java extensions. Open **each project folder separately**.

---

## Media Store

A set of related services that together model an online media store: a book catalogue, customer billing, and inventory loading. The services are independent, and each has its own build, database, and port.

### Books API

A REST API for managing books and authors, built with a classic layered architecture: controller → service → repository.

**Features**

- Spring REST controllers with DTOs mapped with **MapStruct**
- **Spring Data JPA** repositories with derived queries for searching by ISBN, publish date, and price ranges
- **Flyway** database migrations (`src/main/resources/db/migration`)
- CSV import of books with **OpenCSV**, and database seeding with **Datafaker**
- Global exception handling, Bean Validation, Lombok
- Spring Boot Actuator
- Docker Compose for the local MySQL database
- Test suite (controllers, services, repositories) with **JaCoCo**, which enforces at least **80% line coverage**

**Run it locally**

```bash
cd media-store/books-api

# 1. Start MySQL
docker compose up -d

# 2. Create the database (first time only)
docker exec -it books-api-ctnr mysql -u root -prootpassword -e "CREATE DATABASE IF NOT EXISTS bookshop;"

# 3. Run the app with the local dev profile (Flyway migrations run on startup)
./mvnw spring-boot:run -Dspring-boot.run.profiles=localdev
```

**Main endpoints** (base path `/api/v1`)

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/books/all` | List all books |
| `GET` | `/books/{id}` | Get a book by ID |
| `GET` | `/books/isbn/{isbn}` | Get a book by ISBN |
| `GET` | `/books/isbn/{isbn}/exists` | Check whether an ISBN exists |
| `POST` | `/books` | Create a book |
| `PUT` | `/books` | Update a book |
| `DELETE` | `/books/{id}` | Delete a book |
| `GET` | `/books/publish-date/{date}` · `/books/publish-date/between` | Search by publish date |
| `GET` | `/books/price/between` · `/books/price/greater-than/{min}` · `/books/price/less-than/{max}` | Search by price |
| `GET` | `/authors` | List authors |

An Insomnium request collection is included: `media-store/books-api/Insomnium_2026-09-15.json`.

**Flyway commands**

```bash
# The Flyway Maven plugin reads credentials from environment variables
export DB_USERNAME=root DB_PASSWORD=rootpassword

./mvnw flyway:clean -Dflyway.cleanDisabled=false
./mvnw flyway:migrate
```

**Tests and coverage**

```bash
./mvnw verify    # runs the tests and the JaCoCo coverage check
# Report: target/site/jacoco/index.html
```

See [media-store/books-api/README.md](media-store/books-api/README.md) for more setup details.

### Customer Billing Service

A service for customers, orders, and bills that relies on **Spring Data REST** to expose repositories as hypermedia (HAL) endpoints with very little controller code.

**Features**

- `AbstractEntity` base class for cleaner entities
- Repositories exposed automatically as REST resources, for example `/customers`
- Projections (partial and virtual views) and excerpts
- Custom controller methods for business logic and exception handling
- Pagination and sorting
- **HAL Explorer** for browsing the API
- Spring Security for authentication and authorization (in progress)
- Logback configuration (`logback-spring.xml`)
- In-memory **H2** database, so no external setup is needed

**Run it locally**

```bash
cd media-store/billing
./mvnw spring-boot:run
```

The service starts on `http://localhost:8081/api/v1`. Open that URL in a browser to explore the API with HAL Explorer.

### Inventory (Data Loader Batch Processor)

A batch-processing service for loading inventory data, and a playground for resilience patterns.

**Features**

- **Spring Batch** jobs backed by Spring JDBC and the JPA `EntityManager`
- **Spring Retry**: `@Retryable` with exception filters, `@Recover` fallbacks, fixed backoff, and retry settings read from `retryConfig.properties`
- **PostgreSQL** as the target database

**Run it locally**

```bash
cd media-store/inventory
./mvnw spring-boot:run
```

> **Note:** This project is at an early stage. Configure a PostgreSQL datasource in `application.yaml` before running it.

---

## Roadmap

- [x] **Media Store / Books API**: Spring REST controllers, Data JPA, DTOs, MapStruct, global exception handling, Lombok, Docker Compose, Flyway migrations
  - [ ] Security
  - [ ] Content negotiation
- [ ] **Media Store / Customer Billing Service**: Spring Data REST, projections, security, integration testing
- [ ] **Media Store / Data Loader Batch Processor**: Spring Batch, Spring JDBC, Spring `EntityManager`
- [ ] **HR employee leave and performance management tool**: Thymeleaf, MySQL
- [ ] **Budget (cost and sales) calculator**: JSP, SQLite

---

## Learning Notes: Spring Data REST

Notes collected while building the [Customer Billing Service](#customer-billing-service).

<details>
<summary><strong>Repositories, HAL, and associations</strong></summary>

- Define the resource path in the repository interface:
  `@RepositoryRestResource(collectionResourceRel = "customers", path = "customers")`.
- Spring Data REST exposes **all associations as links** (HAL format).
- Sending embedded JSON objects in a `POST` only works if `@RestResource` is added to the association.
- Check how an embedded object is represented with the "get by id" endpoint after a client has sent it with `POST`.
- Practice one-to-many, many-to-one, and many-to-many associations.
- See `@RestResource` for all available options.
- Use `getResourceId` / `RepositoryRestConfiguration` to expose entity IDs in responses.

</details>

<details>
<summary><strong>Pagination and sorting</strong></summary>

- Extend `PagingAndSortingRepository` to get pagination support.
- Default page size: `spring.data.rest.default-page-size=3`.
- Sorting: `?sort=<column>,asc|desc`.

</details>

<details>
<summary><strong>Controlling JSON responses</strong></summary>

- By default, fields appear in the same order as their getters are defined.
- Class level: `@JsonPropertyOrder({"firstAppearingField"})`.
- Field level: `@JsonIgnore`, `@JsonProperty`.
- See the Jackson annotations for more specific use cases.

</details>

<details>
<summary><strong>Custom finder methods</strong></summary>

- Declare finder methods in repository interfaces, for example `findByEmail(...)`. See the *supported keywords* table in the Spring Data documentation.
- For pagination, return `Page<Entity>` instead of `List<Entity>`.

</details>

<details>
<summary><strong>Custom controller methods</strong></summary>

**Why:** to add custom exception handling and business logic.

**Steps:**

1. Annotate the controller class with `@RepositoryRestController`, plus `@RequestMapping`.
2. Add method-level mapping annotations, `@PathVariable`, and so on.

</details>

<details>
<summary><strong>Projections and excerpts</strong></summary>

Projections return a partial, hidden-data, or virtual view of the model.

- **Partial projection:** create an interface in the entities package, annotate it with `@Projection`, and add getter methods. It also works with "get by id".
- **Hidden data:** a projection can expose fields marked `@JsonIgnore` while those fields stay hidden everywhere else.
- **Virtual projection:** a custom view. For example, combine `firstName` and `lastName` into one field with Spring Expression Language (`@Value("#{target.firstName + ' ' + target.lastName}")`).
- **Excerpts:** apply a projection by default on collection resources such as `/customers`, without the `?projection=name` query parameter, so clients see the restricted view by default. Excerpts apply to **collections only**, not to single entities.
  `@RepositoryRestResource(excerptProjection = FullCustomerNameProjection.class)`
- Explore the HAL Explorer extension (`spring-data-rest-hal-explorer`).

</details>

<details>
<summary><strong>Security with Spring Data REST</strong></summary>

Authentication and authorization with Spring Security:

1. Add the `spring-boot-starter-security` dependency.
2. Create a configuration class that defines the security policy:
   - define **users and roles**
   - protect **HTTP routes** by method and/or URL with those roles

**Legacy style (Spring Security 5, `WebSecurityConfigurerAdapter`):**

```java
// Users and roles
auth.inMemoryAuthentication()
    .withUser("user1").password("{noop}password123").roles("USER")
    .and()
    .withUser("admin").password("{noop}admin").roles("ADMIN");
// Spring Security requires a PasswordEncoder; {noop} is a workaround for local tests only

// Route protection
http.httpBasic()                                                   // enable basic auth
    .and()
    .authorizeRequests()
    .antMatchers(HttpMethod.POST,   "/customers").hasRole("ADMIN")
    .antMatchers(HttpMethod.PUT,    "/customers/**").hasRole("ADMIN")
    .antMatchers(HttpMethod.PATCH,  "/customers/**").hasRole("ADMIN")
    .antMatchers(HttpMethod.DELETE, "/customers/**").hasRole("ADMIN")
    .and().csrf().disable();                                       // CSRF is rarely needed for stateless REST APIs
```

**Method-level security:**

```java
// On the configuration class
@EnableGlobalMethodSecurity(prePostEnabled = true)   // checks before/after method invocation

// In the repository interface, override JpaRepository methods
@Override
@PreAuthorize("hasRole('ROLE_ADMIN')")
void deleteById(Long id);
```

**Spring Security 6+ (the current API):** `WebSecurityConfigurerAdapter` was removed. Declare beans instead:

- a `SecurityFilterChain` bean that configures `HttpSecurity`, with `authorizeHttpRequests(...)` and `requestMatchers(...)` in place of `antMatchers`
- a `UserDetailsService` bean, such as `InMemoryUserDetailsManager`, for users and roles
- `@EnableMethodSecurity` in place of `@EnableGlobalMethodSecurity`

**To explore:**

- [ ] Why CSRF protection matters for browser-based web apps but rarely for stateless REST APIs
- [ ] How to run integration tests against secured endpoints

</details>

---

## Author

Maintained by **Wajih**. Feedback and suggestions are welcome through GitHub issues.
