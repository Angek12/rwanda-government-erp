# Rwanda Government ERP - Build & Run Script
# Must use IntelliJ JDK 21 because system Java 24 has a Lombok annotation-processor incompatibility

$env:JAVA_HOME = "C:\Program Files\JetBrains\IntelliJ IDEA 2024.3.2.1\jbr"
$mvn = "C:\Program Files\JetBrains\IntelliJ IDEA 2024.3.2.1\plugins\maven\lib\maven3\bin\mvn.cmd"

Write-Host "Using Java: $env:JAVA_HOME" -ForegroundColor Cyan
Write-Host "Make sure PostgreSQL is running and database 'rwanda_erp' exists." -ForegroundColor Yellow
Write-Host "  CREATE DATABASE rwanda_erp;" -ForegroundColor Gray

& $mvn spring-boot:run
