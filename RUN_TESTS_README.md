# Visual Regression Testing - Quick Start Guide

## Prerequisites
- Java 17 or higher
- Maven 3.6 or higher
- Chrome/Firefox/Edge browser installed

## Running the Tests

### Option 1: Using the Test Runner Script (Recommended)

**For macOS/Linux:**
```bash
chmod +x run-tests.sh
./run-tests.sh
```

**For Windows:**
```cmd
run-tests.bat
```

### Option 2: Direct Maven Commands

**Run all tests with Chrome (default):**
```bash
mvn clean test
```

**Run with specific browser:**
```bash
mvn clean test -Pchrome
mvn clean test -Pfirefox  
mvn clean test -Pedge
```

**Run specific test class:**
```bash
mvn test -Dtest=VisualRegressionTests
```

**Run specific test method:**
```bash
mvn test -Dtest=VisualRegressionTests#testFullHomepageValidation
```

## First Run Note
- On the first run, baseline images will be created
- Subsequent runs will compare against these baselines
- To reset baselines, delete the contents of `src/test/resources/visual-baselines/`

## Test Reports Location
- **HTML Report:** `reports/TestReport_[timestamp].html`
- **Baseline Images:** `src/test/resources/visual-baselines/`
- **Actual Screenshots:** `reports/visual-actual/`
- **Diff Images:** `reports/visual-diff/` (only if differences detected)

## Troubleshooting

### Maven not found
Install Maven from: https://maven.apache.org/install.html

### Java version issues
Ensure Java 17+ is installed:
```bash
java -version
```

### Browser driver issues
The framework uses WebDriverManager to automatically download drivers.
If issues persist, ensure you have internet connectivity.

### Tests fail on first run
This is expected! The first run creates baseline images.
Run the tests again to perform actual comparisons.
