# ─── Nạp biến môi trường từ .env ─────────────────────────────────────────────
if (Test-Path .env) {
    Get-Content .env | ForEach-Object {
        if ($_ -match '^([^#][^=]*)=(.*)$') {
            [System.Environment]::SetEnvironmentVariable($matches[1].Trim(), $matches[2].Trim(), 'Process')
        }
    }
    Write-Host "Loaded .env"
}

# ─── Hàm kiểm tra phiên bản Java (cần >= 17) ─────────────────────────────────
function Get-JavaMajorVersion($javaHome) {
    $javaExe = "$javaHome\bin\java.exe"
    if (-not (Test-Path $javaExe)) { return 0 }
    try {
        $ver = & $javaExe -version 2>&1 | Select-String 'version "(\d+)'
        if ($ver -match '"(\d+)') { return [int]$matches[1] }
    } catch {}
    return 0
}

# ─── Tự phát hiện JAVA_HOME >= 17 ────────────────────────────────────────────

# Nếu JAVA_HOME đã được đặt và hợp lệ, dùng luôn
$currentVersion = if ($env:JAVA_HOME) { Get-JavaMajorVersion $env:JAVA_HOME } else { 0 }
if ($currentVersion -ge 17) {
    Write-Host "Java $currentVersion detected: $env:JAVA_HOME"
}
else {
    $detected = $null

    # 1. Quét các thư mục cài đặt phổ biến, ưu tiên JDK 17+
    $searchRoots = @(
        "$env:ProgramFiles\Java",
        "$env:ProgramFiles\Eclipse Adoptium",
        "$env:ProgramFiles\Microsoft",
        "$env:ProgramFiles\Amazon Corretto",
        "$env:ProgramFiles\Zulu",
        "$env:ProgramFiles\BellSoft",
        "C:\Java",
        "C:\jdk",
        "$env:LOCALAPPDATA\Programs\Eclipse Adoptium"
    )

    foreach ($root in $searchRoots) {
        if (-not (Test-Path $root)) { continue }
        $dirs = Get-ChildItem $root -Directory -ErrorAction SilentlyContinue |
                Where-Object { Test-Path "$($_.FullName)\bin\java.exe" }
        foreach ($dir in $dirs) {
            $v = Get-JavaMajorVersion $dir.FullName
            if ($v -ge 17) {
                $detected = $dir.FullName
                Write-Host "Java $v found: $detected"
                break
            }
        }
        if ($detected) { break }
    }

    # 2. Thử JAVA_HOME từ registry (Windows installer thường ghi vào đây)
    if (-not $detected) {
        $regPaths = @(
            'HKLM:\SOFTWARE\JavaSoft\JDK',
            'HKLM:\SOFTWARE\Eclipse Adoptium\JDK',
            'HKLM:\SOFTWARE\Microsoft\JDK'
        )
        foreach ($reg in $regPaths) {
            if (-not (Test-Path $reg)) { continue }
            $versions = Get-ChildItem $reg -ErrorAction SilentlyContinue |
                        Where-Object { $_.PSChildName -match '^(\d+)' -and [int]$matches[1] -ge 17 } |
                        Sort-Object PSChildName -Descending
            foreach ($ver in $versions) {
                $home = (Get-ItemProperty $ver.PSPath -ErrorAction SilentlyContinue).JavaHome
                if ($home -and (Test-Path "$home\bin\java.exe")) {
                    $detected = $home
                    Write-Host "Java found via registry: $detected"
                    break
                }
            }
            if ($detected) { break }
        }
    }

    if (-not $detected) {
        Write-Error "JDK 17+ not found. Install JDK 17 or higher, then set JAVA_HOME."
        Write-Host "Download: https://adoptium.net/"
        exit 1
    }

    $env:JAVA_HOME = $detected
}

$env:Path = "$env:JAVA_HOME\bin;$env:Path"

# Confirm
$jv = & java -version 2>&1 | Select-String 'version'
Write-Host "Using: $jv`n"

# ─── Chạy Spring Boot ─────────────────────────────────────────────────────────
Write-Host "Starting backend at http://localhost:8080/api`n"
.\gradlew.bat bootRun
