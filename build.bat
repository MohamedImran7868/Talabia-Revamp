@echo off
echo Compiling Java files...
javac -d bin --module-path "C:\Program Files\Java\javafx-sdk-25.0.2\lib" --add-modules javafx.controls,javafx.fxml -sourcepath src src\view\TalabiaApp.java

echo Creating JAR file...
cd bin
jar cfm ..\Talabia.jar ..\MANIFEST.MF .

echo Copying assets to bin...
xcopy /E /I /Y ..\assets assets

echo Done! JAR file created: Talabia.jar
echo.
echo To run the JAR:
echo java --module-path "C:\Program Files\Java\javafx-sdk-25.0.2\lib" --add-modules javafx.controls,javafx.fxml -jar Talabia.jar
