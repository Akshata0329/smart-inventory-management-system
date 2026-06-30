# PowerShell script to compile all Java files in the Smart Inventory Management System.

$buildDir = Join-Path $PSScriptRoot "build"
if (!(Test-Path $buildDir)) {
    New-Item -ItemType Directory -Path $buildDir | Out-Null
    Write-Host "Created build directory."
}

# Find all Java files recursively
$javaFiles = Get-ChildItem -Path (Join-Path $PSScriptRoot "src") -Filter *.java -Recurse | ForEach-Object { $_.FullName }

if ($javaFiles.Count -eq 0) {
    Write-Error "No Java source files found in src/ folder!"
    exit 1
}

Write-Host "Compiling $($javaFiles.Count) Java file(s)..."

# Compile with classpath including all jars in lib/
$cp = "lib/*;src"
javac -cp $cp -d $buildDir $javaFiles

if ($LASTEXITCODE -eq 0) {
    Write-Host "Compilation successful!" -ForegroundColor Green
} else {
    Write-Error "Compilation failed with exit code $LASTEXITCODE"
}
