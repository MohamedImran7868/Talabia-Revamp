@echo off
cd /d "%~dp0"
java --module-path "C:\Program Files\Java\javafx-sdk-25.0.2\lib" --add-modules javafx.controls,javafx.fxml -jar Talabia.jar
pause
