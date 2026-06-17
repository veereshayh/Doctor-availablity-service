$ErrorActionPreference = "Stop"

Write-Host "Starting local Redis container on port 6379..."

docker rm -f doctor-availability-redis 2>$null | Out-Null
docker run -d --name doctor-availability-redis -p 6379:6379 redis:7-alpine | Out-Null

Write-Host "Redis container started: doctor-availability-redis"
Write-Host "Connection: localhost:6379"

