# PowerShell script to download dependencies and run the project without Maven
# This script downloads required JAR files and compiles/runs the project

Write-Host "🚀 AI Summary Generator - Setup and Run Script" -ForegroundColor Green
Write-Host ""

# Check if Java is installed
$javaVersion = java -version 2>&1
if ($LASTEXITCODE -ne 0) {
    Write-Host "❌ Java is not installed or not in PATH!" -ForegroundColor Red
    Write-Host "Please install Java 11 or higher from: https://www.oracle.com/java/technologies/downloads/" -ForegroundColor Yellow
    exit 1
}

Write-Host "✅ Java found" -ForegroundColor Green

# Create lib directory for dependencies
if (-not (Test-Path "lib")) {
    New-Item -ItemType Directory -Path "lib" | Out-Null
    Write-Host "📁 Created lib directory" -ForegroundColor Green
}

# Create target directory for compiled classes
if (-not (Test-Path "target\classes")) {
    New-Item -ItemType Directory -Path "target\classes" -Force | Out-Null
    Write-Host "📁 Created target/classes directory" -ForegroundColor Green
}

# Download dependencies if not already present
Write-Host ""
Write-Host "📦 Checking dependencies..." -ForegroundColor Cyan

$dependencies = @(
    @{
        Name = "okhttp"
        Version = "4.9.3"
        URL = "https://repo1.maven.org/maven2/com/squareup/okhttp3/okhttp/4.9.3/okhttp-4.9.3.jar"
        File = "lib\okhttp-4.9.3.jar"
    },
    @{
        Name = "gson"
        Version = "2.9.0"
        URL = "https://repo1.maven.org/maven2/com/google/code/gson/gson/2.9.0/gson-2.9.0.jar"
        File = "lib\gson-2.9.0.jar"
    },
    @{
        Name = "json"
        Version = "20220320"
        URL = "https://repo1.maven.org/maven2/org/json/json/20220320/json-20220320.jar"
        File = "lib\json-20220320.jar"
    },
    @{
        Name = "kotlin-stdlib"
        Version = "1.6.20"
        URL = "https://repo1.maven.org/maven2/org/jetbrains/kotlin/kotlin-stdlib/1.6.20/kotlin-stdlib-1.6.20.jar"
        File = "lib\kotlin-stdlib-1.6.20.jar"
    },
    @{
        Name = "okio"
        Version = "3.0.0"
        URL = "https://repo1.maven.org/maven2/com/squareup/okio/okio/3.0.0/okio-3.0.0.jar"
        File = "lib\okio-3.0.0.jar"
    }
)

$allDownloaded = $true
foreach ($dep in $dependencies) {
    if (-not (Test-Path $dep.File)) {
        Write-Host "  Downloading $($dep.Name)..." -ForegroundColor Yellow
        try {
            Invoke-WebRequest -Uri $dep.URL -OutFile $dep.File -ErrorAction Stop
            Write-Host "    ✅ Downloaded $($dep.Name)" -ForegroundColor Green
        } catch {
            Write-Host "    ❌ Failed to download $($dep.Name): $_" -ForegroundColor Red
            $allDownloaded = $false
        }
    } else {
        Write-Host "  ✅ $($dep.Name) already exists" -ForegroundColor Green
    }
}

if (-not $allDownloaded) {
    Write-Host ""
    Write-Host "⚠️  Some dependencies failed to download. Continuing anyway..." -ForegroundColor Yellow
}

# Compile Java files
Write-Host ""
Write-Host "🔨 Compiling Java files..." -ForegroundColor Cyan

$classpath = "lib\*"
$sourceFiles = "src\main\java\com\nice\pathways\*.java"
$outputDir = "target\classes"

try {
    javac -cp $classpath -d $outputDir $sourceFiles
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✅ Compilation successful!" -ForegroundColor Green
    } else {
        Write-Host "❌ Compilation failed!" -ForegroundColor Red
        exit 1
    }
} catch {
    Write-Host "❌ Compilation error: $_" -ForegroundColor Red
    exit 1
}

# Run the application
Write-Host ""
Write-Host "🚀 Running AI Summary Generator..." -ForegroundColor Cyan
Write-Host ""

$runClasspath = "$classpath;$outputDir"
java -cp $runClasspath com.nice.pathways.MainApp

if ($LASTEXITCODE -ne 0) {
    Write-Host ""
    Write-Host "❌ Application failed to run!" -ForegroundColor Red
    exit 1
} else {
    Write-Host ""
    Write-Host "✨ Done!" -ForegroundColor Green
}

