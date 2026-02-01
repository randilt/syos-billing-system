# SYOS Billing System

This project uses Clean Architecture with a JDBC persistence layer backed by MySQL, HikariCP, and Flyway migrations.

## Database Setup

Create a MySQL database named `syos_billing` (or update the connection settings below).

Environment variables (optional):

- `SYOS_DB_URL` (default: `jdbc:mysql://localhost:3306/syos_billing?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`)
- `SYOS_DB_USER` (default: `root`)
- `SYOS_DB_PASSWORD` (default: `root`)

Flyway migrations run automatically on application startup from `src/main/resources/db/migration`.

## Running

Build and run the `com.syos.App` main class from your IDE or Maven. The application will seed initial data via Flyway and demonstrate in-store/online sales and reports.

## Troubleshooting

- Ensure the MySQL instance is reachable and the database exists.
- If credentials differ, set the environment variables above before running.
