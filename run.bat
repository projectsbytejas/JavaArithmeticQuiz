@echo off
rem Compiles the game into the "out" folder and starts it.
rem Usage: double-click run.bat, or type run.bat in Command Prompt (Windows).
cd /d "%~dp0"
if not exist out mkdir out
javac -d out src\*.java
if errorlevel 1 (
    echo Compilation failed. Check the error messages above.
    pause
    exit /b 1
)
java -cp out Main
pause
