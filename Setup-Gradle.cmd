@echo off
setlocal
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0gradle\prepare-gradle.ps1"
if errorlevel 1 (
  echo.
  echo Setup Gradle gagal. Baca pesan error di atas, lalu coba lagi.
  pause
  exit /b 1
)
echo.
echo Gradle Wrapper TelFind siap. Sekarang buka folder ini di Android Studio.
pause
