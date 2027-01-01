@echo off
setlocal
cd /d "%~dp0"
set "JAVAC=javac"
set "JAVA=java"
if defined JAVA_HOME (
  set "JAVAC=%JAVA_HOME%\bin\javac.exe"
  set "JAVA=%JAVA_HOME%\bin\java.exe"
)
set "OUT=%TEMP%\pera-camera-tests-%RANDOM%"
mkdir "%OUT%" || exit /b 1
"%JAVAC%" -d "%OUT%" src\main\java\com\perafone\calls\CameraAvi.java src\main\java\com\perafone\calls\CameraAudio.java src\main\java\com\perafone\calls\CameraAudioPlayback.java src\main\java\com\perafone\calls\CameraShareRules.java tests\CameraAviTest.java tests\CameraAudioShareTest.java
if errorlevel 1 goto failed
"%JAVA%" -cp "%OUT%" CameraAviTest "%OUT%\silent.avi"
if errorlevel 1 goto failed
"%JAVA%" -cp "%OUT%" CameraAudioShareTest "%OUT%\audio.avi"
if errorlevel 1 goto failed
echo All standalone camera checks passed. Test media: %OUT%
exit /b 0
:failed
echo Test failed. Check that JAVA_HOME points to JDK 21.
exit /b 1
