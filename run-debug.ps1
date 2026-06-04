# Nạp biến môi trường từ file .env
if (Test-Path .env) {
    Get-Content .env | ForEach-Object {
        if ($_ -match '^(.*?)=(.*)$') {
            $name = $matches[1]
            $value = $matches[2]
            [System.Environment]::SetEnvironmentVariable($name, $value, 'Process')
        }
    }
}

# Cấu hình Java 17
$env:JAVA_HOME = 'C:\Java\jdk-17.0.18+8'
$env:Path = "$env:JAVA_HOME\bin;" + $env:Path

Write-Host "===========================" -ForegroundColor Cyan
Write-Host "Starting App in DEBUG Mode..." -ForegroundColor Yellow
Write-Host "Ứng dụng đang đợi VS Code attach vào port 5005." -ForegroundColor Yellow
Write-Host "Vào phần Run and Debug trên VS Code -> Chọn 'Attach Debug (Port 5005)' -> Nhấn Play." -ForegroundColor Green
Write-Host "===========================" -ForegroundColor Cyan

./gradlew bootRun --debug-jvm
