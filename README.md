# Campus Marketplace

A RESTful API for a university item-sharing marketplace. Students can
publish items and make them available for **selling, borrowing, or
exchanging**.

## Features

-   User registration and profile retrieval, update, and deletion.
-   Item creation, retrieval, update, and deletion.
-   Item options for `SELL`, `BORROW`, and `EXCHANGE`.
-   Item listing with pagination, sorting, and configurable page size.
-   Request validation and centralized exception handling.
-   HTTP Basic authentication with BCrypt password hashing.
-   PostgreSQL persistence through Spring Data JPA and Hibernate.
-   OpenAPI documentation through Swagger UI.

## Tech Stack

-   Java 21
-   Spring Boot 4.1.1
-   Spring Web MVC
-   Spring Data JPA / Hibernate
-   Spring Security
-   PostgreSQL
-   Maven
-   Springdoc OpenAPI
-   JUnit 5, Spring Boot Test

## Domain Model

The application uses three main entities:

  -----------------------------------------------------------------------
  Entity                              Description
  ----------------------------------- -----------------------------------
  `User`                              A registered marketplace user.
                                      Email is unique; phone is optional
                                      and unique when provided.

  `Item`                              An item listed by a user. Each item
                                      has one owner.

  `ItemOption`                        An action offered for an item. An
                                      item can have at most one option of
                                      each type.
  -----------------------------------------------------------------------

### Item values

-   **Status:** `RESERVED`, `AVAILABLE`, `SOLD`, `EXCHANGED`, `CLOSED`
-   **Condition:** `POOR`, `GOOD`, `EXCELLENT`
-   **Category:** `CALCULATORS`, `BOOKS`, `SUMMARIES`, `ELECTRONICS`,
    `OTHERS`

### Item option values

-   **Type:** `SELL`, `BORROW`, `EXCHANGE`
-   **Status:** `AVAILABLE`, `RESERVED`, `COMPLETED`, `CLOSED`
-   A `SELL` option requires a price. `BORROW` and `EXCHANGE` options
    may omit it.
-   The database enforces uniqueness for the combination of `item_id`
    and `option_type`.

## Getting Started

### Prerequisites

-   JDK 21
-   PostgreSQL
-   Maven (or use the included Maven Wrapper)

### 1. Clone the repository

``` bash
git clone https://github.com/ibrahim-y-work/campus-marketplace.git
cd campus-marketplace
```

### 2. Create a PostgreSQL database

Create an empty database, for example:

``` sql
CREATE DATABASE campus_marketplace;
```

### 3. Configure environment variables

The application reads database credentials from environment variables.
Set them in the terminal before starting the application:

``` bash
export DB_URL="jdbc:postgresql://localhost:5432/campus_marketplace"
export DB_USERNAME="your_postgres_username"
export DB_PASSWORD="your_postgres_password"
```

`DDL_AUTO` is optional. It defaults to `update`, which lets Hibernate
update the schema while retaining existing data.

``` bash
export DDL_AUTO=update
```

For a fresh schema on startup, the project configuration also supports
`create-drop`; this recreates the schema and drops it when the
application shuts down. **Do not use `create-drop` when you need to
preserve data.**

### 4. Run the application

From the `marketplace` directory:

``` bash
./mvnw spring-boot:run
```

On Windows, use:

``` powershell
.\mvnw.cmd spring-boot:run
```

The API starts on the default Spring Boot port:

``` text
http://localhost:8080
```

### 5. Run tests

``` bash
./mvnw test
```

## API Overview

All endpoints are prefixed with `/api/v1`.

### Users --- `/users`

  Method     Endpoint               Access          Description
  ---------- ---------------------- --------------- ------------------
  `POST`     `/api/v1/users`        Public          Register a user
  `GET`      `/api/v1/users/{id}`   Authenticated   Get a user by ID
  `PUT`      `/api/v1/users/{id}`   Authenticated   Update a user
  `DELETE`   `/api/v1/users/{id}`   Authenticated   Delete a user

New registrations are assigned the `USER` role by the service. Passwords
are stored using BCrypt hashing and are not included in user response
DTOs.

