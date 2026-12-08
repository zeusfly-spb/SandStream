
@echo off
chcp 65001 >nul
title SandStream — Build and Install

echo.
echo ==========================================
echo       SANDSTREAM BUILD AND INSTALL
echo ==========================================
echo.

:: Пути к инструментам
set "PROJECT_DIR=C:\Users\t2\AndroidStudioProjects\SandStream"
set "JAVA_HOME=D:\Program Files\Android\Android Studio\jbr"
set "ADB=%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe"
set "APK=%PROJECT_DIR%\app\build\outputs\apk\debug\app-debug.apk"

:: Настройка Java
set "PATH=%JAVA_HOME%\bin;%PATH%"

:: Проверка Java
if not exist "%JAVA_HOME%\bin\java.exe" (
    echo [ERROR] Java not found!
    pause
    exit /b 1
)

:: Проверка ADB
if not exist "%ADB%" (
    echo [ERROR] ADB not found!
    pause
    exit /b 1
)

:: Переход в проект
cd /d "%PROJECT_DIR%"
if errorlevel 1 (
    echo [ERROR] Project directory not found!
    pause
    exit /b 1
)

:: Сборка приложения
echo [1/3] Building APK...
call gradlew.bat :app:assembleDebug

if errorlevel 1 (
    echo.
    echo [ERROR] Build failed!
    pause
    exit /b 1
)

:: Проверка APK
if not exist "%APK%" (
    echo [ERROR] APK file not found!
    pause
    exit /b 1
)

:: Проверка телефона
echo.
echo [2/3] Checking Android device...
"%ADB%" get-state >nul 2>&1

if errorlevel 1 (
    echo [ERROR] Device not found!
    echo Connect your phone and enable USB debugging.
    pause
    exit /b 1
)

:: Установка приложения
echo.
echo [3/3] Installing SandStream...
"%ADB%" install -r "%APK%"

if errorlevel 1 (
    echo.
    echo [ERROR] Installation failed!
    pause
    exit /b 1
)

echo.
echo ==========================================
echo       SUCCESS! SANDSTREAM INSTALLED
echo ==========================================
echo.

pause
