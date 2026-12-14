@echo off
rem Compiles the game and the self-test, then runs the self-test.
rem Usage: double-click run-tests.bat, or type run-tests.bat in Command Prompt (Windows).
cd /d "%~dp0"
if not exist out mkdir out
javac -d out src\*.java test\*.java
if errorlevel 1 (
    echo Compilation failed. Check the error messages above.
    pause
    exit /b 1
)
java -cp out GameSelfTest
pause
