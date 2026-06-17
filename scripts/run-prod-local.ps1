$ErrorActionPreference = "Stop"

Set-Location (Split-Path $PSScriptRoot -Parent)

# Use a clean, writable Maven repo to avoid global %USERPROFILE%\.m2 permission/proxy issues.
$repo = Join-Path $env:TEMP ("m2repo-prod-" + [DateTime]::Now.ToString("yyyyMMddHHmmss"))
New-Item -ItemType Directory -Force -Path $repo | Out-Null
$buildDir = Join-Path $PWD "target-prod-run"
New-Item -ItemType Directory -Force -Path $buildDir | Out-Null

# ---- Required env vars for prod profile ----
$env:SPRING_PROFILES_ACTIVE = "prod"

# MySQL (example local values; change as needed)
if (-not $env:DB_URL) { $env:DB_URL = "jdbc:mysql://localhost:3306/doctoravailabilityservice" }
if (-not $env:DB_USERNAME) { $env:DB_USERNAME = "root" }
if (-not $env:DB_PASSWORD) { $env:DB_PASSWORD = "root123" }

# JWT secret (must be long in real prod; this is only for local smoke tests)
if (-not $env:JWT_SECRET) { $env:JWT_SECRET = "LOCAL_DEV_ONLY_CHANGE_ME_SUPER_LONG_RANDOM_SECRET_1234567890" }

# One-time admin bootstrap. Set ADMIN_BOOTSTRAP_ENABLED=true only for the first start.
if (-not $env:ADMIN_BOOTSTRAP_ENABLED) { $env:ADMIN_BOOTSTRAP_ENABLED = "true" }
if (-not $env:ADMIN_BOOTSTRAP_USERNAME) { $env:ADMIN_BOOTSTRAP_USERNAME = "admin" }
if (-not $env:ADMIN_BOOTSTRAP_PASSWORD) { $env:ADMIN_BOOTSTRAP_PASSWORD = "CHANGE_ME_STRONG" }

# HTTPS keystore (self-signed). Default path points to repo cert.
if (-not $env:SSL_KEYSTORE_PATH) { $env:SSL_KEYSTORE_PATH = (Resolve-Path .\certs\server.p12).Path }
if (-not $env:SSL_KEYSTORE_PASSWORD) { $env:SSL_KEYSTORE_PASSWORD = "changeit" }
if (-not $env:SSL_KEY_ALIAS) { $env:SSL_KEY_ALIAS = "server" }

Write-Host "Running with:"
$port = $env:PORT
if (-not $port) { $port = "8080" }
Write-Host ("  baseUrl        = https://localhost:{0}" -f $port)
Write-Host "  managementUrl  = https://localhost:9090"
Write-Host "  maven.repo.local = $repo"
Write-Host "  build.directory  = $buildDir"
Write-Host ""

.\mvnw.cmd -s .\.maven-settings-empty.xml -U "-Dmaven.repo.local=$repo" "-Dmaven.test.skip=true" spring-boot:run
