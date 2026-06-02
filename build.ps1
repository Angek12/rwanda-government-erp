# Rwanda Government ERP - Build Script
$env:JAVA_HOME = "C:\Program Files\JetBrains\IntelliJ IDEA 2024.3.2.1\jbr"
$mvn = "C:\Program Files\JetBrains\IntelliJ IDEA 2024.3.2.1\plugins\maven\lib\maven3\bin\mvn.cmd"

Write-Host "Building with Java 21 (IntelliJ JDK)..." -ForegroundColor Cyan
& $mvn clean package -DskipTests
if ($LASTEXITCODE -eq 0) {
    Write-Host "`nBuild successful! JAR: target\erp-1.0.0.jar" -ForegroundColor Green
    Write-Host "Run: java -jar target\erp-1.0.0.jar" -ForegroundColor Green
} else {
    Write-Host "`nBuild failed." -ForegroundColor Red
}
