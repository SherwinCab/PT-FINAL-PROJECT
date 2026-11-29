@echo off
REM Mamang Sorbetero - compile and run. Requires the JDK (javac) installed and in PATH.
cd /d "%~dp0"
where javac >nul 2>nul
if errorlevel 1 (
    echo javac was not found. Install a JDK ^(for example Temurin / Oracle JDK 11 or newer^) first.
    pause
    exit /b 1
)
echo Compiling ...
javac -encoding UTF-8 DiskScheduler.java MamangSorbeteroGUI.java
if errorlevel 1 (
    echo Compile FAILED. See the error above.
    pause
    exit /b 1
)
echo Starting Mamang Sorbetero ...
java MamangSorbeteroGUI