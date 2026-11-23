# Cloud Inventory Tracker

A Spring Boot/MySQL inventory management application for local and Azure Container Apps deployment. It supports authenticated access, inventory list, details, create, edit, and delete workflows.

## Stack
Java 17 target, Spring Boot 3.5.7, Spring MVC, Thymeleaf, Spring Data JPA, MySQL 8.4, Jakarta Bean Validation, Spring Security, SLF4J/Logback, Bootstrap 5.3.8 CSS, and Maven Wrapper.

## Run locally
1. Install JDK 17 or 21 and MySQL 8.4.
2. Run database/schema.sql as a MySQL administrator. Create a separate app database user with SELECT, INSERT, UPDATE, and DELETE on cloud_inventory.* only.
3. Set DB_URL to jdbc:mysql://localhost:3306/cloud_inventory and set DB_USERNAME and DB_PASSWORD. Set APP_USERNAME and APP_PASSWORD for the application login. Use strong private values and do not add passwords to source code or Git.
4. In Windows PowerShell, run .\mvnw.cmd clean package. Then start with java -jar target\inventory-tracker-1.0.0.jar.
5. Open http://127.0.0.1:8080/login and sign in with the application credentials. Stop the server with Ctrl+C.

The application binds to loopback by default for local use. In a container, configure `SERVER_ADDRESS=0.0.0.0` and the platform-provided `PORT`. It validates the database schema at startup and does not create or drop production tables.

## Azure container image
The Maven Jib plugin builds and pushes an image without requiring a local Docker daemon. Set `ACR_IMAGE`, `ACR_USERNAME`, and `ACR_PASSWORD` in the current PowerShell session using an authorized Azure Container Registry identity, then run `.\build-push-azure.ps1`. The script checks only that these variables are present and does not print their values. Use a unique immutable image tag for each deployment. Configure `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `APP_USERNAME`, and `APP_PASSWORD` through Azure Container Apps secrets or protected environment settings; never place their values in Git.

## Architecture
Browser and Thymeleaf views -> ItemController -> ItemService -> ItemRepository -> MySQL items table. SecurityConfig protects routes with form login, BCrypt password encoding, and CSRF protection. Validation constraints are defined on Item and reflected in the DDL.

## Project contents
- database/schema.sql: database and table DDL
- src/main/java/com/gcu/inventory: model, controller, service, repository, security, and app bootstrap
- src/main/resources/templates: inventory pages
- docs: ER, sitemap, UI, and UML diagrams
- src/test: integration test source

Shared Git repository: https://github.com/clarkb3297-beep/cloud-inventory-tracker-cst323-milestone2

Add the verified cloud URL and screencast URL to the Milestone 3 design report after deployment and recording are complete.
