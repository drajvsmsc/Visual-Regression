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
 * Page Object Model for Pega Blueprint Login Page
 * Contains all elements and methods specific to the Pega Blueprint login page
 * 
 * @author Automation Framework Team
 * @version 1.0
 */
public class PegaBlueprintLoginPage {
    
    private static final Logger logger = LogManager.getLogger(PegaBlueprintLoginPage.class);
    private WebDriver driver;
    private WebDriverWait wait;
    
    // Page Elements using @FindBy annotations for the specific fields mentioned in requirements
    @FindBy(xpath = "//label[@for='input28']")
    private WebElement emailLabel;
    
    @FindBy(xpath = "//h2[normalize-space()='Sign In']")
    private WebElement signInHeading;
    
    @FindBy(xpath = "//img[@aria-label='Pega logo logo']")
    private WebElement pegaLogo;
    
    @FindBy(xpath = "//div[contains(text(),'By clicking \"Next\" and accessing Pega websites, I ')]")
    private WebElement termsText;
    
    // Additional common login page elements
    @FindBy(xpath = "//input[@id='input28'] | //input[@type='email'] | //input[contains(@placeholder, 'email')]")
    private WebElement emailInput;
    
    @FindBy(xpath = "//input[@type='password'] | //input[contains(@placeholder, 'password')]")
    private WebElement passwordInput;
    
    @FindBy(xpath = "//button[contains(text(), 'Next') or contains(text(), 'Sign') or contains(text(), 'Login')]")
    private WebElement loginButton;
    
    @FindBy(xpath = "//form[contains(@class, 'login') or contains(@class, 'signin')]")
    private WebElement loginForm;
    
    @FindBy(xpath = "//div[contains(@class, 'login-container') or contains(@class, 'auth-container')]")
    private WebElement loginContainer;
    
    // Alternative locators for different page states
    private final By signInHeadingAlternative = By.xpath("//h1[contains(text(), 'Sign')] | //h2[contains(text(), 'Login')] | //h3[contains(text(), 'Sign')]");
    private final By logoAlternative = By.xpath("//img[contains(@alt, 'Pega')] | //img[contains(@src, 'pega')] | //img[contains(@aria-label, 'logo')]");
    
