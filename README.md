# Product API

[![Tests](https://github.com/lfl06/product-api/actions/workflows/tests.yml/badge.svg)](https://github.com/lfl06/product-api/actions/workflows/tests.yml)

A REST API for a product catalogue: create, search, update and delete products. Invalid requests are rejected with a message that says what is wrong.

**Built with** Java 21, Spring Boot 4.2, Spring Data JPA, H2 and OpenAPI. Tested with JUnit and MockMvc.

## Run it

You need JDK 21 or newer. The Maven Wrapper downloads everything else.

```bash
sh mvnw spring-boot:run        # Linux and macOS
.\mvnw.cmd spring-boot:run     # Windows
```

Then open <http://localhost:8080/swagger-ui/index.html> to try every endpoint in the browser.

The database lives in memory, so it starts empty and is cleared when the app stops.

## Endpoints

| Request | What it does | Success | Errors |
|---|---|---|---|
| `POST /api/v1/products` | Create a product | 201 | 400 |
| `GET /api/v1/products` | List and search products | 200 | 400 |
| `GET /api/v1/products/{id}` | Get one product | 200 | 404 |
| `PUT /api/v1/products/{id}` | Replace a product | 200 | 400, 404 |
| `DELETE /api/v1/products/{id}` | Delete a product | 204 | 404 |

### Create a product

Only `name` is required. `stock` is 0 if you leave it out.

```http
POST /api/v1/products
Content-Type: application/json

{ "name": "Keyboard", "price": 49.99, "stock": 5, "category": "Hardware" }
```

```json
{ "id": 1, "name": "Keyboard", "price": 49.99, "stock": 5, "category": "Hardware" }
```

### Search, one page at a time

```http
GET /api/v1/products?name=key&page=0&size=20
```

The search ignores upper and lower case. The `X-Total-Count` header holds the number of matches on all pages. A page has 20 products by default and 100 at most.

### Get a useful error

A request with a price of -1 and a stock of -1 returns **400 Bad Request** and names both fields:

```json
{ "message": "price: must be greater than or equal to 0.00; stock: must be greater than or equal to 0" }
```

## How a request travels

```mermaid
flowchart LR
    Client -->|JSON| Controller[ProductController<br>checks the input]
    Controller --> Service[ProductService<br>applies the rules]
    Service --> Repository[ProductRepository<br>Spring Data JPA]
    Repository --> DB[(H2)]
    Controller -.->|invalid input| Advisor[ProductExceptionAdvisor<br>turns errors into JSON]
    Service -.->|not found, wrong id| Advisor
```

- **The database entity never leaves the service.** `ProductMapper` converts between `Product` and the request and response classes, so the table can change without breaking clients.
- **Errors are handled in one place.** The controller and the service have no `try`/`catch`.
- **`PUT` checks the id.** If the body contains a different id from the path, the request is rejected instead of one of them being ignored.

## Tests

```bash
sh mvnw verify
```

[`ProductApiTest`](src/test/java/io/github/lfl06/productapi/product/ProductApiTest.java) starts the application and sends requests to every endpoint, including the invalid ones. GitHub Actions runs it on every push.

## Background

This started as a [university exercise](https://github.com/lfl06/spring-exercise-16) with a product name and basic CRUD. Validation, search, paging, the extra fields and the tests were added afterwards.
