# PowerShell script to run the Smart Inventory Management System.

param(
    [string]$MainClass = "com.inventory.main.TestRunner"
)

$buildDir = Join-Path $PSScriptRoot "build"
if (!(Test-Path $buildDir)) {
    Write-Error "Build directory does not exist! Please run compile.ps1 first."
    exit 1
}

Write-Host "Running $MainClass..."
$cp = "build;lib/*"
java -cp $cp $MainClass
