# Pega Blueprint Visual Testing Suite

This document provides comprehensive information about the Pega Blueprint visual testing implementation in the visual regression testing framework.

## Overview

The Pega Blueprint Visual Testing Suite provides automated visual regression testing for the Pega GenAI Blueprint website (https://www.pega.com/blueprint). It includes comprehensive test scenarios covering homepage validation, popup testing, login page validation, and specific field verification.

## Test Scenarios Implemented

### 1. Full Page Visual Testing
- **Test Method**: `testPegaBlueprintFullPageVisual()`
- **Description**: Validates the entire Pega Blueprint homepage through visual testing
- **Baseline Image**: `PegaBlueprint_FullPage.png`

### 2. Build Blueprint Popup Testing
- **Test Method**: `testBuildBlueprintPopupVisual()`
- **Description**: 
  - Clicks on "Build a Blueprint" button
  - Waits for popup with "Get started with Pega GenAI Blueprint™"
  - Validates only the popup box through visual testing
- **Baseline Images**: 
  - `PegaBlueprint_BuildBlueprintPopup.png` (popup element)
  - `PegaBlueprint_BuildBlueprintDestination.png` (if navigation occurs)

### 3. Login Page Full Visual Testing
- **Test Method**: `testLoginPageFullVisual()`
- **Description**:
  - Clicks on "Log in with your e-mail and password" button
  - Navigates to login page
  - Validates the entire login page through visual testing
- **Baseline Image**: `PegaBlueprint_LoginPage_FullPage.png`

### 4. Login Page Specific Fields Testing
- **Test Method**: `testLoginPageSpecificFieldsVisual()`
- **Description**: Validates specific fields on the login page through visual testing:
  - `//label[@for='input28']`
  - `//h2[normalize-space()='Sign In']`
  - `//img[@aria-label='Pega logo logo']`
  - `//div[contains(text(),'By clicking "Next" and accessing Pega websites, I ')]`
- **Baseline Images**: 
  - `PegaBlueprint_LoginPage_SpecificFields.png`
  - Individual field images as fallbacks

### 5. Advanced Visual Regression with Ignored Elements
- **Test Method**: `testPegaBlueprintVisualRegressionWithIgnoredElements()`
- **Description**: Comprehensive visual testing while ignoring dynamic elements (timestamps, ads, cookies, chat widgets)
- **Baseline Image**: `PegaBlueprint_FullPage_IgnoredElements.png`

## Project Structure

```
src/
├── main/java/com/automation/
│   ├── base/
│   │   └── BaseTest.java                    # Base test class with WebDriver setup
│   ├── pages/
│   │   ├── PegaBlueprintHomePage.java       # Homepage page object
│   │   └── PegaBlueprintLoginPage.java      # Login page object
│   └── utils/
│       └── VisualTestUtils.java             # Visual testing utilities
├── test/java/com/automation/tests/
│   └── PegaBlueprintVisualTests.java        # Main test class
└── test/resources/
    ├── testng.xml                           # TestNG configuration
    └── visual-baselines/                    # Baseline images directory
        ├── PegaBlueprint_FullPage.png
        ├── PegaBlueprint_BuildBlueprintPopup.png
        ├── PegaBlueprint_LoginPage_FullPage.png
        └── PegaBlueprint_LoginPage_SpecificFields.png
```

## Running the Tests

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- Chrome browser (default)
- Internet connection

### Command Line Execution

#### Run All Pega Blueprint Tests
```bash
mvn clean test -Dtest=PegaBlueprintVisualTests
```

#### Run Specific Test Methods
```bash
# Full page test only
mvn clean test -Dtest=PegaBlueprintVisualTests#testPegaBlueprintFullPageVisual

# Popup test only
mvn clean test -Dtest=PegaBlueprintVisualTests#testBuildBlueprintPopupVisual

# Login page test only
mvn clean test -Dtest=PegaBlueprintVisualTests#testLoginPageFullVisual

# Specific fields test only
mvn clean test -Dtest=PegaBlueprintVisualTests#testLoginPageSpecificFieldsVisual
```

#### Run with Different Browsers
```bash
# Chrome (default)
mvn clean test -Dtest=PegaBlueprintVisualTests -Dbrowser=chrome

# Firefox
mvn clean test -Dtest=PegaBlueprintVisualTests -Dbrowser=firefox

# Edge
mvn clean test -Dtest=PegaBlueprintVisualTests -Dbrowser=edge
```

#### Run via TestNG Configuration
```bash
# Run all Pega Blueprint tests via TestNG
mvn clean test -DsuiteXmlFile=src/test/resources/testng.xml

# Run only smoke tests
mvn clean test -Dgroups=pega-smoke
```

### IDE Execution
1. Open the project in your IDE (IntelliJ IDEA, Eclipse, etc.)
2. Navigate to `src/test/java/com/automation/tests/PegaBlueprintVisualTests.java`
3. Right-click on the class or individual test methods
4. Select "Run" or "Debug"

## Configuration Options

### Browser Configuration
Set the browser via system property:
```bash
-Dbrowser=chrome    # Default
-Dbrowser=firefox
-Dbrowser=edge
```

### Headless Mode
Enable headless execution by modifying the browser options in `BaseTest.java`:
```java
chromeOptions.addArguments("--headless");
```

### Visual Comparison Threshold
The default comparison threshold is 0.001 (0.1%). This can be adjusted in `VisualTestUtils.java`:
```java
private static final double COMPARISON_THRESHOLD = 0.001;
```

## Test Reports

### ExtentReports
- Location: `reports/TestReport_[timestamp].html`
- Includes: Test results, screenshots, pass/fail status, execution details

### Visual Test Artifacts
- **Baseline Images**: `src/test/resources/visual-baselines/`
- **Actual Screenshots**: `reports/visual-actual/`
- **Diff Images**: `reports/visual-diff/` (only when tests fail)

### Logs
- **Main Log**: `reports/logs/automation.log`
- **Visual Testing Log**: `reports/logs/visual-testing.log`
- **Error Log**: `reports/logs/automation-errors.log`

## Baseline Management

### Initial Baseline Creation
On first run, baseline images are automatically created if they don't exist.

### Updating Baselines
If intentional UI changes are made:
1. Delete existing baseline images from `src/test/resources/visual-baselines/`
2. Run tests to generate new baselines
3. Commit new baseline images to version control

### Cross-Browser Baselines
Different browsers may require separate baseline images due to rendering differences:
```
visual-baselines/
├── chrome/
│   ├── PegaBlueprint_FullPage.png
│   └── ...
├── firefox/
│   ├── PegaBlueprint_FullPage.png
│   └── ...
└── edge/
    ├── PegaBlueprint_FullPage.png
    └── ...
```

## Troubleshooting

### Common Issues

#### 1. Element Not Found
**Error**: `NoSuchElementException`
**Solution**: 
- Check if the website structure has changed
- Update locators in page objects
- Add explicit waits for dynamic content

#### 2. Visual Test Failures
**Error**: Visual comparison failed
**Solution**:
- Check diff images in `reports/visual-diff/`
- Verify if changes are intentional
- Update baselines if needed
- Adjust comparison threshold if too sensitive

#### 3. Popup Not Appearing
**Error**: Build Blueprint popup not found
**Solution**:
- Check if button click navigates to new page instead
- Verify network connectivity
- Check for website changes or A/B testing

#### 4. Login Page Navigation
**Error**: Login page not loaded
**Solution**:
- Verify login button exists and is clickable
- Check for redirects or SSO
- Increase wait times for navigation

### Debug Mode
Enable debug logging by modifying `log4j2.xml`:
```xml
<Root level="DEBUG">
```

## Page Object Implementation

### PegaBlueprintHomePage.java
**Key Features**:
- Flexible element locators with fallbacks
- Smart waiting strategies
- Screenshot capabilities
- Navigation handling

**Main Methods**:
- `navigateToHomePage()`: Navigate to Pega Blueprint homepage
- `clickBuildBlueprintButton()`: Click build blueprint button
- `clickLoginButton()`: Click login button
- `waitForBuildBlueprintPopup()`: Wait for popup to appear
- `getBuildBlueprintPopup()`: Get popup element for visual testing

### PegaBlueprintLoginPage.java
**Key Features**:
- Specific field validation as per requirements
- Multiple locator strategies
- Individual element access
- Container-based visual testing

**Main Methods**:
- `getSpecifiedFieldsForVisualTesting()`: Get container with all specified fields
- `getEmailLabel()`, `getSignInHeading()`, `getPegaLogo()`, `getTermsText()`: Individual field access
- `verifyAllSpecifiedFieldsPresent()`: Verify all required fields exist

## Best Practices

### 1. Test Isolation
- Each test should be independent
- Clean state between tests
- No dependency between test methods

### 2. Wait Strategies
- Use explicit waits over implicit waits
- Wait for element visibility, not just presence
- Add buffer time for animations and transitions

### 3. Visual Testing
- Keep baseline images in version control
- Use meaningful screenshot names
- Test at consistent viewport sizes
- Handle dynamic content appropriately

### 4. Error Handling
- Implement graceful fallbacks
- Provide meaningful error messages
- Capture screenshots on failure
- Log sufficient debugging information

## Maintenance

### Regular Updates
- Review and update locators quarterly
- Monitor website changes
- Update baseline images when UI changes
- Refresh test data and scenarios

### Performance Optimization
- Clean up old test artifacts regularly
- Optimize screenshot capture settings
- Use headless mode for faster execution
- Implement parallel execution where possible

## Contributing

### Adding New Tests
1. Create test method in `PegaBlueprintVisualTests.java`
2. Add corresponding page object methods if needed
3. Update TestNG configuration
4. Document new test scenarios
5. Generate baseline images

### Modifying Existing Tests
1. Update test logic
2. Refresh baseline images if UI changes
3. Update documentation
4. Test across all supported browsers

---

For additional support or questions, please refer to the main framework documentation or contact the automation team.
