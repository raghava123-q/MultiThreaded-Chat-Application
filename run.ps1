# run.ps1 - Launcher for systems without Maven installed globally
$ErrorActionPreference = "Stop"

$MavenVersion = "3.9.6"
$MavenDir = Join-Path $PSScriptRoot "maven"
$MavenZip = Join-Path $PSScriptRoot "maven.zip"
$MvnPath = Join-Path $MavenDir "apache-maven-$MavenVersion\bin\mvn.cmd"

if (-not (Test-Path $MvnPath)) {
    Write-Host "Maven not found locally. Downloading Apache Maven $MavenVersion..." -ForegroundColor Cyan
    $Url = "https://archive.apache.org/dist/maven/maven-3/$MavenVersion/binaries/apache-maven-$MavenVersion-bin.zip"
    
    # Download
    Invoke-WebRequest -Uri $Url -OutFile $MavenZip
    
    # Extract
    Write-Host "Extracting Maven..." -ForegroundColor Cyan
    Expand-Archive -Path $MavenZip -DestinationPath $MavenDir -Force
    
    # Cleanup
    Remove-Item -Path $MavenZip -Force
    Write-Host "Maven set up successfully." -ForegroundColor Green
}

# Run Spring Boot App
Write-Host "Starting Spring Boot Chat Web Application..." -ForegroundColor Green
& $MvnPath spring-boot:run