    /**
     * Constructor to initialize page elements
     * @param driver WebDriver instance
     */
    public PegaBlueprintLoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        PageFactory.initElements(driver, this);
        logger.info("PegaBlueprintLoginPage initialized");
    }
    
    /**
     * Wait for the login page to load completely
     */
    public void waitForPageToLoad() {
        try {
            // Wait for key login elements to be visible
            wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOf(signInHeading),
                ExpectedConditions.visibilityOfElementLocated(signInHeadingAlternative),
                ExpectedConditions.visibilityOf(emailInput),
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//input[@type='email' or @type='text']"))
            ));
            logger.info("Login page loaded successfully");
            BaseTest.getExtentTest().info("Login page loaded and key elements are visible");
        } catch (Exception e) {
            logger.warn("Standard login page load wait failed, using alternative approach: " + e.getMessage());
            // Alternative wait for any login-related content
            wait.until(ExpectedConditions.or(
                ExpectedConditions.presenceOfElementLocated(By.xpath("//form")),
                ExpectedConditions.presenceOfElementLocated(By.xpath("//input[@type='email' or @type='password']")),
                ExpectedConditions.presenceOfElementLocated(By.xpath("//*[contains(text(), 'login') or contains(text(), 'sign')]"))
            ));
        }
    }
    
    /**
     * Get the specific fields mentioned in the requirements for visual testing
     * This method returns a compound element containing all the specified fields:
     * - label[@for='input28']
     * - h2[normalize-space()='Sign In']
     * - img[@aria-label='Pega logo logo']
     * - div[contains(text(),'By clicking "Next" and accessing Pega websites, I ')]
     * 
     * @return WebElement containing the specified fields area
     */
    public WebElement getSpecifiedFieldsForVisualTesting() {
        try {
            // Try to find a container that includes all the specified elements
            WebElement container = driver.findElement(By.xpath(
                "//div[.//label[@for='input28'] and .//h2[normalize-space()='Sign In'] and .//img[@aria-label='Pega logo logo'] and .//div[contains(text(),'By clicking \"Next\" and accessing Pega websites, I ')]] | " +
                "//form[.//label[@for='input28']] | " +
                "//div[contains(@class, 'login') or contains(@class, 'signin') or contains(@class, 'auth')]"
            ));
            
            logger.info("Found container with specified fields for visual testing");
            return container;
        } catch (Exception e) {
            logger.warn("Could not find container with all specified fields, using login form: " + e.getMessage());
            // Fallback to login form or main container
            try {
                return loginForm;
            } catch (Exception ex) {
                logger.warn("Login form not found, using body: " + ex.getMessage());
                return driver.findElement(By.tagName("body"));
            }
        }
    }
    
    /**
     * Get the email label element (label[@for='input28'])
     * @return WebElement of the email label
     */
    public WebElement getEmailLabel() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(emailLabel));
        } catch (Exception e) {
            logger.warn("Specific email label not found, using alternative: " + e.getMessage());
            return driver.findElement(By.xpath("//label[contains(@for, 'input') or contains(text(), 'email')]"));
        }
    }
    
    /**
     * Get the Sign In heading element (h2[normalize-space()='Sign In'])
     * @return WebElement of the sign in heading
     */
    public WebElement getSignInHeading() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(signInHeading));
        } catch (Exception e) {
            logger.warn("Specific sign in heading not found, using alternative: " + e.getMessage());
            return driver.findElement(signInHeadingAlternative);
        }
    }
    
    /**
     * Get the Pega logo element (img[@aria-label='Pega logo logo'])
     * @return WebElement of the Pega logo
     */
    public WebElement getPegaLogo() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(pegaLogo));
        } catch (Exception e) {
            logger.warn("Specific Pega logo not found, using alternative: " + e.getMessage());
            return driver.findElement(logoAlternative);
        }
    }
    
    /**
     * Get the terms text element (div[contains(text(),'By clicking "Next" and accessing Pega websites, I ')])
     * @return WebElement of the terms text
     */
    public WebElement getTermsText() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(termsText));
        } catch (Exception e) {
            logger.warn("Specific terms text not found, using alternative: " + e.getMessage());
            return driver.findElement(By.xpath("//div[contains(text(), 'clicking') or contains(text(), 'Next') or contains(text(), 'terms')]"));
        }
    }
    
    /**
     * Get the email input field
     * @return WebElement of the email input
     */
    public WebElement getEmailInput() {
        return emailInput;
    }
    
    /**
     * Get the password input field
     * @return WebElement of the password input
     */
    public WebElement getPasswordInput() {
        return passwordInput;
    }
    
    /**
     * Get the login button
     * @return WebElement of the login button
     */
    public WebElement getLoginButton() {
        return loginButton;
    }
    
    /**
     * Get the login form container
     * @return WebElement of the login form
     */
    public WebElement getLoginForm() {
        return loginForm;
    }
    
    /**
     * Check if login page is loaded by verifying key elements
     * @return true if login page is loaded
     */
    public boolean isLoginPageLoaded() {
        try {
            // Check if we're on a login/signin page
            String currentUrl = driver.getCurrentUrl().toLowerCase();
            String pageTitle = driver.getTitle().toLowerCase();
            
            boolean urlContainsLogin = currentUrl.contains("login") || currentUrl.contains("signin") || 
                                     currentUrl.contains("auth") || currentUrl.contains("sso");
            boolean titleContainsLogin = pageTitle.contains("login") || pageTitle.contains("signin") || 
                                       pageTitle.contains("sign in") || pageTitle.contains("auth");
            
            // Check for presence of login form elements
            boolean hasLoginElements = driver.findElements(By.xpath("//input[@type='email' or @type='password']")).size() > 0 ||
                                     driver.findElements(By.xpath("//*[contains(text(), 'sign') or contains(text(), 'login')]")).size() > 0;
            
            return urlContainsLogin || titleContainsLogin || hasLoginElements;
        } catch (Exception e) {
            logger.error("Error checking if login page is loaded: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Fill email field
     * @param email Email to enter
     */
    public void fillEmail(String email) {
        try {
            WebElement emailField = wait.until(ExpectedConditions.elementToBeClickable(emailInput));
            emailField.clear();
            emailField.sendKeys(email);
            logger.info("Email field filled with: " + email);
            BaseTest.getExtentTest().info("Email field filled");
        } catch (Exception e) {
            logger.error("Failed to fill email field: " + e.getMessage());
            BaseTest.getExtentTest().fail("Failed to fill email field: " + e.getMessage());
        }
    }
    
    /**
     * Fill password field
     * @param password Password to enter
     */
    public void fillPassword(String password) {
        try {
            WebElement passwordField = wait.until(ExpectedConditions.elementToBeClickable(passwordInput));
            passwordField.clear();
            passwordField.sendKeys(password);
            logger.info("Password field filled");
            BaseTest.getExtentTest().info("Password field filled");
        } catch (Exception e) {
            logger.error("Failed to fill password field: " + e.getMessage());
            BaseTest.getExtentTest().fail("Failed to fill password field: " + e.getMessage());
        }
    }
    
    /**
     * Click login button
     */
    public void clickLoginButton() {
        try {
            WebElement button = wait.until(ExpectedConditions.elementToBeClickable(loginButton));
            button.click();
            logger.info("Login button clicked");
            BaseTest.getExtentTest().info("Login button clicked");
        } catch (Exception e) {
            logger.error("Failed to click login button: " + e.getMessage());
            BaseTest.getExtentTest().fail("Failed to click login button: " + e.getMessage());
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
     * Verify all specified fields are present on the page
     * @return true if all specified fields are found
     */
    public boolean verifyAllSpecifiedFieldsPresent() {
        try {
            boolean emailLabelPresent = driver.findElements(By.xpath("//label[@for='input28']")).size() > 0;
            boolean signInHeadingPresent = driver.findElements(By.xpath("//h2[normalize-space()='Sign In']")).size() > 0;
            boolean pegaLogoPresent = driver.findElements(By.xpath("//img[@aria-label='Pega logo logo']")).size() > 0;
            boolean termsTextPresent = driver.findElements(By.xpath("//div[contains(text(),'By clicking \"Next\" and accessing Pega websites, I ')]")).size() > 0;
            
            logger.info("Field verification - Email Label: " + emailLabelPresent + 
                       ", Sign In Heading: " + signInHeadingPresent + 
                       ", Pega Logo: " + pegaLogoPresent + 
                       ", Terms Text: " + termsTextPresent);
            
            return emailLabelPresent && signInHeadingPresent && pegaLogoPresent && termsTextPresent;
        } catch (Exception e) {
            logger.error("Error verifying specified fields: " + e.getMessage());
            return false;
        }
    }
}
