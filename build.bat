@echo off
cd /d "%~dp0"

rem Start from an empty folder, so files deleted from the project do not end up in the JAR.
if exist bin rmdir /S /Q bin

echo Compiling Java files...
javac -d bin --module-path "C:\Program Files\Java\javafx-sdk-25.0.2\lib" --add-modules javafx.controls,javafx.fxml -sourcepath . src\view\TalabiaApp.java
if errorlevel 1 goto failed

echo Copying assets to bin...
xcopy /E /I /Y assets bin\assets
if errorlevel 1 goto failed

rem The Java installer puts java and javac on the PATH, but not the jar tool.
rem This runs the same tool through java, so it works on every computer.
echo Creating JAR file...
java -m jdk.jartool/sun.tools.jar.Main cfm Talabia.jar MANIFEST.MF -C bin src -C bin assets
if errorlevel 1 goto failed

echo Done! JAR file created: Talabia.jar
echo.
echo To play, run launchGame.bat
exit /b 0

:failed
echo.
echo BUILD FAILED. Talabia.jar was not updated, so launchGame.bat would start an older version.
pause
exit /b 1
