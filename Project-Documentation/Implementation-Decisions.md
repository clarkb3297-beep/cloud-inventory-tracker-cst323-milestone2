# Milestone 2 implementation notes

## Agreed application scope
Cloud Inventory Tracker manages product records for a small business. The local build supports authenticated access, listing inventory, viewing a record, creating, editing, and deleting records. Validation rejects missing names and categories, negative or out-of-range quantities, invalid prices, and overlong text. Successful writes display a status message.

## Architecture
The N-layer design separates Spring MVC controllers, ItemService business operations, ItemRepository data access, and the Item JPA model. Thymeleaf renders pages, Bootstrap styles the interface, and MySQL stores inventory records. Constructor injection connects the layers. Exception handling covers missing records; Spring Security protects all routes and CSRF protects POST forms.

## Technical decisions
- Java 17 bytecode target; Spring Boot 3.5.7.
- Spring MVC, Thymeleaf, Spring Data JPA/Hibernate, Jakarta Bean Validation, Spring Security, SLF4J/Logback.
- MySQL 8.4; schema in database/schema.sql; Hibernate validates rather than auto-creating or dropping production tables.
- Bootstrap 5.3.8 CSS is bundled locally.
- Maven Wrapper and Git support reproducible builds and collaboration.
- Microsoft Azure remains the planned provider from Milestone 1; this milestone focuses on local execution. Cloud services will be finalized for the cloud milestone.

## Local setup
1. Install JDK 17 or 21 and MySQL 8.4.
2. Run database/schema.sql as an administrator. Create a separate app database user with SELECT, INSERT, UPDATE, and DELETE on cloud_inventory.* only.
3. Set DB_URL to jdbc:mysql://localhost:3306/cloud_inventory, and set DB_USERNAME and DB_PASSWORD. Set APP_USERNAME and a strong APP_PASSWORD for application login. Do not commit either password.
4. In Windows PowerShell, run .\mvnw.cmd clean package; then java -jar target\inventory-tracker-1.0.0.jar.
5. Open http://127.0.0.1:8080/login, sign in, and test the inventory pages. Stop with Ctrl+C.

## Data design
The items table has an auto-increment BIGINT primary key, required name and category, bounded nonnegative quantity, nonnegative DECIMAL(10,2) unit price, and optional description. The complete DDL is in application-code/inventory-tracker/database/schema.sql. The create form does not accept a client-submitted ID.

## Links that must be completed
Shared Git remote URL: TO ADD after the team chooses or creates the shared repository.
Screencast URL: TO ADD after Brandon records and uploads the 5-8-minute walkthrough.
Local app URL while running: http://127.0.0.1:8080/login
