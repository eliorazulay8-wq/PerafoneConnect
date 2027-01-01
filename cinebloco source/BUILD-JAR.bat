@echo off
setlocal EnableExtensions
title CineBloco - Build JAR

REM Always switch to the folder containing THIS BAT file.
cd /d "%~dp0"
pushd "%~dp0"

set "LOG=%~dp0build-log.txt"
echo ============================================== 
echo       CineBloco 1.20.1 Forge - Build JAR
echo ==============================================
echo.
echo BAT folder: "%~dp0"
echo Current folder: "%CD%"
echo Log file: "%LOG%"
echo.

call :BUILD > "%LOG%" 2>&1
set "RESULT=%ERRORLEVEL%"

type "%LOG%"
echo.
echo ==============================================
if not "%RESULT%"=="0" (
    echo BUILD FAILED - Exit code %RESULT%
    echo The full log is saved beside this BAT:
    echo "%LOG%"
) else (
    echo BUILD SUCCESSFUL!
    echo Check the build\libs folder for the JAR.
    if exist "%~dp0build\libs" explorer "%~dp0build\libs"
)
echo ==============================================
echo.
popd
pause
exit /b %RESULT%

:BUILD
echo Checking project files...
if not exist "%~dp0build.gradle" (
    echo ERROR: build.gradle is missing beside BUILD-JAR.bat.
    echo Expected: "%~dp0build.gradle"
    echo.
    echo Files in the BAT folder:
    dir /b "%~dp0"
    exit /b 1
)

where java
if errorlevel 1 (
    echo ERROR: Java was not found in PATH.
    echo Install 64-bit Java 17 and run this BAT again.
    exit /b 2
)
java -version
echo.

set "GRADLE_VERSION=8.1.1"
set "GRADLE_HOME_LOCAL=%~dp0.gradle-local\gradle-%GRADLE_VERSION%"
set "GRADLE_EXE=%GRADLE_HOME_LOCAL%\bin\gradle.bat"

if not exist "%GRADLE_EXE%" (
    echo Gradle %GRADLE_VERSION% is not installed. Downloading...
    if not exist "%~dp0.gradle-local" mkdir "%~dp0.gradle-local"
    powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; $u='https://services.gradle.org/distributions/gradle-%GRADLE_VERSION%-bin.zip'; $z=Join-Path $env:TEMP 'cinebloco-gradle.zip'; Invoke-WebRequest -Uri $u -OutFile $z; Expand-Archive -LiteralPath $z -DestinationPath '%~dp0.gradle-local' -Force; Remove-Item $z -Force"
    if errorlevel 1 (
        echo ERROR: Could not download or extract Gradle.
        exit /b 3
    )
)

if not exist "%GRADLE_EXE%" (
    echo ERROR: Gradle executable not found: "%GRADLE_EXE%"
    exit /b 4
)

echo Running Gradle clean build...
call "%GRADLE_EXE%" --no-daemon clean build
exit /b %ERRORLEVEL%
