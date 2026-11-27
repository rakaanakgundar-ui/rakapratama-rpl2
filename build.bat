@echo off
setlocal
cd /d "%~dp0"

set "MVN=mvn.cmd"
where mvn.cmd >nul 2>nul
if errorlevel 1 (
    if exist "%USERPROFILE%\maven\apache-maven-3.9.6\bin\mvn.cmd" (
        set "MVN=%USERPROFILE%\maven\apache-maven-3.9.6\bin\mvn.cmd"
    ) else if exist "%~dp0mvnw.cmd" (
        set "MVN=%~dp0mvnw.cmd"
    ) else (
        echo [GAGAL] Maven tidak ditemukan.
        echo Install Maven 3.9+ dan pastikan perintah "mvn" ada di PATH,
        echo atau jalankan lewat NetBeans / IntelliJ.
        pause
        exit /b 1
    )
)

echo ============================================================
echo  Build Kaboy Garage
echo ============================================================
call "%MVN%" -B clean package -DskipTests
if errorlevel 1 (
    echo.
    echo [GAGAL] Build gagal.
    pause
    exit /b 1
)

echo.
echo ============================================================
echo  Menjalankan aplikasi (Swing + web http://localhost:8080)
echo ============================================================
call "%MVN%" spring-boot:run
endlocal
