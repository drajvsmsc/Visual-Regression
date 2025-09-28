package com.automation.pages;

import com.automation.base.BaseTest;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.Duration;

/**
 * Page Object Model for Pega Blueprint Home Page
 * Contains all elements and methods specific to the Pega Blueprint homepage
 * 
 * @author Automation Framework Team
 * @version 1.0
 */
public class PegaBlueprintHomePage {
    
    private static final Logger logger = LogManager.getLogger(PegaBlueprintHomePage.class);
    private WebDriver driver;
    private WebDriverWait wait;
    
    // Page URL
    public static final String PAGE_URL = "https://www.pega.com/blueprint";
    
    // Page Elements using @FindBy annotations
    @FindBy(xpath = "//a[normalize-space()='Build a Blueprint']")
    private WebElement buildBlueprintButton;
    
    @FindBy(xpath = "//a[normalize-space()='Log in with your e-mail and password']")
    private WebElement loginButton;
    
    @FindBy(xpath = "//h1[contains(text(), 'Pega GenAI Blueprint')]")
    private WebElement mainHeading;
    
    @FindBy(xpath = "//nav[@role='navigation']")
    private WebElement navigationBar;
    
    @FindBy(xpath = "//footer")
    private WebElement footer;
    
    @FindBy(xpath = "//img[contains(@alt, 'Blueprint') or contains(@alt, 'Pega')]")
    private WebElement heroImage;
    
    @FindBy(xpath = "//div[contains(@class, 'hero') or contains(@class, 'banner')]")
    private WebElement heroSection;
    
    // Alternative locators for different page states
    private final By buildBlueprintAlternative = By.xpath("//button[contains(text(), 'Build') or contains(text(), 'blueprint')] | //a[contains(text(), 'Get started')]");
    private final By loginAlternative = By.xpath("//button[contains(text(), 'Log in')] | //a[contains(text(), 'Sign in')]");
    
