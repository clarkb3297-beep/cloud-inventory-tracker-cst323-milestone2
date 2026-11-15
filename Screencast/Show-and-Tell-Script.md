# Milestone 2 Screencast Show and Tell

**Target length: about 6 minutes 30 seconds** (the project guide requires 5–8 minutes).

This walkthrough demonstrates the local Cloud Inventory Tracker, its code layers, data model, and inventory features. The local demo copy is running with an in-memory H2 database and preloaded sample products, so it is self-contained for recording. The project’s submitted configuration and schema target MySQL 8.4. Be clear about that distinction in the recording.

## Before you record

- The local demo is open at `http://127.0.0.1:8080/login` in Opera GX.
- Demo login: `demo`; password: `DemoOnly-Inventory-2026!` (local demo only).
- The demo database is in memory. Any records created during the recording reset when the demo server stops.
- Have a few disposable sample products available. Do not use real customer or business data.
- Keep private account details and unrelated windows out of view. Do not show a password while signing in.
- Close unrelated windows and notifications; check your microphone and screen resolution.

## Timed narration and screen actions

### 0:00–0:30 | Introduce the project

**Show:** The app title in Opera, starting on the login page.

**Say:** “Hello, I’m Brandon Clark, and this is our CST-323 Milestone 2 walkthrough of the Cloud Inventory Tracker. Alexis Myers and I developed this Spring Boot application for managing small-business inventory. I’ll show how the code is organized and demonstrate the inventory workflows for viewing, creating, editing, and deleting items.”

### 0:30–1:10 | Show the project and technologies

**Show:** Switch to Eclipse. Show the project tree, then `pom.xml` briefly.

**Say:** “The application targets Java 17 and uses Spring Boot 3.5.7, Spring MVC, Thymeleaf, Spring Data JPA, Spring Security, and MySQL 8.4 for its target database. Bootstrap provides the page styling, and the Maven Wrapper helps build the project consistently.”

### 1:10–2:00 | Walk through the application layers

**Show:** Open `ItemController`, `ItemService`, `ItemRepository`, `Item`, and `SecurityConfig`. Move through each briefly rather than scrolling through whole files.

**Say:** “The app separates responsibilities into layers. `ItemController` handles browser routes and form submissions. `ItemService` applies inventory operations. `ItemRepository` uses Spring Data JPA to access the database, and `Item` maps to the items table. Constructor injection connects these components. `SecurityConfig` protects the routes with form login and CSRF protection for state-changing requests.”

### 2:00–2:35 | Show the schema and database configuration

**Show:** Show `database/schema.sql` and the MySQL `application.properties`. Then briefly show the demo profile and `data.sql`.

**Say:** “The project schema defines the `cloud_inventory` database and an `items` table with a generated ID, required name and category, quantity, unit price, and optional description. The submitted application targets MySQL and reads its credentials from environment variables. For this self-contained screencast, I prepared a separate local demo profile using an in-memory H2 database with sample products. This is only the recording setup; it resets when the demo stops.”

### 2:35–3:00 | Sign in and show the inventory list

**Show:** Switch to Opera, sign in without revealing the password, and show the inventory list.

**Say:** “The application requires sign-in before users can access inventory pages. After authentication, the list shows saved products and provides actions to add an item or open an existing record.”

### 3:00–3:35 | View and add an item

**Show:** Open an existing item’s details, return to the list, select Add Item, and enter a disposable sample item.

**Say:** “The details page shows the item’s category, quantity, unit price, and description. I’ll add a sample item now. The form sends the allowed fields through the controller, service, and repository layers.”

### 3:35–4:10 | Demonstrate validation

**Show:** On the add form, leave the name blank and submit. Show the validation message; then enter a valid name and continue.

**Say:** “Validation prevents an item without a name from being saved and displays feedback near the form. The application also validates category, quantity, price, and text lengths. I’ll correct the name so I can continue the demonstration.”

### 4:10–4:50 | Edit and confirm persistence

**Show:** Open the sample item, edit one field, save, return to details, and refresh the page.

**Say:** “Editing updates the existing item rather than creating a second record. After refreshing, the revised value is still present in this demo session’s database.”

### 4:50–5:20 | Delete an item

**Show:** Select Delete, show the browser confirmation, confirm it, and show that the item is gone from the list.

**Say:** “The delete action asks for confirmation before sending the request. After I confirm, the item is removed from the inventory list.”

### 5:20–5:50 | Summarize functional review

**Show:** Show the final item list, then briefly show the report’s test checklist or status section.

**Say:** “Alexis completed the local functional review and reported that all eight planned test cases passed. Her checks covered the database connection, inventory create, view, edit, and delete workflows, rejection of a missing name, and data remaining after an application restart. The separate demo profile I’m using in this recording is temporary and uses H2 for convenience.”

### 5:50–6:30 | Close and identify the next milestone

**Show:** Show the sitemap, ER diagram, or UML class diagram in the report, then return to the app’s inventory page.

**Say:** “The report includes the technical approach, risks, sitemap, user-interface designs, ER diagram and DDL, and UML class diagram. Milestone 2 focuses on the local build. Azure is planned for the later cloud milestone. Thank you for watching.”

## Final recording check

Keep the final clip between 5 and 8 minutes. Add the uploaded screencast URL and shared Git repository URL to the report, then verify both links are accessible to the instructor before submission.
