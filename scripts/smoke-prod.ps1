$ErrorActionPreference = "Stop"

Set-Location (Split-Path $PSScriptRoot -Parent)

function Wait-PortOpen([int]$port, [int]$timeoutMs = 60000) {
  $sw = [Diagnostics.Stopwatch]::StartNew()
  while ($sw.ElapsedMilliseconds -lt $timeoutMs) {
    $client = New-Object System.Net.Sockets.TcpClient
    try {
      $iar = $client.BeginConnect('127.0.0.1', $port, $null, $null)
      if ($iar.AsyncWaitHandle.WaitOne(500) -and $client.Connected) {
        $client.EndConnect($iar) | Out-Null
        return $true
      }
    } catch {
      # ignore
    } finally {
      try { $client.Close() } catch {}
    }
    Start-Sleep -Milliseconds 300
  }
  return $false
}

# Trust local self-signed cert for this smoke only.
try {
  [System.Net.ServicePointManager]::ServerCertificateValidationCallback = { $true }
  # Force TLS 1.2 for older Windows PowerShell defaults.
  [System.Net.ServicePointManager]::SecurityProtocol = [System.Net.SecurityProtocolType]::Tls12
} catch {
  # ignore
}

$repo = Join-Path $env:TEMP ("m2repo-prod-smoke-" + [DateTime]::Now.ToString("yyyyMMddHHmmss"))
New-Item -ItemType Directory -Force -Path $repo | Out-Null

$env:SPRING_PROFILES_ACTIVE = "prod"
if (-not $env:DB_URL) { $env:DB_URL = "jdbc:mysql://localhost:3306/doctoravailabilityservice" }
if (-not $env:DB_USERNAME) { $env:DB_USERNAME = "root" }
if (-not $env:DB_PASSWORD) { $env:DB_PASSWORD = "root123" }
if (-not $env:JWT_SECRET) { $env:JWT_SECRET = "LOCAL_DEV_ONLY_CHANGE_ME_SUPER_LONG_RANDOM_SECRET_1234567890" }

if (-not $env:ADMIN_BOOTSTRAP_ENABLED) { $env:ADMIN_BOOTSTRAP_ENABLED = "true" }
if (-not $env:ADMIN_BOOTSTRAP_USERNAME) { $env:ADMIN_BOOTSTRAP_USERNAME = "admin" }
if (-not $env:ADMIN_BOOTSTRAP_PASSWORD) { $env:ADMIN_BOOTSTRAP_PASSWORD = "CHANGE_ME_STRONG" }

if (-not $env:SSL_KEYSTORE_PATH) { $env:SSL_KEYSTORE_PATH = (Resolve-Path .\certs\server.p12).Path }
if (-not $env:SSL_KEYSTORE_PASSWORD) { $env:SSL_KEYSTORE_PASSWORD = "changeit" }
if (-not $env:SSL_KEY_ALIAS) { $env:SSL_KEY_ALIAS = "server" }

$baseUrl = "https://localhost:8080"
$managementUrl = "https://localhost:9090"

Write-Host "Starting app (prod) ..."
$job = Start-Job -ScriptBlock {
  param($repo)
  Set-Location $using:PWD
  .\mvnw.cmd -s .\.maven-settings-empty.xml -U "-Dmaven.repo.local=$repo" spring-boot:run
} -ArgumentList $repo

try {
  if (-not (Wait-PortOpen -port 8080 -timeoutMs 90000)) { throw "App did not open port 8080 in time." }
  if (-not (Wait-PortOpen -port 9090 -timeoutMs 90000)) { throw "App did not open port 9090 in time." }

  $sess = New-Object Microsoft.PowerShell.Commands.WebRequestSession

  Write-Host "Checking actuator health (no auth) ..."
  $health = Invoke-WebRequest -Uri "$managementUrl/actuator/health" -Method GET -WebSession $sess -UseBasicParsing
  Write-Host ("health status = {0}" -f $health.StatusCode)

  Write-Host "Logging in as admin ..."
  $loginBody = @{
    username = $env:ADMIN_BOOTSTRAP_USERNAME
    password = $env:ADMIN_BOOTSTRAP_PASSWORD
  } | ConvertTo-Json
  $login = Invoke-WebRequest -Uri "$baseUrl/auth/login" -Method POST -WebSession $sess -ContentType "application/json" -Body $loginBody -UseBasicParsing
  Write-Host ("login status = {0}" -f $login.StatusCode)

  Write-Host "Checking actuator prometheus (admin auth) ..."
  $prom = Invoke-WebRequest -Uri "$managementUrl/actuator/prometheus" -Method GET -WebSession $sess -UseBasicParsing
  Write-Host ("prometheus status = {0}" -f $prom.StatusCode)
} finally {
  Write-Host "Stopping app ..."
  try { Stop-Job $job -Force | Out-Null } catch {}
  try { Receive-Job $job -ErrorAction SilentlyContinue | Out-Null } catch {}
  try { Remove-Job $job -Force | Out-Null } catch {}
}
