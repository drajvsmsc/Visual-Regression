@echo off
REM Pega Blueprint Visual Testing Execution Script for Windows
REM This script provides convenient methods to run Pega Blueprint visual tests

setlocal enabledelayedexpansion

REM Function to print colored output (basic Windows approach)
set "RED=[91m"
set "GREEN=[92m"
set "YELLOW=[93m"
set "BLUE=[94m"
set "NC=[0m"

REM Function to check if Maven is installed
:check_maven
where mvn >nul 2>&1
if %errorlevel% neq 0 (
    echo %RED%ERROR: Maven is not installed or not in PATH%NC%
    exit /b 1
)
goto :eof

REM Function to check if Java is installed
:check_java
where java >nul 2>&1
if %errorlevel% neq 0 (
    echo %RED%ERROR: Java is not installed or not in PATH%NC%
    exit /b 1
)

REM Check Java version
for /f "tokens=3" %%i in ('java -version 2^>^&1 ^| findstr /i "version"') do (
    set JAVA_VERSION=%%i
    set JAVA_VERSION=!JAVA_VERSION:"=!
    set JAVA_VERSION=!JAVA_VERSION:~0,2!
)

if !JAVA_VERSION! lss 17 (
    echo %RED%ERROR: Java 17 or higher is required. Current version: !JAVA_VERSION!%NC%
    exit /b 1
)
goto :eof

REM Function to print header
:print_header
echo.
echo %BLUE%==============================================
echo %~1
echo ==============================================%NC%
echo.
goto :eof

REM Function to run all Pega Blueprint tests
:run_all_tests
call :print_header "Running All Pega Blueprint Visual Tests"
echo %YELLOW%Browser: %BROWSER%
echo Command: mvn clean test -Dtest=PegaBlueprintVisualTests -Dbrowser=%BROWSER%%NC%
echo.

if defined BROWSER (
    mvn clean test -Dtest=PegaBlueprintVisualTests -Dbrowser=%BROWSER%
) else (
    mvn clean test -Dtest=PegaBlueprintVisualTests
)
goto :eof

REM Function to run specific test
:run_specific_test
call :print_header "Running Specific Test: %~1"
echo %YELLOW%Browser: %BROWSER%
echo Command: mvn clean test -Dtest=PegaBlueprintVisualTests#%~1 -Dbrowser=%BROWSER%%NC%
echo.

if defined BROWSER (
    mvn clean test -Dtest=PegaBlueprintVisualTests#%~1 -Dbrowser=%BROWSER%
) else (
    mvn clean test -Dtest=PegaBlueprintVisualTests#%~1
)
goto :eof

REM Function to run tests via TestNG
:run_testng
call :print_header "Running Tests via TestNG Configuration"
echo %YELLOW%Browser: %BROWSER%
echo Command: mvn clean test -DsuiteXmlFile=src/test/resources/testng.xml -Dbrowser=%BROWSER%%NC%
echo.

if defined BROWSER (
    mvn clean test -DsuiteXmlFile=src/test/resources/testng.xml -Dbrowser=%BROWSER%
) else (
    mvn clean test -DsuiteXmlFile=src/test/resources/testng.xml
)
goto :eof

REM Function to run smoke tests
:run_smoke_tests
call :print_header "Running Pega Blueprint Smoke Tests"
echo %YELLOW%Browser: %BROWSER%
echo Command: mvn clean test -Dgroups=pega-smoke -Dbrowser=%BROWSER%%NC%
echo.

if defined BROWSER (
    mvn clean test -Dgroups=pega-smoke -Dbrowser=%BROWSER%
) else (
    mvn clean test -Dgroups=pega-smoke
)
goto :eof

REM Function to clean old test artifacts
:clean_artifacts
call :print_header "Cleaning Old Test Artifacts"

if exist "reports\visual-actual" (
    echo %YELLOW%Cleaning actual screenshots...%NC%
    forfiles /p "reports\visual-actual" /m "*.png" /d -7 /c "cmd /c del @path" 2>nul
)

if exist "reports\visual-diff" (
    echo %YELLOW%Cleaning diff images...%NC%
    forfiles /p "reports\visual-diff" /m "*.png" /d -7 /c "cmd /c del @path" 2>nul
)

if exist "reports" (
    echo %YELLOW%Cleaning old HTML reports...%NC%
    forfiles /p "reports" /m "TestReport_*.html" /d -7 /c "cmd /c del @path" 2>nul
)

echo %GREEN%Cleanup completed!%NC%
goto :eof

