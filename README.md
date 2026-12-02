# Spring Boot Employee CRUD API

A hands-on learning project for building a CRUD REST API with Java 17, Spring Boot, PostgreSQL, Spring Data JPA, and Liquibase. I tried integrating Liquibase practically by defining a database changelog and having the application execute it against PostgreSQL at startup.

## Requirements

- JDK 17 or later
- Maven
- Docker with Docker Compose

## Run locally

1. Set the PostgreSQL password in PowerShell. The username defaults to `postgres`; override it here if needed:

   ```powershell
   $env:DB_USERNAME = "postgres"
   $env:DB_PASSWORD = "your-postgres-password"
   ```

2. Start PostgreSQL with Docker Compose:

   ```powershell
   docker compose up -d
   docker compose ps
   ```

   Compose creates the `employee_db` database and stores PostgreSQL data in the persistent `postgres_data` volume. The application uses `localhost:5432` by default, so no database server installation is needed.

3. Start the application in the same PowerShell window where you set `DB_PASSWORD`:

   ```powershell
   mvn spring-boot:run
   ```

Liquibase runs the changelog configured in `src/main/resources/application.properties` and creates the `employee` table from `src/main/resources/db/changelog/changes/001-create-employee-table.yaml`. Hibernate is configured to validate the schema rather than create or update it. Database credentials are read from environment variables instead of being stored in the repository.

To stop PostgreSQL while keeping its data, run `docker compose down`. To remove the container and its persisted database volume as well, run `docker compose down -v`.

## Employee API

Base URL: `http://localhost:8080/api/employees`

### Explore the API with Swagger UI

After starting the application, open [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html) to explore and try the documented endpoints in your browser. The generated OpenAPI JSON is available at [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs).

Swagger UI documents the CRUD operations, request validation, response schemas, and pagination/sorting parameters. Use the **Try it out** button to send requests to the local application.

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/employees` | Create an employee |
| `GET` | `/api/employees` | List all employees |
| `GET` | `/api/employees/{id}` | Get an employee by ID |
| `PUT` | `/api/employees/{id}` | Update an employee |
| `DELETE` | `/api/employees/{id}` | Delete an employee |

The API uses request and response DTOs, so JPA entities are not exposed. Send only editable employee fields in create/update requests; the API assigns the ID and creation timestamp.

Example request body for `POST` or `PUT`:

```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "department": "Engineering",
  "salary": 50000.00
}
```

The API returns `404 Not Found` when an employee ID does not exist. The email field must be unique in the database.

### Pagination and sorting

`GET /api/employees` is paginated and supports these query parameters:

| Parameter | Default | Description |
|---|---|---|
| `page` | `0` | Zero-based page number |
| `size` | `20` | Number of employees per page (1-100) |
| `sortBy` | `id` | Sort field: `id`, `name`, `email`, `department`, `salary`, or `createdAt` |
| `direction` | `asc` | Sort direction: `asc` or `desc` |
| `department` | — | Optional case-insensitive exact department filter |

For example, `GET /api/employees?page=0&size=10&sortBy=name&direction=asc&department=Engineering` returns employees in the Engineering department:

```json
{
  "content": [
    {
      "id": 1,
      "name": "John Doe",
      "email": "john@example.com",
      "department": "Engineering",
      "salary": 50000.00,
      "createdAt": "2026-12-01T10:30:00"
    }
  ],
  "page": 0,
  "size": 10,
  "totalElements": 1,
  "totalPages": 1,
  "sortBy": "name",
  "direction": "asc"
}
```

Invalid pagination, sorting, or blank department parameters return `400 Bad Request` with an `error` message.

### Request validation

Create and update requests are validated before they reach the service:

- `name` and `email` are required and cannot be blank.
- `email` must be a valid email address.
- `name`, `email`, and `department` must fit their database column lengths.
- `salary` must be zero or greater and have at most 10 integer digits and 2 decimal places.

Invalid requests return `400 Bad Request` with a field-keyed error object:

```json
{
  "error": "Validation failed",
  "fields": {
    "email": "must be a well-formed email address",
    "salary": "must be greater than or equal to 0"
  }
}
```

## Liquibase changes

`src/main/resources/db/changelog/db.changelog-master.yaml` includes these ordered changesets:

1. `001-create-employee-table.yaml` creates the employee table.
2. `002-add-employee-check-constraints.yaml` adds database checks for nonblank names/emails and nonnegative salaries.
3. `003-add-employee-query-indexes.yaml` adds indexes for department and creation-date queries.

Liquibase applies any unapplied changesets at application startup. For future schema changes, add a new changeset under `src/main/resources/db/changelog/changes/` and include it in the master changelog; do not edit changesets that have already been applied. The web-layer validation test can be run with `mvn test`.
