# Azure Container Registry image build

The application can build and push an immutable image through Maven Jib without Docker Desktop. Before building, authenticate to an authorized Azure Container Registry identity and set these variables in the current PowerShell session:

- `ACR_IMAGE`: full registry/image:unique-tag reference
- `ACR_USERNAME`: authorized registry username
- `ACR_PASSWORD`: short-lived or least-privilege registry credential

From the application repository root, run:

```powershell
.\build-push-azure.ps1
```

The script checks that all three variables are present and avoids echoing their values. Do not store credentials in a file, source control, report, or screencast. Prefer a short-lived token or scoped identity supported by the existing ACR configuration. Confirm Azure subscription cost status before updating any billable resources.