REM Function to reset baselines
:reset_baselines
call :print_header "Resetting Visual Baselines"

set /p "CONFIRM=Are you sure you want to delete all Pega Blueprint baseline images? (y/N): "
if /i "!CONFIRM!"=="y" (
    if exist "src\test\resources\visual-baselines" (
        echo %YELLOW%Deleting Pega Blueprint baseline images...%NC%
        del "src\test\resources\visual-baselines\PegaBlueprint_*.png" 2>nul
        echo %GREEN%Baseline images deleted! Run tests to generate new baselines.%NC%
    ) else (
        echo %YELLOW%No baseline directory found.%NC%
    )
) else (
    echo %YELLOW%Operation cancelled.%NC%
)
goto :eof

REM Function to show test results
:show_results
call :print_header "Opening Latest Test Results"

REM Find the latest HTML report (basic approach for Windows)
set "LATEST_REPORT="
for /f "delims=" %%i in ('dir "reports\TestReport_*.html" /b /o-d 2^>nul') do (
    if not defined LATEST_REPORT set "LATEST_REPORT=reports\%%i"
)

if defined LATEST_REPORT (
    if exist "!LATEST_REPORT!" (
        echo %GREEN%Opening: !LATEST_REPORT!%NC%
        start "" "!LATEST_REPORT!"
    ) else (
        echo %RED%Test report file not found.%NC%
    )
) else (
    echo %RED%No test reports found. Run tests first.%NC%
)
goto :eof

REM Function to show help
:show_help
call :print_header "Pega Blueprint Visual Testing Script Help"

echo Usage: %~n0 [OPTION] [BROWSER]
echo.
echo OPTIONS:
echo   all                    Run all Pega Blueprint visual tests
echo   fullpage              Run full page visual test only
echo   popup                 Run build blueprint popup test only
echo   login                 Run login page visual test only
echo   fields                Run login page specific fields test only
echo   advanced              Run advanced visual regression test only
echo   smoke                 Run smoke tests only
echo   testng                Run tests via TestNG configuration
echo   clean                 Clean old test artifacts
echo   reset-baselines       Reset all Pega Blueprint baseline images
echo   results              Open latest test results in browser
echo   help                  Show this help message
echo.
echo BROWSERS:
echo   chrome                Chrome browser (default)
echo   firefox               Firefox browser
echo   edge                  Edge browser
echo.
echo EXAMPLES:
echo   %~n0 all                                    # Run all tests with Chrome
echo   %~n0 all firefox                           # Run all tests with Firefox
echo   %~n0 popup chrome                          # Run popup test with Chrome
echo   %~n0 smoke                                 # Run smoke tests
echo   set BROWSER=edge ^&^& %~n0 fullpage         # Run fullpage test with Edge
echo.
echo ENVIRONMENT VARIABLES:
echo   BROWSER               Set default browser (chrome, firefox, edge)
echo.
goto :eof

REM Main script logic
:main
REM Check prerequisites
call :check_java
if %errorlevel% neq 0 exit /b %errorlevel%

call :check_maven
if %errorlevel% neq 0 exit /b %errorlevel%

REM Set browser from second argument
if not "%~2"=="" set "BROWSER=%~2"
if not defined BROWSER set "BROWSER=chrome"

REM Parse first argument
if "%~1"=="all" (
    call :run_all_tests
) else if "%~1"=="fullpage" (
    call :run_specific_test "testPegaBlueprintFullPageVisual"
) else if "%~1"=="popup" (
    call :run_specific_test "testBuildBlueprintPopupVisual"
) else if "%~1"=="login" (
    call :run_specific_test "testLoginPageFullVisual"
) else if "%~1"=="fields" (
    call :run_specific_test "testLoginPageSpecificFieldsVisual"
) else if "%~1"=="advanced" (
    call :run_specific_test "testPegaBlueprintVisualRegressionWithIgnoredElements"
) else if "%~1"=="smoke" (
    call :run_smoke_tests
) else if "%~1"=="testng" (
    call :run_testng
) else if "%~1"=="clean" (
    call :clean_artifacts
) else if "%~1"=="reset-baselines" (
    call :reset_baselines
) else if "%~1"=="results" (
    call :show_results
) else if "%~1"=="help" (
    call :show_help
) else if "%~1"=="-h" (
    call :show_help
) else if "%~1"=="--help" (
    call :show_help
) else if "%~1"=="" (
    call :show_help
) else (
    echo %RED%Unknown option: %~1%NC%
    echo.
    call :show_help
    exit /b 1
)

goto :eof

REM Call main function
call :main %*
