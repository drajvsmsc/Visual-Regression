@echo off
echo =========================================
echo Visual Regression Test Execution Script
echo =========================================

REM Check if Maven is installed
where mvn >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo Error: Maven is not installed. Please install Maven first.
    echo Visit: https://maven.apache.org/install.html
    exit /b 1
)

REM Check Java version
echo Checking Java version...
java -version

REM Clean previous build and reports
echo Cleaning previous build artifacts...
mvn clean

REM Create necessary directories
echo Creating required directories...
mkdir reports\visual-actual 2>nul
mkdir reports\visual-diff 2>nul
mkdir src\test\resources\visual-baselines 2>nul

REM Compile the project
echo Compiling the project...
mvn compile

if %ERRORLEVEL% NEQ 0 (
    echo Compilation failed. Please check the errors above.
    exit /b 1
)

REM Run the tests
echo =========================================
echo Running Visual Regression Tests...
echo =========================================

REM For Chrome (default):
mvn test -Pchrome

REM For Firefox:
REM mvn test -Pfirefox

REM For Edge:
REM mvn test -Pedge

if %ERRORLEVEL% EQU 0 (
    echo =========================================
    echo Tests completed successfully!
    echo =========================================
    echo.
    echo Test Reports available at:
    echo   - HTML Report: reports\TestReport_*.html
    echo   - Baseline Images: src\test\resources\visual-baselines\
    echo   - Actual Screenshots: reports\visual-actual\
    echo   - Diff Images if any: reports\visual-diff\
) else (
    echo =========================================
    echo Tests failed. Check the reports for details.
    echo =========================================
)

echo.
echo Test execution completed at: %date% %time%
pause
