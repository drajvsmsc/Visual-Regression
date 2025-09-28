#!/bin/bash

# Pega Blueprint Visual Testing Execution Script
# This script provides convenient methods to run Pega Blueprint visual tests

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to print colored output
print_color() {
    printf "${1}${2}${NC}\n"
}

# Function to print header
print_header() {
    echo ""
    print_color $BLUE "=============================================="
    print_color $BLUE "$1"
    print_color $BLUE "=============================================="
    echo ""
}

# Function to check if Maven is installed
check_maven() {
    if ! command -v mvn &> /dev/null; then
        print_color $RED "ERROR: Maven is not installed or not in PATH"
        exit 1
    fi
}

# Function to check if Java is installed
check_java() {
    if ! command -v java &> /dev/null; then
        print_color $RED "ERROR: Java is not installed or not in PATH"
        exit 1
    fi
    
    # Check Java version
    JAVA_VERSION=$(java -version 2>&1 | grep -oP 'version "?(1\.)?\K\d+' | head -1)
    if [ "$JAVA_VERSION" -lt 17 ]; then
        print_color $RED "ERROR: Java 17 or higher is required. Current version: $JAVA_VERSION"
        exit 1
    fi
}

# Function to run all Pega Blueprint tests
run_all_tests() {
    print_header "Running All Pega Blueprint Visual Tests"
    print_color $YELLOW "Browser: ${BROWSER:-chrome}"
    print_color $YELLOW "Command: mvn clean test -Dtest=PegaBlueprintVisualTests -Dbrowser=${BROWSER:-chrome}"
    echo ""
    
    if [ ! -z "$BROWSER" ]; then
        mvn clean test -Dtest=PegaBlueprintVisualTests -Dbrowser=$BROWSER
    else
        mvn clean test -Dtest=PegaBlueprintVisualTests
    fi
}

# Function to run specific test
run_specific_test() {
    local test_method=$1
    print_header "Running Specific Test: $test_method"
    print_color $YELLOW "Browser: ${BROWSER:-chrome}"
    print_color $YELLOW "Command: mvn clean test -Dtest=PegaBlueprintVisualTests#$test_method -Dbrowser=${BROWSER:-chrome}"
    echo ""
    
    if [ ! -z "$BROWSER" ]; then
        mvn clean test -Dtest=PegaBlueprintVisualTests#$test_method -Dbrowser=$BROWSER
    else
        mvn clean test -Dtest=PegaBlueprintVisualTests#$test_method
    fi
}

# Function to run tests via TestNG
run_testng() {
    print_header "Running Tests via TestNG Configuration"
    print_color $YELLOW "Browser: ${BROWSER:-chrome}"
    print_color $YELLOW "Command: mvn clean test -DsuiteXmlFile=src/test/resources/testng.xml -Dbrowser=${BROWSER:-chrome}"
    echo ""
    
    if [ ! -z "$BROWSER" ]; then
        mvn clean test -DsuiteXmlFile=src/test/resources/testng.xml -Dbrowser=$BROWSER
    else
        mvn clean test -DsuiteXmlFile=src/test/resources/testng.xml
    fi
}

# Function to run smoke tests
run_smoke_tests() {
    print_header "Running Pega Blueprint Smoke Tests"
    print_color $YELLOW "Browser: ${BROWSER:-chrome}"
    print_color $YELLOW "Command: mvn clean test -Dgroups=pega-smoke -Dbrowser=${BROWSER:-chrome}"
    echo ""
    
    if [ ! -z "$BROWSER" ]; then
        mvn clean test -Dgroups=pega-smoke -Dbrowser=$BROWSER
    else
        mvn clean test -Dgroups=pega-smoke
    fi
}

# Function to clean old test artifacts
clean_artifacts() {
    print_header "Cleaning Old Test Artifacts"
    
    if [ -d "reports/visual-actual" ]; then
        print_color $YELLOW "Cleaning actual screenshots..."
        find reports/visual-actual -name "*.png" -type f -mtime +7 -delete 2>/dev/null || true
    fi
    
    if [ -d "reports/visual-diff" ]; then
        print_color $YELLOW "Cleaning diff images..."
        find reports/visual-diff -name "*.png" -type f -mtime +7 -delete 2>/dev/null || true
    fi
    
    if [ -d "reports" ]; then
        print_color $YELLOW "Cleaning old HTML reports..."
        find reports -name "TestReport_*.html" -type f -mtime +7 -delete 2>/dev/null || true
    fi
    
    print_color $GREEN "Cleanup completed!"
}

