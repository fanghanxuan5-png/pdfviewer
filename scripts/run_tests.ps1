# Test runner script for domain unit tests
$ErrorActionPreference = "Stop"
$rootDir = Split-Path -Parent $PSScriptRoot
$junitJar = Join-Path $rootDir "junit-platform-console-standalone.jar"
$testClassesDir = Join-Path $rootDir "build\test-classes"
$testReportsDir = Join-Path $rootDir "build\test-reports"

New-Item -ItemType Directory -Force -Path $testClassesDir | Out-Null

$srcFiles = (Get-ChildItem -Path `
    "$rootDir\app\src\main\java\com\example\pdfviewer\core", `
    "$rootDir\app\src\main\java\com\example\pdfviewer\model", `
    "$rootDir\app\src\main\java\com\example\pdfviewer\repository", `
    "$rootDir\app\src\test\java\com\example\pdfviewer" `
    -Filter "*.java").FullName

Write-Host "Compiling test and domain classes..." -ForegroundColor Cyan
javac -encoding UTF-8 -cp $junitJar -d $testClassesDir $srcFiles

Write-Host "Executing JUnit test suite..." -ForegroundColor Cyan
java -jar $junitJar --class-path $testClassesDir --scan-class-path --reports-dir=$testReportsDir
