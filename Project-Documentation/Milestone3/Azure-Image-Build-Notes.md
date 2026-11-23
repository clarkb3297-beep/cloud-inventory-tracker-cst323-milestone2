# Azure Container Registry image build

This PowerShell script builds and pushes using Maven Jib without Docker Desktop. First authenticate to an authorized Azure Container Registry identity and set these variables in the current PowerShell session:

- `ACR_IMAGE`: full registry/image:unique-tag reference
- `ACR_USERNAME`: authorized registry username
- `ACR_PASSWORD`: short-lived or least-privilege registry credential

Then run `.\build-push-azure.ps1` from the application repository root. The script refuses to run if any variable is missing and does not echo the values. Do not store these credentials in a file, source control, report, or screencast. Prefer a short-lived token or scoped identity supported by the existing ACR configuration.