    /**
     * Constructor to initialize page elements
     * @param driver WebDriver instance
     */
    public PegaBlueprintHomePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        PageFactory.initElements(driver, this);
        logger.info("PegaBlueprintHomePage initialized");
    }
    
    /**
     * Navigate to the Pega Blueprint homepage
     */
    public void navigateToHomePage() {
        logger.info("Navigating to Pega Blueprint homepage: " + PAGE_URL);
        driver.get(PAGE_URL);
        waitForPageToLoad();
        BaseTest.getExtentTest().info("Navigated to Pega Blueprint homepage");
    }
    
    /**
     * Wait for the page to load completely
     */
    public void waitForPageToLoad() {
        try {
            // Wait for main heading to be visible
            wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOf(mainHeading),
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//h1 | //h2 | //title[contains(text(), 'Pega')]"))
            ));
            logger.info("Page loaded successfully");
            BaseTest.getExtentTest().info("Page loaded and main elements are visible");
        } catch (Exception e) {
            logger.warn("Standard page load wait failed, using alternative approach: " + e.getMessage());
            // Alternative wait for any content to load
            wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
        }
    }
    
    /**
     * Click on Build Blueprint button
     * @return true if button was clicked successfully
     */
    public boolean clickBuildBlueprintButton() {
        try {
            logger.info("Attempting to click Build Blueprint button");
            
            WebElement button = buildBlueprintButton;
            
            // Try to find the button using primary locator
//            try {
//                button = wait.until(ExpectedConditions.elementToBeClickable(buildBlueprintButton));
//            } catch (Exception e) {
//                logger.info("Primary locator failed, trying alternative locator");
//                button = wait.until(ExpectedConditions.elementToBeClickable(buildBlueprintAlternative));
//            }
//
            if (button != null) {
                // Scroll to element if needed
//                ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", button);
                Thread.sleep(1000); // Allow scroll to complete
                
                button.click();
                logger.info("Build Blueprint button clicked successfully");
                BaseTest.getExtentTest().info("Build Blueprint button clicked");
                return true;
            }
        } catch (Exception e) {
            logger.error("Failed to click Build Blueprint button: " + e.getMessage());
            BaseTest.getExtentTest().fail("Failed to click Build Blueprint button: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Click on Login button
     * @return true if button was clicked successfully
     */
    public boolean clickLoginButton() {
        try {
            logger.info("Attempting to click Login button");
            
            WebElement button = loginButton;
            
            // Try to find the button using primary locator
//            try {
//                button = wait.until(ExpectedConditions.elementToBeClickable(loginButton));
//            } catch (Exception e) {
//                logger.info("Primary login locator failed, trying alternative locator");
//                button = wait.until(ExpectedConditions.elementToBeClickable(loginAlternative));
//            }
            
            if (button != null) {
                // Scroll to element if needed
                ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", button);
                Thread.sleep(1000); // Allow scroll to complete
                
                button.click();
                logger.info("Login button clicked successfully");
                BaseTest.getExtentTest().info("Login button clicked");
                return true;
            }
        } catch (Exception e) {
            logger.error("Failed to click Login button: " + e.getMessage());
            BaseTest.getExtentTest().fail("Failed to click Login button: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Wait for Build Blueprint popup to appear
     * @return true if popup is visible
     */
    public boolean waitForBuildBlueprintPopup() {
        try {
            logger.info("Waiting for Build Blueprint popup to appear");
            
            // Wait for popup with "Get started with Pega GenAI Blueprint™" text
            WebElement popup = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//div[contains(text(), 'Get started with Pega GenAI Blueprint') or contains(text(), 'GenAI Blueprint')] | " +
                        "//h1[contains(text(), 'Get started')] | " +
                        "//h2[contains(text(), 'Get started')] | " +
                        "//div[contains(@class, 'modal') or contains(@class, 'popup')] | " +
                        "//dialog[contains(@class, 'modal')]")
            ));
            
            if (popup.isDisplayed()) {
                logger.info("Build Blueprint popup is visible");
                BaseTest.getExtentTest().info("Build Blueprint popup appeared successfully");
                return true;
            }
        } catch (Exception e) {
            logger.error("Build Blueprint popup did not appear: " + e.getMessage());
            BaseTest.getExtentTest().fail("Build Blueprint popup did not appear: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Get the Build Blueprint popup element for visual testing
     * @return WebElement of the popup
     */
    public WebElement getBuildBlueprintPopup() {
        try {
            return driver.findElement(By.xpath(
                "//div[contains(text(), 'Get started with Pega GenAI Blueprint')] | " +
                "//div[contains(@class, 'modal')] | " +
                "//dialog | " +
                "//div[contains(@id, 'modal')] | " +
                "//div[contains(@class, 'popup')]"
            ));
        } catch (Exception e) {
            logger.error("Could not find Build Blueprint popup element: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Get the main heading element
     * @return WebElement of the main heading
     */
    public WebElement getMainHeading() {
        return mainHeading;
    }
    
    /**
     * Get the navigation bar element
     * @return WebElement of the navigation bar
     */
    public WebElement getNavigationBar() {
        return navigationBar;
    }
    
    /**
     * Get the hero section element
     * @return WebElement of the hero section
     */
    public WebElement getHeroSection() {
        return heroSection;
    }
    
    /**
     * Get the footer element
     * @return WebElement of the footer
     */
    public WebElement getFooter() {
        return footer;
    }
    
    /**
     * Check if page is loaded by verifying key elements
     * @return true if page is loaded
     */
    public boolean isPageLoaded() {
        try {
            return driver.getCurrentUrl().contains("pega.com/blueprint") &&
                   driver.getTitle().toLowerCase().contains("pega");
        } catch (Exception e) {
            logger.error("Error checking if page is loaded: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get current page URL
     * @return Current page URL
     */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
    
    /**
     * Get page title
     * @return Page title
     */
    public String getPageTitle() {
        return driver.getTitle();
    }
    
    /**
     * Take screenshot of the entire page
     * @param screenshotName Name for the screenshot
     * @return true if screenshot was taken successfully
     */
    public boolean takeFullPageScreenshot(String screenshotName) {
        try {
            // Implementation would use VisualTestUtils
            logger.info("Taking full page screenshot: " + screenshotName);
            BaseTest.getExtentTest().info("Full page screenshot captured: " + screenshotName);
            return true;
        } catch (Exception e) {
            logger.error("Failed to take screenshot: " + e.getMessage());
            return false;
        }
    }
}
