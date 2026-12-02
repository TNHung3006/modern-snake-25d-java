@echo off
setlocal enabledelayedexpansion

pushd "%~dp0.."
set "ROOT_DIR=%CD%"
set "OUT_DIR=%ROOT_DIR%\out\test"

set "JAVAC_CMD=javac"
set "JAVA_CMD=java"
if defined JAVA_HOME (
    if exist "%JAVA_HOME%\bin\javac.exe" (
        set "JAVAC_CMD=%JAVA_HOME%\bin\javac.exe"
        set "JAVA_CMD=%JAVA_HOME%\bin\java.exe"
    )
) else if exist "C:\Program Files\Java\jdk-24\bin\javac.exe" (
    set "JAVAC_CMD=C:\Program Files\Java\jdk-24\bin\javac.exe"
    set "JAVA_CMD=C:\Program Files\Java\jdk-24\bin\java.exe"
)

if exist "%OUT_DIR%" rmdir /s /q "%OUT_DIR%"
if not exist "%ROOT_DIR%\out" mkdir "%ROOT_DIR%\out"
if not exist "%OUT_DIR%" mkdir "%OUT_DIR%"

set "SOURCES_FILE=%OUT_DIR%\sources.txt"
type nul > "%SOURCES_FILE%"
if exist "%ROOT_DIR%\src" (
    for /r "%ROOT_DIR%\src" %%f in (*.java) do (
        set "LINE=%%f"
        set "LINE=!LINE:\=/!"
        echo "!LINE!">> "%SOURCES_FILE%"
    )
)
if exist "%ROOT_DIR%\test" (
    for /r "%ROOT_DIR%\test" %%f in (*.java) do (
        set "LINE=%%f"
        set "LINE=!LINE:\=/!"
        echo "!LINE!">> "%SOURCES_FILE%"
    )
)

"%JAVAC_CMD%" -encoding UTF-8 -d "%OUT_DIR%" @"%SOURCES_FILE%"
if errorlevel 1 (
    echo [ERROR] Test compilation failed.
    popd
    exit /b 1
)

"%JAVA_CMD%" -cp "%OUT_DIR%" com.snake25d.TestRunner
set "EXIT_CODE=%errorlevel%"
popd
exit /b %EXIT_CODE%
