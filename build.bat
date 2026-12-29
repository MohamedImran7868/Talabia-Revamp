@echo off
echo Compiling Java files...
javac -d bin --module-path "C:\Program Files\Java\javafx-sdk-25.0.2\lib" --add-modules javafx.controls,javafx.fxml -sourcepath . src\view\TalabiaApp.java
if errorlevel 1 (
    echo Compile failed. The JAR file was not updated.
    exit /b 1
)

echo Copying assets to bin...
xcopy /E /I /Y assets bin\assets

echo Creating JAR file...
jar cfm Talabia.jar MANIFEST.MF -C bin .
if errorlevel 1 exit /b 1

echo Done! JAR file created: Talabia.jar
echo.
echo To run the JAR:
echo java --module-path "C:\Program Files\Java\javafx-sdk-25.0.2\lib" --add-modules javafx.controls,javafx.fxml -jar Talabia.jar
