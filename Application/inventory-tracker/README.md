# Cloud Inventory Tracker - Milestone 2

A locally runnable Spring Boot/MySQL inventory management application. This build supports authenticated access, inventory list, details, create, edit, and delete workflows.

## Stack
Java 17 target, Spring Boot 3.5.7, Spring MVC, Thymeleaf, Spring Data JPA, MySQL 8.4, Jakarta Bean Validation, Spring Security, SLF4J/Logback, Bootstrap 5.3.8 CSS, and Maven Wrapper.

## Run locally
1. Install JDK 17 or 21 and MySQL 8.4.
2. Run database/schema.sql as a MySQL administrator. Create a separate app database user with SELECT, INSERT, UPDATE, and DELETE on cloud_inventory.* only.
3. Set DB_URL to jdbc:mysql://localhost:3306/cloud_inventory and set DB_USERNAME and DB_PASSWORD. Set APP_USERNAME and APP_PASSWORD for the application login. Use strong private values and do not add passwords to source code or Git.
4. In Windows PowerShell, run .\mvnw.cmd clean package. Then start with java -jar target\inventory-tracker-1.0.0.jar.
5. Open http://127.0.0.1:8080/login and sign in with the application credentials. Stop the server with Ctrl+C.

The application binds to loopback by default. It validates the database schema at startup and does not create or drop production tables. Cloud deployment, HTTPS, provider-side secret management, and availability controls belong to later milestones.

## Architecture
Browser and Thymeleaf views -> ItemController -> ItemService -> ItemRepository -> MySQL items table. SecurityConfig protects routes with form login, BCrypt password encoding, and CSRF protection. Validation constraints are defined on Item and reflected in the DDL.

## Project contents
- database/schema.sql: database and table DDL
- src/main/java/com/gcu/inventory: model, controller, service, repository, security, and app bootstrap
- src/main/resources/templates: inventory pages
- docs: ER, sitemap, UI, and UML diagrams
- src/test: integration test source

The shared Git repository URL and final screencast URL must be added to the design report after the team creates and uploads them.
