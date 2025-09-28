package com.automation.tests;

import com.automation.base.BaseTest;
import com.automation.pages.HomePage;
import com.automation.utils.VisualTestUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.HashSet;
import java.util.Set;

/**
 * VisualRegressionTests class contains all visual testing scenarios using Ashot library.
 * This class implements the specified test cases for the GreenKart e-commerce application.
 * 
 * Test Scenarios:
 * 1. Full Homepage Layout Validation
 * 2. Header Element Visual Validation  
 * 3. Product State Change Validation (Add to Cart)
 * 4. Page Validation with Ignored Elements
 * 
 * @author Automation Framework Team
 * @version 1.0
 */
public class VisualRegressionTests extends BaseTest {
    
    private static final Logger logger = LogManager.getLogger(VisualRegressionTests.class);
    private HomePage homePage;
    private WebDriverWait wait;
    
    @BeforeMethod
    public void setUpTest() {
        homePage = new HomePage(getDriver());
        wait = new WebDriverWait(getDriver(), Duration.ofSeconds(10));
        
        // Wait for page to load completely before starting visual tests
        homePage.waitForPageToLoad();
        
        // Add small delay to ensure all animations/transitions are complete
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        logger.info("Visual regression test setup completed");
        getExtentTest().info("Visual regression test setup completed - Page loaded successfully");
    }
    
    /**
     * Test Case 1: Full Homepage Validation
     * Description: Verify the static layout of the homepage
     * 
     * Steps:
     * 1. Navigate to the base URL (done in BaseTest setup)
     * 2. Wait for page and product grid to be fully loaded
     * 3. Take full page screenshot and compare with baseline
     * 
     * Expected Result: The current homepage view matches the baseline image
     */
    @Test(priority = 1, description = "Validate full homepage layout against baseline")
    public void testFullHomepageValidation() {
        logger.info("Starting Test Case 1: Full Homepage Validation");
        getExtentTest().info("Test Case 1: Full Homepage Validation - Starting visual comparison");
        
        try {
            // Ensure page is fully loaded
            Assert.assertTrue(homePage.getTotalProductCount() > 0, 
                            "Products should be loaded on the homepage");
            
            // Take full page screenshot and compare with baseline
            boolean isVisualMatch = VisualTestUtils.takeAndCompareSnapshot(
                getDriver(), "HomePage_Layout");
            
            Assert.assertTrue(isVisualMatch, 
                            "Homepage layout should match the baseline image");
            
            logger.info("Test Case 1: Full Homepage Validation - PASSED");
            getExtentTest().pass("Full homepage layout matches baseline image successfully");
            
        } catch (Exception e) {
            logger.error("Test Case 1: Full Homepage Validation - FAILED", e);
            getExtentTest().fail("Full homepage validation failed: " + e.getMessage());
            Assert.fail("Full homepage validation failed: " + e.getMessage());
        }
    }
    
    /**
     * Test Case 2: Specific Element Validation (Header)
     * Description: Ensure the header section remains visually consistent
     * 
     * Steps:
     * 1. Navigate to the base URL (done in BaseTest setup)
     * 2. Locate the main header WebElement
     * 3. Take screenshot of header element and compare with baseline
     * 
     * Expected Result: The header element's appearance matches its baseline
     */
    @Test(priority = 2, description = "Validate header element visual consistency")
    public void testHeaderElementValidation() {
        logger.info("Starting Test Case 2: Header Element Validation");
        getExtentTest().info("Test Case 2: Header Element Validation - Starting visual comparison");
        
        try {
            // Get the header element
            WebElement headerElement = homePage.getHeaderElement();
            Assert.assertNotNull(headerElement, "Header element should be present");
            
            // Take screenshot of header element and compare with baseline
            boolean isVisualMatch = VisualTestUtils.takeAndCompareElementSnapshot(
                getDriver(), headerElement, "Main_Header");
            
            Assert.assertTrue(isVisualMatch, 
                            "Header element should match the baseline image");
            
            logger.info("Test Case 2: Header Element Validation - PASSED");
            getExtentTest().pass("Header element matches baseline image successfully");
            
        } catch (Exception e) {
            logger.error("Test Case 2: Header Element Validation - FAILED", e);
            getExtentTest().fail("Header element validation failed: " + e.getMessage());
            Assert.fail("Header element validation failed: " + e.getMessage());
        }
    }
    
