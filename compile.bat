@echo off
if not exist bin mkdir bin
dir /s /b src\*.java > sources.txt
javac -cp "lib\*" -d bin @sources.txt
del sources.txt
if %errorlevel% equ 0 (
    echo Compilation successful! Run run.bat to launch the application.
) else (
    echo Compilation failed. Make sure JDK is installed and mysql-connector-j JAR is in lib\.
)
pause
