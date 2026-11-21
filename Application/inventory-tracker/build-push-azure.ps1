$ErrorActionPreference = 'Stop'
$required = @('ACR_IMAGE', 'ACR_USERNAME', 'ACR_PASSWORD')
foreach ($name in $required) {
    $value = [Environment]::GetEnvironmentVariable($name)
    if ([string]::IsNullOrWhiteSpace($value)) {
        throw "Required environment variable $name is not set. Set it in this PowerShell session; do not write credentials into this script or source files."
    }
}

& .\mvnw.cmd -B -DskipTests jib:build
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}
