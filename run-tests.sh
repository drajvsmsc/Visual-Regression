#!/bin/bash

echo "========================================="
echo "Visual Regression Test Execution Script"
echo "========================================="

# Colors for output
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo -e "${RED}Error: Maven is not installed. Please install Maven first.${NC}"
    echo "Visit: https://maven.apache.org/install.html"
    exit 1
fi

# Check Java version
echo -e "${YELLOW}Checking Java version...${NC}"
java -version

# Clean previous build and reports
echo -e "${YELLOW}Cleaning previous build artifacts...${NC}"
mvn clean

# Create necessary directories
echo -e "${YELLOW}Creating required directories...${NC}"
mkdir -p reports/visual-actual
mkdir -p reports/visual-diff
mkdir -p src/test/resources/visual-baselines

# Compile the project
echo -e "${YELLOW}Compiling the project...${NC}"
mvn compile

if [ $? -ne 0 ]; then
    echo -e "${RED}Compilation failed. Please check the errors above.${NC}"
    exit 1
fi

# Run the tests
echo -e "${GREEN}Running Visual Regression Tests...${NC}"
echo "========================================="

# You can choose which browser to use by uncommenting one of these lines:
# For Chrome (default):
mvn test -Pchrome

# For Firefox:
# mvn test -Pfirefox

# For Edge:
# mvn test -Pedge

# For running specific test class:
# mvn test -Dtest=VisualRegressionTests

# For running specific test method:
# mvn test -Dtest=VisualRegressionTests#testFullHomepageValidation

if [ $? -eq 0 ]; then
    echo -e "${GREEN}=========================================${NC}"
    echo -e "${GREEN}Tests completed successfully!${NC}"
    echo -e "${GREEN}=========================================${NC}"
    echo ""
    echo "Test Reports available at:"
    echo "  - HTML Report: reports/TestReport_*.html"
    echo "  - Baseline Images: src/test/resources/visual-baselines/"
    echo "  - Actual Screenshots: reports/visual-actual/"
    echo "  - Diff Images (if any): reports/visual-diff/"
else
    echo -e "${RED}=========================================${NC}"
    echo -e "${RED}Tests failed. Check the reports for details.${NC}"
    echo -e "${RED}=========================================${NC}"
fi

# Open the latest report in browser (macOS)
if [[ "$OSTYPE" == "darwin"* ]]; then
    LATEST_REPORT=$(ls -t reports/TestReport_*.html 2>/dev/null | head -1)
    if [ -n "$LATEST_REPORT" ]; then
        echo ""
        echo -e "${YELLOW}Opening test report in browser...${NC}"
        open "$LATEST_REPORT"
    fi
fi

echo ""
echo "Test execution completed at: $(date)"
