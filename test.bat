@echo off
setlocal
cd /d "%~dp0"
set JUNIT=lib\junit-platform-console-standalone-1.14.5.jar

if not exist lib mkdir lib
if not exist %JUNIT% (
    echo Downloading JUnit...
    curl -fsSL -o %JUNIT% https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.14.5/junit-platform-console-standalone-1.14.5.jar || exit /b 1
)

echo Compiling the game rules and tests...
if exist test-bin rmdir /S /Q test-bin
javac -d test-bin -cp %JUNIT% -sourcepath . test\src\model\*.java test\src\model\piece\*.java test\src\model\computer\*.java test\src\controller\*.java || exit /b 1

java -jar %JUNIT% execute --class-path test-bin --scan-class-path