# Function to reset baselines
reset_baselines() {
    print_header "Resetting Visual Baselines"
    
    read -p "Are you sure you want to delete all Pega Blueprint baseline images? (y/N): " -n 1 -r
    echo ""
    
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        if [ -d "src/test/resources/visual-baselines" ]; then
            print_color $YELLOW "Deleting Pega Blueprint baseline images..."
            find src/test/resources/visual-baselines -name "PegaBlueprint_*.png" -type f -delete 2>/dev/null || true
            print_color $GREEN "Baseline images deleted! Run tests to generate new baselines."
        else
            print_color $YELLOW "No baseline directory found."
        fi
    else
        print_color $YELLOW "Operation cancelled."
    fi
}

# Function to show test results
show_results() {
    print_header "Opening Latest Test Results"
    
    # Find the latest HTML report
    LATEST_REPORT=$(find reports -name "TestReport_*.html" -type f -printf '%T@ %p\n' 2>/dev/null | sort -n | tail -1 | cut -f2- -d" ")
    
    if [ ! -z "$LATEST_REPORT" ] && [ -f "$LATEST_REPORT" ]; then
        print_color $GREEN "Opening: $LATEST_REPORT"
        
        # Try to open with default browser (works on most systems)
        if command -v xdg-open &> /dev/null; then
            xdg-open "$LATEST_REPORT"
        elif command -v open &> /dev/null; then
            open "$LATEST_REPORT"
        elif command -v start &> /dev/null; then
            start "$LATEST_REPORT"
        else
            print_color $YELLOW "Cannot open browser automatically. Please open: $LATEST_REPORT"
        fi
    else
        print_color $RED "No test reports found. Run tests first."
    fi
}

# Function to show help
show_help() {
    print_header "Pega Blueprint Visual Testing Script Help"
    
    echo "Usage: $0 [OPTION] [BROWSER]"
    echo ""
    echo "OPTIONS:"
    echo "  all                    Run all Pega Blueprint visual tests"
    echo "  fullpage              Run full page visual test only"
    echo "  popup                 Run build blueprint popup test only"
    echo "  login                 Run login page visual test only"
    echo "  fields                Run login page specific fields test only"
    echo "  advanced              Run advanced visual regression test only"
    echo "  smoke                 Run smoke tests only"
    echo "  testng                Run tests via TestNG configuration"
    echo "  clean                 Clean old test artifacts"
    echo "  reset-baselines       Reset all Pega Blueprint baseline images"
    echo "  results              Open latest test results in browser"
    echo "  help                  Show this help message"
    echo ""
    echo "BROWSERS:"
    echo "  chrome                Chrome browser (default)"
    echo "  firefox               Firefox browser"
    echo "  edge                  Edge browser"
    echo ""
    echo "EXAMPLES:"
    echo "  $0 all                                    # Run all tests with Chrome"
    echo "  $0 all firefox                           # Run all tests with Firefox"
    echo "  $0 popup chrome                          # Run popup test with Chrome"
    echo "  $0 smoke                                 # Run smoke tests"
    echo "  BROWSER=edge $0 fullpage                 # Run fullpage test with Edge"
    echo ""
    echo "ENVIRONMENT VARIABLES:"
    echo "  BROWSER               Set default browser (chrome, firefox, edge)"
    echo ""
}

# Main script logic
main() {
    # Check prerequisites
    check_java
    check_maven
    
    # Set browser from second argument or environment variable
    if [ ! -z "$2" ]; then
        export BROWSER=$2
    fi
    
    # Parse first argument
    case "${1:-help}" in
        "all")
            run_all_tests
            ;;
        "fullpage")
            run_specific_test "testPegaBlueprintFullPageVisual"
            ;;
        "popup")
            run_specific_test "testBuildBlueprintPopupVisual"
            ;;
        "login")
            run_specific_test "testLoginPageFullVisual"
            ;;
        "fields")
            run_specific_test "testLoginPageSpecificFieldsVisual"
            ;;
        "advanced")
            run_specific_test "testPegaBlueprintVisualRegressionWithIgnoredElements"
            ;;
        "smoke")
            run_smoke_tests
            ;;
        "testng")
            run_testng
            ;;
        "clean")
            clean_artifacts
            ;;
        "reset-baselines")
            reset_baselines
            ;;
        "results")
            show_results
            ;;
        "help"|"-h"|"--help")
            show_help
            ;;
        *)
            print_color $RED "Unknown option: $1"
            echo ""
            show_help
            exit 1
            ;;
    esac
}

# Run main function with all arguments
main "$@"
