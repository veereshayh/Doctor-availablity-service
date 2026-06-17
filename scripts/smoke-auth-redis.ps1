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
    } finally {
      try { $client.Close() } catch {}
    }
    Start-Sleep -Milliseconds 300
  }
  return $false
}

$repo = Join-Path $env:TEMP ("m2repo-redis-smoke-" + [DateTime]::Now.ToString("yyyyMMddHHmmss"))
New-Item -ItemType Directory -Force -Path $repo | Out-Null
$buildDir = Join-Path $PWD "target-redis-smoke"
New-Item -ItemType Directory -Force -Path $buildDir | Out-Null

$env:SPRING_PROFILES_ACTIVE = "prod"
$env:DB_URL = if ($env:DB_URL) { $env:DB_URL } else { "jdbc:mysql://localhost:3306/doctoravailabilityservice" }
$env:DB_USERNAME = if ($env:DB_USERNAME) { $env:DB_USERNAME } else { "root" }
$env:DB_PASSWORD = if ($env:DB_PASSWORD) { $env:DB_PASSWORD } else { "root123" }
$env:JWT_SECRET = if ($env:JWT_SECRET) { $env:JWT_SECRET } else { "LOCAL_DEV_ONLY_CHANGE_ME_SUPER_LONG_RANDOM_SECRET_1234567890" }
$env:SSL_KEYSTORE_PATH = if ($env:SSL_KEYSTORE_PATH) { $env:SSL_KEYSTORE_PATH } else { (Resolve-Path .\certs\server.p12).Path }
$env:SSL_KEYSTORE_PASSWORD = if ($env:SSL_KEYSTORE_PASSWORD) { $env:SSL_KEYSTORE_PASSWORD } else { "changeit" }
$env:SSL_KEY_ALIAS = if ($env:SSL_KEY_ALIAS) { $env:SSL_KEY_ALIAS } else { "server" }
$env:AUTH_SECURITY_REDIS_ENABLED = "true"
$env:REDIS_HOST = if ($env:REDIS_HOST) { $env:REDIS_HOST } else { "localhost" }
$env:REDIS_PORT = if ($env:REDIS_PORT) { $env:REDIS_PORT } else { "6379" }
$env:ADMIN_BOOTSTRAP_ENABLED = "false"
$env:PORT = "8080"

if (-not (Wait-PortOpen -port ([int]$env:REDIS_PORT) -timeoutMs 3000)) {
  throw "Redis is not reachable on $($env:REDIS_HOST):$($env:REDIS_PORT). Start Redis first."
}

Write-Host "Redis is reachable. Starting prod app with Redis-backed auth protection..."
.\\mvnw.cmd -s .\\.maven-settings-empty.xml -U "-Dmaven.repo.local=$repo" "-Dmaven.test.skip=true" spring-boot:run
