# PowerShell script to download external jar dependencies for the Smart Inventory Management System.

$libDir = Join-Path $PSScriptRoot "lib"

# Create lib directory if it doesn't exist
if (!(Test-Path $libDir)) {
    New-Item -ItemType Directory -Path $libDir | Out-Null
    Write-Host "Created lib directory at: $libDir"
}

# Dependency list
$dependencies = @(
    @{
        Name = "mysql-connector-j-8.0.33.jar"
        Url  = "https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.0.33/mysql-connector-j-8.0.33.jar"
    },
    @{
        Name = "zxing-core-3.5.3.jar"
        Url  = "https://repo1.maven.org/maven2/com/google/zxing/core/3.5.3/core-3.5.3.jar"
    },
    @{
        Name = "zxing-javase-3.5.3.jar"
        Url  = "https://repo1.maven.org/maven2/com/google/zxing/javase/3.5.3/javase-3.5.3.jar"
    }
)

foreach ($dep in $dependencies) {
    $targetPath = Join-Path $libDir $dep.Name
    if (Test-Path $targetPath) {
        Write-Host "Library already exists: $($dep.Name)"
    } else {
        Write-Host "Downloading $($dep.Name) from $($dep.Url)..."
        try {
            Invoke-WebRequest -Uri $dep.Url -OutFile $targetPath -UseBasicParsing
            Write-Host "Successfully downloaded $($dep.Name)"
        } catch {
            Write-Error "Failed to download $($dep.Name): $_"
        }
    }
}

Write-Host "All downloads complete!"
