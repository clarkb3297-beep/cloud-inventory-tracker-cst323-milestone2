# Cloud Inventory Tracker — Milestone 5 Final Build

A locally runnable Spring Boot/MySQL inventory management application. This Milestone 5 package includes authenticated inventory listing, details, creation, editing, deletion, input validation, database persistence, Javadoc documentation, and refreshed design diagrams.

## Technology

Java 17, Spring Boot 3.5.7, Spring MVC, Thymeleaf, Spring Data JPA, MySQL 8.4, Jakarta Bean Validation, Spring Security, SLF4J/Logback, Bootstrap 5.3.8 CSS, and Maven Wrapper.

## Run locally

1. Install JDK 17 or 21 and MySQL 8.4.
2. Run `database/schema.sql` as a database administrator. Create a separate application user with `SELECT`, `INSERT`, `UPDATE`, and `DELETE` permissions on `cloud_inventory.*` only.
3. Set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `APP_USERNAME`, and `APP_PASSWORD` in the local environment. Use strong private values and never commit credentials.
4. In Windows PowerShell, run `./mvnw.cmd clean package`, then start `java -jar target/inventory-tracker-1.0.0.jar`.
5. Visit `http://127.0.0.1:8080/login` and sign in with the local application credentials.

## Architecture

Browser and Thymeleaf views → `ItemController` → `ItemService` → `ItemRepository` → MySQL `items` table. `SecurityConfig` protects routes and configures form login and password encoding. `OperationLoggingAspect` records application operations without logging credentials. `InventoryTests` covers application flows.

## Diagrams

The `docs` directory contains the Milestone 5 ER diagram, sitemap, UI wireframes, UML class diagram (PNG), and Mermaid class diagram source. The UML includes the logging aspect and integration test class.

## Repository and automation status

Canonical repository: https://github.com/clarkb3297-beep/cloud-inventory-tracker-cst323-milestone2

The Milestone 5 review branch is [milestone5-final](https://github.com/clarkb3297-beep/cloud-inventory-tracker-cst323-milestone2/tree/milestone5-final). It is pushed for review but is not merged into `main`. The Milestone 4 Maven workflow pull request [#1](https://github.com/clarkb3297-beep/cloud-inventory-tracker-cst323-milestone2/pull/1) remains open. Its [GitHub Actions run](https://github.com/clarkb3297-beep/cloud-inventory-tracker-cst323-milestone2/actions/runs/46293488561) succeeded on `milestone4-devops-ci`; that confirms the workflow check for that branch, not the Milestone 5 source.

## Cloud and presentation status

Azure deployment remains pending and unverified; no Azure application URL is claimed. The local URL above is for local use only. The final project-presentation screencast URL will be added after recording. Earlier milestone recordings are not the final project presentation.

## Build and documentation status

Alexis reports that Maven compilation, packaging, automated tests, and Javadoc generation succeeded. The separate documentation ZIP contains the application and test Javadocs. These results are reported from the project handoff and were not independently rerun during this review.