    /**
     * Test Case 3: Element State Change Validation
     * Description: Verify visual change of product card after adding item to cart
     * 
     * Steps:
     * 1. Navigate to the base URL (done in BaseTest setup)
     * 2. Locate the "Carrot" product card
     * 3. Click its "ADD TO CART" button
     * 4. Wait for button text to change to "✔ ADDED"
     * 5. Take screenshot of product card and compare with baseline
     * 
     * Expected Result: The product card's state (with updated button) matches baseline
     */
    @Test(priority = 3, description = "Validate product state change after adding to cart")
    public void testProductStateChangeValidation() {
        logger.info("Starting Test Case 3: Product State Change Validation");
        getExtentTest().info("Test Case 3: Product State Change Validation - Starting test");
        
        String productName = "Carrot";
        
        try {
            // Verify product is available
            Assert.assertTrue(homePage.isProductDisplayed(productName), 
                            productName + " product should be displayed on the homepage");
            
            // Get initial product element for reference
            WebElement productElement = homePage.getProductByName(productName);
            Assert.assertNotNull(productElement, productName + " product element should be found");
            
            getExtentTest().info("Found " + productName + " product, adding to cart...");
            
            // Add product to cart
            homePage.addProductToCart(productName);
            
            // Wait for state change - button text should change to "✔ ADDED"
            homePage.waitForProductAddedToCart(productName);
            
            // Small delay to ensure UI has updated completely
            Thread.sleep(1000);
            
            // Get updated product element after state change
            WebElement updatedProductElement = homePage.getProductByName(productName);
            
            getExtentTest().info(productName + " added to cart successfully, capturing visual state");
            
            // Take screenshot of the updated product card and compare with baseline
            boolean isVisualMatch = VisualTestUtils.takeAndCompareElementSnapshot(
                getDriver(), updatedProductElement, "Carrot_Added_To_Cart");
            
            Assert.assertTrue(isVisualMatch, 
                            productName + " product card with added state should match baseline");
            
            logger.info("Test Case 3: Product State Change Validation - PASSED");
            getExtentTest().pass(productName + " product state change matches baseline successfully");
            
        } catch (Exception e) {
            logger.error("Test Case 3: Product State Change Validation - FAILED", e);
            getExtentTest().fail("Product state change validation failed: " + e.getMessage());
            Assert.fail("Product state change validation failed: " + e.getMessage());
        }
    }
    
    /**
     * Test Case 4: Page Validation with Ignored Element
     * Description: Validate full page while ignoring potentially dynamic elements
     * 
     * Steps:
     * 1. Navigate to the base URL (done in BaseTest setup)
     * 2. Define elements to ignore (search input field)
     * 3. Take full page screenshot ignoring specified elements
     * 4. Compare with baseline
     * 
     * Expected Result: Page matches baseline, ignoring visual differences in search box
     */
    @Test(priority = 4, description = "Validate page with ignored dynamic elements")
    public void testPageValidationWithIgnoredElements() {
        logger.info("Starting Test Case 4: Page Validation with Ignored Elements");
        getExtentTest().info("Test Case 4: Page Validation with Ignored Elements - Starting test");
        
        try {
            // Define elements to ignore during comparison
            Set<By> elementsToIgnore = new HashSet<>();
            elementsToIgnore.add(By.className("search-keyword")); // Search input field
            
            // Optional: Add more elements to ignore if needed
            // elementsToIgnore.add(By.className("some-dynamic-element"));
            
            getExtentTest().info("Defined elements to ignore: search input field");
            
            // Take full page screenshot while ignoring specified elements
            boolean isVisualMatch = VisualTestUtils.takeAndCompareSnapshotWithIgnoredElements(
                getDriver(), "HomePage_No_Search", elementsToIgnore);
            
            Assert.assertTrue(isVisualMatch, 
                            "Homepage should match baseline while ignoring search element");
            
            logger.info("Test Case 4: Page Validation with Ignored Elements - PASSED");
            getExtentTest().pass("Page validation with ignored elements completed successfully");
            
        } catch (Exception e) {
            logger.error("Test Case 4: Page Validation with Ignored Elements - FAILED", e);
            getExtentTest().fail("Page validation with ignored elements failed: " + e.getMessage());
            Assert.fail("Page validation with ignored elements failed: " + e.getMessage());
        }
    }
    
