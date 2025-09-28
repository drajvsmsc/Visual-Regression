# High-End Selenium Java Automation Framework with Ashot Visual Testing

## 📋 Project Overview

This is a robust, scalable, and maintainable test automation framework built with Selenium and Java, featuring advanced visual testing capabilities using the Ashot library. The framework follows industry best practices and implements the Page Object Model (POM) design pattern.

## 🏗️ Framework Architecture

### Core Technologies
- **Build Tool**: Apache Maven
- **Testing Framework**: TestNG
- **Design Pattern**: Page Object Model (POM)
- **Web Driver Management**: WebDriverManager
- **Visual Testing**: Ashot (ru.yandex.qatools.ashot)
- **Reporting**: ExtentReports
- **Logging**: Log4j2

### Project Structure
```
visualRegression/
├── pom.xml
├── README.md
├── .gitignore
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/
│   │           └── automation/
│   │               ├── base/
│   │               │   └── BaseTest.java
│   │               ├── pages/
│   │               │   └── HomePage.java
│   │               └── utils/
│   │                   └── VisualTestUtils.java
│   └── test/
│       ├── java/
│       │   └── com/
│       │       └── automation/
│       │           └── tests/
│       │               └── VisualRegressionTests.java
│       └── resources/
│           ├── visual-baselines/
│           ├── log4j2.xml
│           └── testng.xml
└── reports/
    ├── visual-actual/
    ├── visual-diff/
    └── logs/
```

## 🚀 Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6 or higher
- Chrome/Firefox/Edge browser installed

### Installation & Setup
1. Clone or download the project
2. Navigate to the project directory
3. Install dependencies:
   ```bash
   mvn clean install
   ```

### Running Tests

#### Execute All Visual Tests
```bash
mvn clean test
```

#### Execute with Specific Browser
```bash
mvn clean test -Dbrowser=chrome
mvn clean test -Dbrowser=firefox
mvn clean test -Dbrowser=edge
```

#### Execute Specific Test Suite
```bash
mvn clean test -DsuiteXmlFile=src/test/resources/testng.xml
```

#### Execute with Maven Profiles
```bash
mvn clean test -Pchrome
mvn clean test -Pfirefox
mvn clean test -Pedge
```

## 🧪 Test Scenarios

### Implemented Visual Tests

#### 1. Full Homepage Validation
- **Description**: Verifies the complete layout of the homepage
- **Baseline**: `HomePage_Layout.png`
- **Purpose**: Ensures overall page structure remains consistent

#### 2. Header Element Validation
- **Description**: Validates the header section (logo + cart area)
- **Baseline**: `Main_Header.png`
- **Purpose**: Ensures header components maintain visual consistency

#### 3. Product State Change Validation
- **Description**: Verifies visual changes when products are added to cart
- **Baseline**: `Carrot_Added_To_Cart.png`
- **Purpose**: Validates UI state changes and interactions

#### 4. Page Validation with Ignored Elements
- **Description**: Full page validation while ignoring dynamic elements
- **Baseline**: `HomePage_No_Search.png`
- **Purpose**: Demonstrates handling of dynamic/changing elements

#### 5. Multiple Products Cart Validation (Bonus)
- **Description**: Validates state with multiple products in cart
- **Baseline**: `Products_Multiple_Added.png`
- **Purpose**: Complex state validation scenario

#### 6. Logo Element Validation (Bonus)
- **Description**: Validates logo element specifically
- **Baseline**: `Logo_Element.png`
- **Purpose**: Element-specific visual validation

## 🛠️ Key Components

### BaseTest.java
- WebDriver initialization and management
- ExtentReports setup and configuration
- ThreadLocal implementation for parallel execution
- Browser configuration and cleanup

### HomePage.java (Page Object)
- Locators for all homepage elements
- Methods for interacting with products
- Search functionality
- Cart operations
- Element state validation

### VisualTestUtils.java
- Core visual testing functionality
- Full page screenshot comparison
- Element-specific screenshot comparison
- Ignored elements handling
- Baseline image management
- Diff image generation
- ExtentReports integration

### VisualRegressionTests.java
- Implementation of all test scenarios
- Test data management
- Assertions and validations
- Error handling and reporting

## 📊 Reporting

### ExtentReports
- **Location**: `reports/TestReport_[timestamp].html`
- **Features**: 
  - Interactive HTML reports
  - Visual evidence (screenshots)
  - Test execution timeline
  - System information
  - Pass/Fail statistics

