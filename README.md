# Spring Boot Employee CRUD API

A hands-on learning project for building a CRUD REST API with Java 17, Spring Boot, PostgreSQL, Spring Data JPA, and Liquibase. I tried integrating Liquibase practically by defining a database changelog and having the application execute it against PostgreSQL at startup.

## Requirements

- JDK 17 or later
- Maven
- A running PostgreSQL server

## Run locally

1. Create a PostgreSQL database named `employee_db`.
2. Set the database password in your environment. The URL and username have local defaults and can also be overridden:

   ```powershell
   $env:DB_URL = "jdbc:postgresql://localhost:5432/employee_db"
   $env:DB_USERNAME = "postgres"
   $env:DB_PASSWORD = "your-postgres-password"
   ```

3. Start the application in that same terminal:

   ```powershell
   mvn spring-boot:run
   ```

Liquibase runs the changelog configured in `src/main/resources/application.properties` and creates the `employee` table from `src/main/resources/db/changelog/changes/001-create-employee-table.yaml`. Hibernate is configured to validate the schema rather than create or update it. Database credentials are read from environment variables instead of being stored in the repository.

## Employee API

Base URL: `http://localhost:8080/api/employees`

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/employees` | Create an employee |
| `GET` | `/api/employees` | List all employees |
| `GET` | `/api/employees/{id}` | Get an employee by ID |
| `PUT` | `/api/employees/{id}` | Update an employee |
| `DELETE` | `/api/employees/{id}` | Delete an employee |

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
