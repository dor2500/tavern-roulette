<#
.SYNOPSIS
    Captures Compose UI / device screenshots from a connected Android emulator or device into /screenshots.
#>
param(
    [string]$OutputDir = "$PSScriptRoot\..\screenshots"
)

New-Item -ItemType Directory -Force -Path $OutputDir | Out-Null

Write-Host "Building & installing debug APK..."
& "$PSScriptRoot\..\gradlew.bat" installDebug
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

Write-Host "Launching Tavern Roulette..."
adb shell am start -n "com.tavernroulette.app.debug/com.tavernroulette.app.MainActivity"
Start-Sleep -Seconds 3

$timestamp = Get-Date -Format "yyyyMMdd_HHmmss"
$target = Join-Path $OutputDir "preview_$timestamp.png"
adb exec-out screencap -p > $target
Write-Host "Saved screenshot to $target"
