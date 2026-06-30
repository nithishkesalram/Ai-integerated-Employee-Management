param(
    [switch]$Mysql
)

$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
$backend = Join-Path $root "backend"
$frontend = Join-Path $root "frontend"
$profile = if ($Mysql) { "mysql" } else { "default" }

Write-Host "Starting backend with profile: $profile"
$backendArgs = if ($Mysql) { "spring-boot:run -Dspring-boot.run.profiles=mysql" } else { "spring-boot:run" }
Start-Process -FilePath "mvn.cmd" -ArgumentList $backendArgs -WorkingDirectory $backend -WindowStyle Hidden

Write-Host "Starting frontend"
Start-Process -FilePath "npm.cmd" -ArgumentList "run", "dev" -WorkingDirectory $frontend -WindowStyle Hidden

Write-Host "Backend:  http://localhost:8080"
Write-Host "Frontend: http://127.0.0.1:5173"
Write-Host "Swagger:  http://localhost:8080/swagger-ui.html"
