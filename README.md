# Book Catalog API

A REST API for managing a book catalog, built with Spring Boot. Supports full CRUD operations, filtering by author or title, request validation, and proper HTTP status codes.

## Tech Stack

- Java 21
- Spring Boot 4.2 (Spring Web MVC, Spring Data JPA, Bean Validation)
- H2 in-memory database
- Maven

## Getting Started

### Prerequisites

- Java 21+
- Maven (or use the included Maven wrapper: `./mvnw`)

### Run

```bash
./mvnw spring-boot:run
```

The API starts on `http://localhost:8080`.

The H2 console is available at `http://localhost:8080/h2-console` with:

- JDBC URL: `jdbc:h2:mem:bookdb`
- Username: `sa`
- Password: (empty)

> Note: the database is in-memory, so all data is lost when the app restarts.

## Endpoints

Base path: `/api/books`

| Method | Path | Description | Success | Error |
|---|---|---|---|---|
| GET | `/api/books` | List all books. Optional `author` or `title` query param to filter | 200 | — |
| GET | `/api/books/{id}` | Get a single book | 200 | 404 |
| POST | `/api/books` | Create a book | 201 | 400 |
| PUT | `/api/books/{id}` | Update a book | 200 | 400, 404 |
| DELETE | `/api/books/{id}` | Delete a book | 204 | 404 |

### Book fields

| Field | Type | Rules |
|---|---|---|
| `id` | Long | Server-generated |
| `title` | String | Required, max 200 chars |
| `author` | String | Required, max 100 chars |
| `isbn` | String | Optional, max 20 chars |
| `publishedYear` | Integer | Optional, must be positive |

## Examples

### Create a book

```bash
curl -i -X POST http://localhost:8080/api/books \
  -H "Content-Type: application/json" \
  -d '{"title":"Clean Code","author":"Robert Martin","isbn":"978-0132350884","publishedYear":2008}'
```

Response: `201 Created`

```json
{"title":"Clean Code","author":"Robert Martin","isbn":"978-0132350884","publishedYear":2008,"id":1}
```

### List all books

```bash
curl http://localhost:8080/api/books
```

### Filter by author

```bash
curl "http://localhost:8080/api/books?author=Robert%20Martin"
```

### Filter by title (partial match, case-insensitive)

```bash
curl "http://localhost:8080/api/books?title=clean"
```

### Get one book

```bash
curl -i http://localhost:8080/api/books/1
```

### Update a book

```bash
curl -i -X PUT http://localhost:8080/api/books/1 \
  -H "Content-Type: application/json" \
  -d '{"title":"Clean Code (2nd ed)","author":"Robert Martin","isbn":"978-0132350884","publishedYear":2008}'
```

### Delete a book

```bash
curl -i -X DELETE http://localhost:8080/api/books/1
```

### Request a book that doesn't exist

```bash
curl -i http://localhost:8080/api/books/9999
```

Response: `404 Not Found` with body `Book not found with id: 9999`

### Validation failure

```bash
curl -i -X POST http://localhost:8080/api/books \
  -H "Content-Type: application/json" \
  -d '{"author":"Someone","publishedYear":2020}'
```

Response: `400 Bad Request` (title is required)

## Error Handling

This project uses a **local** `@ExceptionHandler` inside `BookController` to map `BookNotFoundException` to a `404` response with a plain-text body.

Validation failures return Spring Boot's default `400` error shape.

## Project Structure

```
src/main/java/com/hero/book_catalog/
├── BookCatalogApplication.java     # Entry point
├── model/
│   └── Book.java                   # JPA entity + validation rules
├── repository/
│   └── BookRepository.java         # Spring Data JPA repository with derived queries
├── service/
│   ├── BookNotFoundException.java
│   └── BookService.java            # Business logic, CRUD, not-found handling
└── controller/
    └── BookController.java         # REST endpoints + local exception handler
```

## Notes

- Data is stored in an in-memory H2 database and does not persist across restarts.
- Duplicate ISBNs are currently allowed.
- No authentication or pagination yet.

## Possible Improvements

- Global error handling with `@RestControllerAdvice` and structured JSON error responses
- DTO layer to separate API models from JPA entities
- Pagination and sorting (`Pageable`)
- Unique ISBN constraint returning `409 Conflict`
- Automated tests (`@WebMvcTest`, `@DataJpaTest`)
- Switch to a persistent database (e.g. PostgreSQL)
- API documentation with Swagger / OpenAPI


---

