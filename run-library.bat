@echo off
cd /d "%~dp0"

if not exist out mkdir out

pushd src
javac -d ..\out com\library\app\Main.java com\library\app\LibraryApplication.java com\library\exception\*.java com\library\model\*.java com\library\repo\*.java com\library\service\*.java com\library\ui\*.java
set "compileResult=%errorlevel%"
popd

if not "%compileResult%"=="0" (
    echo.
    echo Compilation failed.
    pause
    exit /b %compileResult%
)

java -cp out com.library.app.Main
pause