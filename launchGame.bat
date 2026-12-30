@echo off
cd /d "%~dp0"

if not exist Talabia.jar (
    echo Talabia.jar was not found. Run build.bat first.
    pause
    exit /b 1
)

java --module-path "C:\Program Files\Java\javafx-sdk-25.0.2\lib" --add-modules javafx.controls,javafx.fxml -jar Talabia.jar
pause
