param(
    [ValidateSet("all", "app", "gateway")]
    [string]$Target = "all"
)

# Reload PATH so java/mvn remain available in older terminal sessions.
$env:Path = [Environment]::GetEnvironmentVariable("Path", "Machine") + ";" + [Environment]::GetEnvironmentVariable("Path", "User")

$rootDir = (Resolve-Path "$PSScriptRoot\..\..").Path
$backendDir = Join-Path $rootDir "backend"

$targets = switch ($Target) {
    "app"     { @("app") }
    "gateway" { @("gateway") }
    default   { @("app", "gateway") }
}

Write-Host "Starting SHMS Modular Monolith backend: $($targets -join ', ')" -ForegroundColor Cyan

foreach ($mod in $targets) {
    $jvmArgs = if ($mod -eq "app") { "-Xms256m -Xmx512m" } else { "-Xms192m -Xmx384m" }
    $title = "SHMS - $mod"
    $cmd = "Set-Location '$backendDir'; `$Host.UI.RawUI.WindowTitle = '$title'; .\mvnw.cmd spring-boot:run -pl $mod `"-Dspring-boot.run.jvmArguments=$jvmArgs`""
    Start-Process powershell -ArgumentList "-NoExit", "-Command", $cmd
    Write-Host "  -> Opened window for $mod ($jvmArgs)" -ForegroundColor Green
    Start-Sleep -Milliseconds 600
}

Write-Host "`nTip: Close each window (or press Ctrl+C inside it) to stop it." -ForegroundColor Yellow
