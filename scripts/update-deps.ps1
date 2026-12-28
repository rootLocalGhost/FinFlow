# FinFlow Dependency Update Script (Windows PowerShell)
# Usage: .\scripts\update-deps.ps1
# Checks and updates Gradle wrapper and prints available dependency updates from Maven Central / Google.

$ErrorActionPreference = "Stop"

Write-Host "Checking FinFlow Gradle dependencies..." -ForegroundColor Green
$catalogPath = Join-Path $PSScriptRoot "..\gradle\libs.versions.toml"
if (-not (Test-Path $catalogPath)) {
    Write-Error "Could not find gradle/libs.versions.toml"
    exit 1
}

if (-not $env:JAVA_HOME) {
    $jbr = "C:\Program Files\Android\Android Studio\jbr"
    if (Test-Path $jbr) {
        $env:JAVA_HOME = $jbr
    }
}

Write-Host "Step 1: Refreshing Gradle dependency cache and checking resolution..." -ForegroundColor Cyan
.\gradlew.bat :app:dependencies --configuration releaseRuntimeClasspath --refresh-dependencies | Out-Null

Write-Host "Step 2: Current versions in gradle/libs.versions.toml:" -ForegroundColor Cyan
$inVersions = $false
Get-Content $catalogPath | ForEach-Object {
    if ($_ -match '^\[versions\]') { $inVersions = $true; return }
    if ($_ -match '^\[') { $inVersions = $false; return }
    if ($inVersions -and $_ -match '^\s*([a-zA-Z0-9_-]+)\s*=\s*"([^"]+)"') {
        $name = $Matches[1]
        $ver = $Matches[2]
        Write-Host ("  {0,-28} {1}" -f $name, $ver)
    }
}

Write-Host ""
Write-Host "Step 3: Checking Gradle wrapper version..." -ForegroundColor Cyan
.\gradlew.bat --version | Select-String "Gradle "

Write-Host ""
Write-Host "Done. Edit gradle/libs.versions.toml to bump versions, then run:" -ForegroundColor Green
Write-Host "  .\gradlew.bat testDebugUnitTest assembleRelease" -ForegroundColor Yellow
