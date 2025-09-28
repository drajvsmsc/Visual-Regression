package com.automation.base;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.testng.annotations.*;

import java.io.File;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.Date;

/**
 * BaseTest class provides common setup and teardown functionality for all test classes.
 * This class implements ThreadLocal WebDriver management for safe parallel execution,
 * ExtentReports integration, and browser management using WebDriverManager.
 * 
 * @author Automation Framework Team
 * @version 1.0
 */
public class BaseTest {
    
    private static final Logger logger = LogManager.getLogger(BaseTest.class);
    
    // ThreadLocal for WebDriver to support parallel execution
    private static ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();
    
    // ExtentReports configuration
    private static ExtentReports extentReports;
    private static ThreadLocal<ExtentTest> extentTestThreadLocal = new ThreadLocal<>();
    
    // Configuration properties
//    private static final String BASE_URL = "https://rahulshettyacademy.com/seleniumPractise/#/";
    private static final int IMPLICIT_WAIT_SECONDS = 10;
    private static final int PAGE_LOAD_TIMEOUT_SECONDS = 30;
    
    /**
     * Suite level setup - Initialize ExtentReports
     */
    @BeforeSuite(alwaysRun = true)
    public void setUpSuite() {
        logger.info("Setting up test suite...");
        initializeExtentReports();
        logger.info("Test suite setup completed.");
    }
    
    /**
     * Method level setup - Initialize WebDriver and create ExtentTest
     */
    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        logger.info("Setting up test method...");
        
        // Initialize WebDriver
        initializeWebDriver(getBrowserFromProperty());
        
        // Create ExtentTest instance
        String testName = this.getClass().getSimpleName();
        ExtentTest extentTest = extentReports.createTest(testName);
        extentTestThreadLocal.set(extentTest);
        
        // Configure WebDriver
        configureWebDriver();
        
        // Navigate to base URL
//        getDriver().get(BASE_URL);
//        logger.info("Navigated to: " + BASE_URL);
        
        getExtentTest().info("Test setup completed successfully");
//        getExtentTest().info("Navigated to: " + BASE_URL);
    }
    
    /**
     * Method level teardown - Close WebDriver and clean up
     */
    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        logger.info("Tearing down test method...");
        
        if (getDriver() != null) {
            getExtentTest().info("Closing browser...");
            getDriver().quit();
            driverThreadLocal.remove();
            logger.info("WebDriver closed successfully");
        }
        
        // Remove ExtentTest from ThreadLocal
        extentTestThreadLocal.remove();
        
        logger.info("Test method teardown completed.");
    }
    
    /**
     * Suite level teardown - Flush ExtentReports
     */
    @AfterSuite(alwaysRun = true)
    public void tearDownSuite() {
        logger.info("Tearing down test suite...");
        
        if (extentReports != null) {
            extentReports.flush();
            logger.info("ExtentReports flushed successfully");
        }
        
        logger.info("Test suite teardown completed.");
    }
    
    /**
     * Initialize ExtentReports with configuration
     */
    private void initializeExtentReports() {
        String timestamp = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date());
        String reportPath = System.getProperty("user.dir") + "/reports/TestReport_" + timestamp + ".html";
        
        ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath);
        sparkReporter.config().setDocumentTitle("Visual Testing Automation Report");
        sparkReporter.config().setReportName("Selenium Visual Testing Framework");
        sparkReporter.config().setTheme(Theme.DARK);
        sparkReporter.config().setTimeStampFormat("dd/MM/yyyy hh:mm:ss a");
        
        extentReports = new ExtentReports();
        extentReports.attachReporter(sparkReporter);
        extentReports.setSystemInfo("Framework", "Selenium Java with Ashot Visual Testing");
        extentReports.setSystemInfo("Operating System", System.getProperty("os.name"));
        extentReports.setSystemInfo("Java Version", System.getProperty("java.version"));
        extentReports.setSystemInfo("Browser", getBrowserFromProperty());
        
        logger.info("ExtentReports initialized. Report will be generated at: " + reportPath);
    }
    
    /**
     * Initialize WebDriver based on browser type
     * @param browserName Browser name (chrome, firefox, edge)
     */
    private void initializeWebDriver(String browserName) {
        WebDriver driver = null;
        
        switch (browserName.toLowerCase()) {
            case "chrome":
                WebDriverManager.chromedriver().setup();
                ChromeOptions chromeOptions = new ChromeOptions();
                chromeOptions.addArguments("--disable-notifications");
                chromeOptions.addArguments("--disable-popup-blocking");
                chromeOptions.addArguments("--disable-dev-shm-usage");
                chromeOptions.addArguments("--no-sandbox");
                // For headless execution, uncomment the next line
                // chromeOptions.addArguments("--headless");
                driver = new ChromeDriver(chromeOptions);
                break;
                
            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                firefoxOptions.addArguments("--disable-notifications");
                // For headless execution, uncomment the next line
                // firefoxOptions.addArguments("--headless");
                driver = new FirefoxDriver(firefoxOptions);
                break;
                
            case "edge":
                WebDriverManager.edgedriver().setup();
                EdgeOptions edgeOptions = new EdgeOptions();
                edgeOptions.addArguments("--disable-notifications");
                edgeOptions.addArguments("--disable-popup-blocking");
                // For headless execution, uncomment the next line
                // edgeOptions.addArguments("--headless");
                driver = new EdgeDriver(edgeOptions);
                break;
                
            default:
                logger.error("Unsupported browser: " + browserName + ". Defaulting to Chrome.");
                WebDriverManager.chromedriver().setup();
                driver = new ChromeDriver();
                break;
        }
        
        driverThreadLocal.set(driver);
        logger.info("WebDriver initialized successfully for browser: " + browserName);
    }
    
    /**
     * Configure WebDriver with timeouts and window settings
     */
    private void configureWebDriver() {
        WebDriver driver = getDriver();
        
        // Set timeouts
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(IMPLICIT_WAIT_SECONDS));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(PAGE_LOAD_TIMEOUT_SECONDS));
        
        // Maximize browser window
        driver.manage().window().maximize();
        
        logger.info("WebDriver configured with timeouts and window settings");
    }
    
    /**
     * Get browser name from system property or default to chrome
     * @return Browser name
     */
    private String getBrowserFromProperty() {
        return System.getProperty("browser", "chrome");
    }
    
    /**
     * Get WebDriver instance from ThreadLocal
     * @return WebDriver instance
     */
    public static WebDriver getDriver() {
        return driverThreadLocal.get();
    }
    
    /**
     * Get ExtentTest instance from ThreadLocal
     * @return ExtentTest instance
     */
    public static ExtentTest getExtentTest() {
        return extentTestThreadLocal.get();
    }
    
    /**
     * Get ExtentReports instance
     * @return ExtentReports instance
     */
    public static ExtentReports getExtentReports() {
        return extentReports;
    }
    
    /**
     * Get base URL for the application under test
     * @return Base URL
     */
//    public static String getBaseUrl() {
//        return BASE_URL;
//    }
}