### Visual Evidence
- **Baseline Images**: `src/test/resources/visual-baselines/`
- **Actual Screenshots**: `reports/visual-actual/`
- **Diff Images**: `reports/visual-diff/`

### Logging
- **All Logs**: `reports/logs/automation.log`
- **Error Logs**: `reports/logs/automation-errors.log`
- **Visual Testing Logs**: `reports/logs/visual-testing.log`

## ⚙️ Configuration

### Browser Configuration
Configure browsers in `BaseTest.java` or via system properties:
- Chrome (default)
- Firefox
- Edge

### Visual Testing Configuration
- **Comparison Threshold**: 0.1 (10% difference tolerance)
- **Screenshot Strategy**: Viewport pasting for full page
- **Image Format**: PNG
- **Ignored Elements**: Configurable via Set<By>

### TestNG Configuration
- **Parallel Execution**: Disabled (recommended for visual tests)
- **Retry Mechanism**: Can be configured
- **Test Groups**: smoke, regression, visual-regression

## 🔧 Advanced Features

### ThreadLocal WebDriver Management
- Safe parallel execution support
- Memory leak prevention
- Browser instance isolation

### Dynamic Baseline Creation
- Automatic baseline creation on first run
- No manual baseline setup required
- Baseline validation and logging

### Intelligent Diff Detection
- Pixel-level comparison
- Configurable tolerance levels
- Red highlighting of differences
- Percentage-based diff calculation

### Element Ignoring
- Dynamic element exclusion
- Multiple element support
- Configurable ignored areas

## 📝 Best Practices

### Visual Testing Guidelines
1. **Consistent Test Environment**
   - Use same browser version
   - Consistent screen resolution
   - Stable test data

2. **Baseline Management**
   - Review baselines regularly
   - Version control baseline images
   - Update baselines for intentional changes

3. **Test Stability**
   - Wait for page load completion
   - Handle dynamic content appropriately
   - Use appropriate timeouts

4. **Error Handling**
   - Comprehensive exception handling
   - Detailed error messages
   - Visual evidence on failures

### Framework Usage Guidelines
1. **Page Object Implementation**
   - Keep locators and logic separated
   - Use meaningful method names
   - Implement proper waiting strategies

2. **Test Organization**
   - Group related tests
   - Use descriptive test names
   - Maintain test independence

3. **Reporting and Logging**
   - Log important test steps
   - Attach visual evidence
   - Use appropriate log levels

## 🐛 Troubleshooting

### Common Issues and Solutions

#### 1. Visual Test Failures
- **Issue**: Tests fail due to minor differences
- **Solution**: Adjust comparison threshold or ignore dynamic elements

#### 2. WebDriver Issues
- **Issue**: Browser not launching
- **Solution**: Check WebDriverManager setup and browser installation

#### 3. Baseline Image Issues
- **Issue**: Baselines not created
- **Solution**: Check directory permissions and paths

#### 4. Performance Issues
- **Issue**: Tests running slowly
- **Solution**: Optimize waits and reduce screenshot size

## 📈 Extending the Framework

### Adding New Page Objects
1. Create new page class in `com.automation.pages`
2. Implement Page Factory pattern
3. Add locators and interaction methods
4. Include proper logging and error handling

### Adding New Visual Tests
1. Create test methods in appropriate test class
2. Use VisualTestUtils methods for comparisons
3. Add proper assertions and error handling
4. Update TestNG configuration if needed

### Adding New Utilities
1. Create utility classes in `com.automation.utils`
2. Follow static method pattern
3. Add comprehensive logging
4. Include proper error handling

## 📚 Dependencies

### Core Dependencies
- selenium-java (4.22.0)
- testng (7.10.2)
- webdrivermanager (5.9.1)
- ashot (1.5.4)
- extentreports (5.1.2)
- log4j-core (2.23.1)
- log4j-api (2.23.1)

### Additional Dependencies
- commons-io (2.15.1)
- Apache Commons IO (1.3.2)

## 🤝 Contributing

1. Follow existing code patterns
2. Add comprehensive tests for new features
3. Update documentation
4. Ensure all tests pass
5. Follow logging and error handling patterns

## 📄 License

This project is created for educational and demonstration purposes.

## 📞 Support

For questions or issues:
1. Check the troubleshooting section
2. Review the logs for detailed error information
3. Examine the ExtentReports for test execution details
4. Check baseline and diff images for visual test issues

---

**Framework Version**: 1.0.0  
**Last Updated**: 2024  
**Author**: Automation Framework Team