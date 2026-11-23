# Milestone 3 screencast playbook

Target length: about 6 minutes 30 seconds (within the required 5–8 minutes).

## Fill these in after Alexis sends verified deployment evidence

- Cloud app URL: `<VERIFIED_HTTPS_URL>`
- Azure resource group: `<VERIFIED_RESOURCE_GROUP>`
- Azure Container App name: `<VERIFIED_CONTAINER_APP>`
- Region: `<VERIFIED_REGION>`
- Healthy revision: `<VERIFIED_HEALTHY_REVISION>`
- Immutable image tag: `<VERIFIED_IMAGE_TAG>`

Do not record until the URL, revision, login, MySQL connection, CRUD, and persistence have been verified. Use the demo login privately; never show or say the password, database URL, access token, subscription ID, or secret values. Keep Azure portal pages to the minimum needed and avoid opening secret settings.

## Before recording (not part of the timed screencast)

1. Open the deployed app URL in a clean browser window. Sign in before the recording if the login credential must remain off camera; begin the recorded app portion on the inventory page.
2. Prepare one disposable test product and a clear description, e.g., `Screencast Demo Item`, category `Accessories`, quantity `7`, unit price `12.50`. Check that no item with that name already exists.
3. Open the project repository at the `milestone3-azure-prep` branch in the IDE or editor.
4. Open a PowerShell terminal in `Application\inventory-tracker` (or the equivalent project root in the cloned repository).
5. Confirm Alexis supplied the verified deployment facts above. Keep a short text note off-screen if needed.
6. Close browser tabs and terminals that could expose unrelated personal information or credentials. Start Streamlabs/Loom capture and confirm microphone and screen capture.

## 0:00–0:30 | Introduction and project goal

**Show:** A title slide or the project README title, then the deployed inventory page.

**Say:** “Hello, this is my Milestone 3 walkthrough of the Cloud Inventory Tracker. The project is a Spring Boot inventory application for a small business. I’ll show the application structure, the database and deployment design, and then demonstrate the deployed Azure application and its inventory features.”

**Do/type:** No commands. Show the verified app URL in the browser address bar briefly, without exposing credentials.

## 0:30–1:05 | Architecture and deployment status

**Show:** The Azure architecture diagram in `Project-Documentation\Milestone3\Azure-Architecture.mmd` rendered in Mermaid preview, or the diagram image if available. Then show the Azure resource overview without opening secrets.

**Say:** “The deployment separates the web application from its inventory database. Azure Container Apps hosts the Spring Boot container, Azure Container Registry stores the versioned image, and Azure Database for MySQL stores inventory records. The application connects to the database using protected settings. This deployment uses region `<VERIFIED_REGION>` and healthy revision `<VERIFIED_HEALTHY_REVISION>`.”

**Do/type (PowerShell, optional if terminal is already open):**

```powershell
$RG = "<VERIFIED_RESOURCE_GROUP>"
$APP = "<VERIFIED_CONTAINER_APP>"
az containerapp show --name $APP --resource-group $RG --query "{name:name,location:location,state:properties.provisioningState,revision:properties.latestRevisionName}" --output table
```

Show only the output fields requested by the query. Do not run commands that print secret values.

## 1:05–2:35 | Code walkthrough

**Show:** Open each file in the editor. Keep the editor zoom large enough to read.

1. `src\main\java\com\gcu\inventory\Item.java`
2. `src\main\java\com\gcu\inventory\ItemController.java`
3. `src\main\java\com\gcu\inventory\ItemService.java`
4. `src\main\java\com\gcu\inventory\ItemRepository.java`
5. `src\main\java\com\gcu\inventory\SecurityConfig.java`

**Say:** “The Item class defines the fields stored for each product, including its name, category, quantity, price, and description. The controller receives browser requests. It delegates inventory work to the service layer, and the repository uses Spring Data JPA to read and write records in MySQL. Keeping those responsibilities in separate layers makes the application easier to maintain. SecurityConfig protects the inventory routes and configures form sign-in and password encoding.”

**Do/type:** Scroll to one representative method in each file; avoid reading every line. Do not open or reveal live credential settings.

## 2:35–3:05 | Database design and container setup

**Show:** `database\schema.sql`, then `Dockerfile`, then the non-secret part of `src\main\resources\application.properties` if it contains no credentials.

**Say:** “The schema creates the inventory database and items table with required fields and quantity and price constraints. The Dockerfile packages the application for the cloud runtime. Runtime database and application credentials are supplied through protected Azure settings, not committed in the source code.”

**Do/type:** Point to the table columns and constraints; do not show a populated secret file or secret values.

## 3:05–5:45 | Demonstrate the deployed application

**Show:** Browser at `<VERIFIED_HTTPS_URL>` with the inventory list. Keep the test item disposable.

**Say:** “I’m now demonstrating the deployed application. The inventory list is the starting point for viewing and managing product records.”

**Do:**

1. **Read/detail:** Open an existing item and show its details; return to the list.
2. **Create:** Select Add Item. Enter `Screencast Demo Item`, `Accessories`, quantity `7`, unit price `12.50`, and a short description. Save it. Show the success message and new list entry.
3. **Persistence:** Refresh the browser and show that the new item remains. Open its detail page.
4. **Update:** Edit its quantity to `8`; save and show the updated value.
5. **Validation:** Open Add Item and briefly submit a blank required field. Show the validation feedback, then return without saving an invalid item.
6. **Delete:** Return to the demo item, choose delete, confirm, and show that it no longer appears.

**Say while demonstrating:** “The application supports create, read, update, and delete operations. The required-field validation prevents incomplete records, and refreshing after the create confirms that the data persisted in the cloud database. I’ve removed the temporary demonstration item so it does not remain in the inventory.”

## 5:45–6:20 | Confirm cloud revision and close

**Show:** The Azure Container App overview or a terminal query for the active revision, then the application page one last time.

**Do/type (optional):**

```powershell
az containerapp revision list --name $APP --resource-group $RG --query "[].{revision:name,active:properties.active,health:properties.healthState}" --output table
```

**Say:** “The deployed app is running on the verified Azure revision shown here. I tested sign-in, product details, create, update, delete, validation, and persistence against the deployed application. This concludes the Milestone 3 Cloud Inventory Tracker walkthrough. Thank you.”

## After recording

- Watch the recording once and confirm the URL, output, voice, and test steps are legible.
- Confirm the disposable item was deleted.
- Upload the recording and put its share URL in the Design Report.
- Update all placeholders and report claims to match the deployment Alexis actually verified.
- Save screenshots of the healthy revision, app, successful CRUD, persistence, and validation in the evidence folder. Mask any account identifiers not required by the assignment.