    /**
     * Bonus Test Case: Multiple Products State Validation
     * Description: Add multiple products to cart and validate the overall cart state
     * This demonstrates more complex visual testing scenarios
     */
    @Test(priority = 5, description = "Validate multiple products added to cart state")
    public void testMultipleProductsCartValidation() {
        logger.info("Starting Bonus Test: Multiple Products Cart Validation");
        getExtentTest().info("Bonus Test: Multiple Products Cart Validation - Starting test");
        
        String[] productsToAdd = {"Brocolli", "Cauliflower", "Cucumber"};
        
        try {
            // Add multiple products to cart
            for (String productName : productsToAdd) {
                if (homePage.isProductDisplayed(productName)) {
                    homePage.addProductToCart(productName);
                    homePage.waitForProductAddedToCart(productName);
                    Thread.sleep(500); // Small delay between additions
                    getExtentTest().info("Added " + productName + " to cart");
                }
            }
            
            // Wait for all state changes to complete
            Thread.sleep(2000);
            
            // Take screenshot of the entire products area with multiple items added
            WebElement productsContainer = homePage.getProductsContainer();
            boolean isVisualMatch = VisualTestUtils.takeAndCompareElementSnapshot(
                getDriver(), productsContainer, "Products_Multiple_Added");
            
            Assert.assertTrue(isVisualMatch, 
                            "Products container with multiple items should match baseline");
            
            logger.info("Bonus Test: Multiple Products Cart Validation - PASSED");
            getExtentTest().pass("Multiple products cart state validation completed successfully");
            
        } catch (Exception e) {
            logger.error("Bonus Test: Multiple Products Cart Validation - FAILED", e);
            getExtentTest().fail("Multiple products cart validation failed: " + e.getMessage());
            Assert.fail("Multiple products cart validation failed: " + e.getMessage());
        }
    }
    
    /**
     * Bonus Test Case: Logo Element Validation
     * Description: Validate the logo element specifically
     * This demonstrates element-specific visual testing
     */
    @Test(priority = 6, description = "Validate logo element visual consistency")
    public void testLogoElementValidation() {
        logger.info("Starting Bonus Test: Logo Element Validation");
        getExtentTest().info("Bonus Test: Logo Element Validation - Starting visual comparison");
        
        try {
            // Get the logo element
            WebElement logoElement = homePage.getLogoElement();
            Assert.assertNotNull(logoElement, "Logo element should be present");
            
            // Take screenshot of logo element and compare with baseline
            boolean isVisualMatch = VisualTestUtils.takeAndCompareElementSnapshot(
                getDriver(), logoElement, "Logo_Element");
            
            Assert.assertTrue(isVisualMatch, 
                            "Logo element should match the baseline image");
            
            logger.info("Bonus Test: Logo Element Validation - PASSED");
            getExtentTest().pass("Logo element matches baseline image successfully");
            
        } catch (Exception e) {
            logger.error("Bonus Test: Logo Element Validation - FAILED", e);
            getExtentTest().fail("Logo element validation failed: " + e.getMessage());
            Assert.fail("Logo element validation failed: " + e.getMessage());
        }
    }
}