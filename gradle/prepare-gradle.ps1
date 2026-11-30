$ErrorActionPreference = 'Stop'
$GradleVersion = '9.5.0'
$ProjectRoot = Split-Path -Parent $PSScriptRoot
$BootstrapRoot = Join-Path $env:LOCALAPPDATA 'TelFindBuildTools'
$GradleHome = Join-Path $BootstrapRoot "gradle-$GradleVersion"
$ZipPath = Join-Path $BootstrapRoot "gradle-$GradleVersion-bin.zip"
$GradleBat = Join-Path $GradleHome 'bin\gradle.bat'

New-Item -ItemType Directory -Force -Path $BootstrapRoot | Out-Null

if (-not (Test-Path $GradleBat)) {
    Write-Host "Mengunduh Gradle $GradleVersion dari server resmi Gradle..." -ForegroundColor Cyan
    $Url = "https://services.gradle.org/distributions/gradle-$GradleVersion-bin.zip"
    Invoke-WebRequest -Uri $Url -OutFile $ZipPath -UseBasicParsing
    Write-Host 'Mengekstrak Gradle...' -ForegroundColor Cyan
    Expand-Archive -Path $ZipPath -DestinationPath $BootstrapRoot -Force
    Remove-Item $ZipPath -Force -ErrorAction SilentlyContinue
}

if (-not (Test-Path $GradleBat)) {
    throw "Gradle tidak ditemukan setelah ekstraksi: $GradleBat"
}

$TempProject = Join-Path $env:TEMP "telfind-wrapper-$GradleVersion"
if (Test-Path $TempProject) { Remove-Item $TempProject -Recurse -Force }
New-Item -ItemType Directory -Force -Path (Join-Path $TempProject 'gradle\wrapper') | Out-Null
[System.IO.File]::WriteAllText((Join-Path $TempProject 'settings.gradle'), "rootProject.name = 'TelFindWrapperBootstrap'", [System.Text.UTF8Encoding]::new($false))
[System.IO.File]::WriteAllText((Join-Path $TempProject 'build.gradle'), '// Temporary project used only to generate the official Gradle Wrapper.', [System.Text.UTF8Encoding]::new($false))

Write-Host 'Membuat Gradle Wrapper resmi untuk proyek TelFind...' -ForegroundColor Cyan
& $GradleBat -p $TempProject wrapper --gradle-version $GradleVersion --distribution-type bin
if ($LASTEXITCODE -ne 0) { throw 'Gradle gagal membuat Wrapper.' }

$WrapperDir = Join-Path $TempProject 'gradle\wrapper'
$TargetWrapperDir = Join-Path $ProjectRoot 'gradle\wrapper'
Copy-Item (Join-Path $WrapperDir 'gradle-wrapper.jar') $TargetWrapperDir -Force
Copy-Item (Join-Path $WrapperDir 'gradle-wrapper.properties') $TargetWrapperDir -Force
Copy-Item (Join-Path $TempProject 'gradlew.bat') $ProjectRoot -Force
Copy-Item (Join-Path $TempProject 'gradlew') $ProjectRoot -Force

Write-Host ''
Write-Host 'Selesai. Gradle Wrapper telah dibuat.' -ForegroundColor Green
Write-Host 'Project: ' $ProjectRoot
Write-Host 'Gradle:  ' $GradleVersion
Write-Host 'JDK:     Android Studio Embedded JDK (Java 25 kompatibel dengan Gradle 9.5).' 
Write-Host ''