### Items --- `/items`

  ----------------------------------------------------------------------------
  Method            Endpoint               Access            Description
  ----------------- ---------------------- ----------------- -----------------
  `POST`            `/api/v1/items`        Authenticated     Create an item

  `GET`             `/api/v1/items/{id}`   Public            Get an item by ID

  `GET`             `/api/v1/items`        Public            List items with
                                                             pagination and
                                                             sorting

  `PUT`             `/api/v1/items/{id}`   Authenticated     Update an item

  `DELETE`          `/api/v1/items/{id}`   Authenticated     Delete an item
  ----------------------------------------------------------------------------

The item listing endpoint supports these query parameters:

  ------------------------------------------------------------------------
  Parameter                                  Default Description
  --------------------- ---------------------------- ---------------------
  `page`                                         `0` Zero-based page
                                                     number

  `size`                                        `10` Page size;
                                                     constrained by the
                                                     service to a maximum
                                                     of 50

  `sortBy`                               `createdAt` Sort field:
                                                     `createdAt`,
                                                     `updatedAt`, `name`,
                                                     `category`,
                                                     `condition`, or
                                                     `itemStatus`

  `sortDir`                                   `DESC` Sort direction; `ASC`
                                                     selects ascending
                                                     order, otherwise
                                                     descending
  ------------------------------------------------------------------------

Example:

``` http
GET /api/v1/items?page=0&size=10&sortBy=createdAt&sortDir=DESC
```

### Item Options --- `/item-options`

  -----------------------------------------------------------------------------------
  Method            Endpoint                      Access            Description
  ----------------- ----------------------------- ----------------- -----------------
  `POST`            `/api/v1/item-options`        Authenticated     Add an option to
                                                                    an item

  `GET`             `/api/v1/item-options/{id}`   Public            Get an option by
                                                                    ID

  `PUT`             `/api/v1/item-options/{id}`   Authenticated     Update an option

  `DELETE`          `/api/v1/item-options/{id}`   Authenticated     Delete an option
  -----------------------------------------------------------------------------------

An option belongs to an existing item. Its parent item cannot be changed
when updating the option, and duplicate option types for the same item
are rejected.

## Example Requests

### Register a user

``` http
POST /api/v1/users
Content-Type: application/json
```

``` json
{
  "firstName": "Ibrahim",
  "lastName": "Yasser",
  "email": "ibrahim@example.com",
  "phone": "+201000000000",
  "password": "your-password"
}
```

### Create an item

This endpoint requires HTTP Basic authentication.

``` http
POST /api/v1/items
Content-Type: application/json
```

``` json
{
  "ownerId": "USER_UUID",
  "name": "Scientific Calculator",
  "description": "Casio scientific calculator in good condition.",
  "status": "AVAILABLE",
  "condition": "GOOD",
  "category": "CALCULATORS"
}
```

### Add a selling option

A `SELL` option requires a non-negative price.

``` http
POST /api/v1/item-options
Content-Type: application/json
```

``` json
{
  "itemId": "ITEM_UUID",
  "optionType": "SELL",
  "status": "AVAILABLE",
  "price": 450.00
}
```

## Authentication & Authorization

The API uses **HTTP Basic authentication**.

-   User registration (`POST /api/v1/users`) is public.
-   Reading items and item options is public.
-   Other API operations require authentication.
-   Authenticate with the registered user's **email address** as the
    HTTP Basic username and the password supplied during registration.
-   Passwords are hashed using `BCryptPasswordEncoder`.
-   Swagger UI and OpenAPI endpoints are public.

The current security configuration requires authentication for protected
operations; it does not define separate endpoint permissions for `USER`
and `ADMIN` roles.

## API Documentation

When the application is running, open Swagger UI:

``` text
http://localhost:8080/swagger-ui/index.html
```

OpenAPI JSON:

``` text
http://localhost:8080/v3/api-docs
```

## Project Structure

``` text
marketplace/
├── src/
│   ├── main/
│   │   ├── java/com/campusmarketplace/marketplace/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── enums/
│   │   │   ├── exception/
│   │   │   ├── repository/
│   │   │   ├── restcontroller/
│   │   │   ├── security/
│   │   │   └── service/
│   │   └── resources/
│   │       └── application.properties
│   └── test/
├── sql-scripts/
│   └── tables
└── pom.xml
```

## Database Schema

A reference SQL schema is available in `sql-scripts/tables`. It
describes the `users`, `items`, and `item_options` tables and their
relationships and constraints. By default, Hibernate manages the schema
using the configured `DDL_AUTO` strategy.

------------------------------------------------------------------------

Developed as a university project to practice Java backend development
and REST API design.
