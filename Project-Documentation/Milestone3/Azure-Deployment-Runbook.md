# Azure deployment runbook — Milestone 3

## Scope

Deploy the Milestone 2 Cloud Inventory Tracker as the third build to the approved Azure provider. Prefer the existing Activity 3 demo resource group and services if the current configuration remains healthy and appropriate. This avoids creating duplicate billable resources. Re-verify all resources before reuse.

## Application configuration

The application reads configuration from environment variables. Keep values in Azure Container Apps secrets or protected app settings; never place real passwords in source, Git commits, screenshots, reports, or the screencast.

| Setting | Use |
|---|---|
| `DB_URL` | JDBC URL for the Azure MySQL `cloud_inventory` database with TLS required |
| `DB_USERNAME` | Least-privilege application database user |
| `DB_PASSWORD` | Stored only as an Azure secret |
| `APP_USERNAME` | Application login name |
| `APP_PASSWORD` | Strong application login secret, stored only as an Azure secret |
| `SERVER_ADDRESS` | `0.0.0.0` inside the container |
| `PORT` | Container Apps assigned port, normally 8080 |

The app uses `spring.jpa.hibernate.ddl-auto=validate`; apply the checked-in `database/schema.sql` before deployment. Confirm the schema version and database connection string without recording its secret components.

## Safe deployment sequence

1. Sign in to the authorized Azure subscription and confirm it is enabled. Check current credit and Cost Analysis.
2. Inspect the existing resource group, Container App, registry, MySQL server, region, running state, networking, image tag, secrets names (values hidden), and any active charges.
3. Compare the deployed configuration with this repository's application settings and schema. Use the existing database only if the schema and credentials are appropriate for the shared project; do not expose or reuse secrets in Git.
4. Build a uniquely tagged container image from the shared repository using Java 17 and the project's Dockerfile/Maven wrapper. Push the image to the existing registry using an authenticated method. Do not print credentials in command history or logs.
5. Update the existing Container App to the new immutable image tag and set any changed configuration through protected secret settings.
6. Wait for the new revision to become healthy. Verify the `/login` page and authenticated inventory workflows. Create a disposable test record, confirm it persists after refresh, edit it, and delete it.
7. Capture evidence only after successful verification. Mask usernames or account details if they are not required; never show passwords, tokens, populated secret values, or a full database URL.
8. Update the Milestone 3 report with the verified deployment URL, region, services, image/tag, database design, cloud decisions, risks, and actual testing results.
9. Review costs after the demo. Stop or delete unneeded billable resources only after preserving required evidence and confirming the team no longer needs the live environment.

## Verification record template

- Verification date/time:
- Azure subscription status (do not record subscription ID):
- Resource group:
- Container App and region:
- Healthy revision and immutable image tag:
- Public HTTPS URL:
- MySQL server/database verified:
- Login verified:
- Create/read/update/delete verified:
- Evidence filenames:
- Cost review / cleanup decision:
- Known limitations:
