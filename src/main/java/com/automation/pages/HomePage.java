package com.automation.pages;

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
import java.util.List;

/**
 * HomePage Page Object class for https://rahulshettyacademy.com/seleniumPractise/#/
 * This class contains all locators and methods for interacting with elements on the main products page.
 * 
 * @author Automation Framework Team
 * @version 1.0
 */
public class HomePage {

    private static final Logger logger = LogManager.getLogger(HomePage.class);
    private final WebDriver driver;
    private final WebDriverWait wait;
    
    // Page Factory locators
    @FindBy(className = "search-keyword")
    private WebElement searchBox;
    
    @FindBy(className = "search-button")
    private WebElement searchButton;
    
    @FindBy(css = ".brand.greenLogo")
    private WebElement logo;
    
    @FindBy(css = ".cart-icon img")
    private WebElement cartIcon;
    
    @FindBy(css = ".cart-info")
    private WebElement cartInfo;
    
    @FindBy(css = "a.cart-icon")
    private WebElement cartContainer;
    
    @FindBy(css = ".products .product")
    private List<WebElement> allProducts;
    
    @FindBy(css = "header")
    private WebElement headerElement;
    
    @FindBy(css = ".products")
    private WebElement productsContainer;
    
    // Dynamic locators (cannot use @FindBy for dynamic elements)
    private final By productNameLocator = By.cssSelector("h4.product-name");
    private final By productPriceLocator = By.cssSelector("p.product-price");
    private final By addToCartButtonLocator = By.cssSelector("div.product-action button");
    private final By productQuantityLocator = By.cssSelector("div.stepper-input input.quantity");
    private final By incrementButtonLocator = By.cssSelector("a.increment");
    private final By decrementButtonLocator = By.cssSelector("a.decrement");
    
    /**
     * Constructor - Initialize PageFactory elements
     * @param driver WebDriver instance
     */
    public HomePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        PageFactory.initElements(driver, this);
        logger.info("HomePage initialized successfully");
    }
    
    /**
     * Wait for page to load completely
     */
    public void waitForPageToLoad() {
        wait.until(ExpectedConditions.visibilityOf(productsContainer));
        wait.until(ExpectedConditions.visibilityOfAllElements(allProducts));
        logger.info("HomePage loaded successfully");
    }
    
    /**
     * Search for a product using the search box
     * @param searchTerm Product name to search for
     */
    public void searchProduct(String searchTerm) {
        wait.until(ExpectedConditions.elementToBeClickable(searchBox));
        searchBox.clear();
        searchBox.sendKeys(searchTerm);
        logger.info("Searched for product: " + searchTerm);
    }
    
    /**
     * Click the search button
     */
    public void clickSearchButton() {
        wait.until(ExpectedConditions.elementToBeClickable(searchButton));
        searchButton.click();
        logger.info("Search button clicked");
    }
    
    /**
     * Get product element by name
     * @param productName Name of the product
     * @return WebElement of the product
     */
    public WebElement getProductByName(String productName) {
        logger.info("Looking for product: " + productName);
        
        for (WebElement product : allProducts) {
            WebElement productNameElement = product.findElement(productNameLocator);
            String actualProductName = productNameElement.getText().trim();
            
            // Handle cases where product names might have extra text like "- 1 Kg"
            if (actualProductName.toLowerCase().contains(productName.toLowerCase())) {
                logger.info("Found product: " + actualProductName);
                return product;
            }
        }
        
        logger.error("Product not found: " + productName);
        throw new RuntimeException("Product not found: " + productName);
    }
    
    /**
     * Add a specific product to cart
     * @param productName Name of the product to add
     */
    public void addProductToCart(String productName) {
        WebElement product = getProductByName(productName);
        WebElement addToCartButton = product.findElement(addToCartButtonLocator);
        
        wait.until(ExpectedConditions.elementToBeClickable(addToCartButton));
        addToCartButton.click();
        
        // Wait for button text to change to "✓ ADDED"
        wait.until(ExpectedConditions.textToBe(By.cssSelector("div.product-action button"), "✓ ADDED"));
        
        logger.info("Product added to cart: " + productName);
    }
    
    /**
     * Get the add to cart button for a specific product
     * @param productName Name of the product
     * @return WebElement of the add to cart button
     */
    public WebElement getAddToCartButton(String productName) {
        WebElement product = getProductByName(productName);
        return product.findElement(addToCartButtonLocator);
    }
    
    /**
     * Wait for product to be added to cart (button text changes)
     * @param productName Name of the product
     */
    public void waitForProductAddedToCart(String productName) {
        WebElement product = getProductByName(productName);
        WebElement button = product.findElement(addToCartButtonLocator);
        wait.until(ExpectedConditions.textToBe(addToCartButtonLocator, "✓ ADDED"));
        logger.info("Product successfully added to cart: " + productName);
    }
    
    /**
     * Get product price by name
     * @param productName Name of the product
     * @return Price as String
     */
    public String getProductPrice(String productName) {
        WebElement product = getProductByName(productName);
        WebElement priceElement = product.findElement(productPriceLocator);
        String price = priceElement.getText();
        logger.info("Product price for " + productName + ": " + price);
        return price;
    }
    
    /**
     * Increment product quantity
     * @param productName Name of the product
     */
    public void incrementProductQuantity(String productName) {
        WebElement product = getProductByName(productName);
        WebElement incrementButton = product.findElement(incrementButtonLocator);
        
        wait.until(ExpectedConditions.elementToBeClickable(incrementButton));
        incrementButton.click();
        logger.info("Incremented quantity for product: " + productName);
    }
    
    /**
     * Decrement product quantity
     * @param productName Name of the product
     */
    public void decrementProductQuantity(String productName) {
        WebElement product = getProductByName(productName);
        WebElement decrementButton = product.findElement(decrementButtonLocator);
        
        wait.until(ExpectedConditions.elementToBeClickable(decrementButton));
        decrementButton.click();
        logger.info("Decremented quantity for product: " + productName);
    }
    
    /**
     * Get current quantity for a product
     * @param productName Name of the product
     * @return Current quantity as integer
     */
    public int getProductQuantity(String productName) {
        WebElement product = getProductByName(productName);
        WebElement quantityInput = product.findElement(productQuantityLocator);
        String quantity = quantityInput.getAttribute("value");
        logger.info("Current quantity for " + productName + ": " + quantity);
        return Integer.parseInt(quantity);
    }
    
    /**
     * Click on the cart icon
     */
    public void clickCartIcon() {
        wait.until(ExpectedConditions.elementToBeClickable(cartContainer));
        cartContainer.click();
        logger.info("Cart icon clicked");
    }
    
    /**
     * Get cart info text (e.g., "Cart - 2 items")
     * @return Cart info text
     */
    public String getCartInfo() {
        String cartText = cartInfo.getText();
        logger.info("Cart info: " + cartText);
        return cartText;
    }
    
    /**
     * Get the header element (logo + cart section)
     * @return Header WebElement
     */
    public WebElement getHeaderElement() {
        return headerElement;
    }
    
    /**
     * Get the logo element
     * @return Logo WebElement
     */
    public WebElement getLogoElement() {
        return logo;
    }
    
    /**
     * Get the search box element
     * @return Search box WebElement
     */
    public WebElement getSearchBoxElement() {
        return searchBox;
    }
    
    /**
     * Get the products container element
     * @return Products container WebElement
     */
    public WebElement getProductsContainer() {
        return productsContainer;
    }
    
    /**
     * Get all product elements
     * @return List of product WebElements
     */
    public List<WebElement> getAllProducts() {
        return allProducts;
    }
    
    /**
     * Get total number of products displayed
     * @return Number of products
     */
    public int getTotalProductCount() {
        int count = allProducts.size();
        logger.info("Total products displayed: " + count);
        return count;
    }
    
    /**
     * Check if a specific product is displayed
     * @param productName Name of the product
     * @return true if product is displayed, false otherwise
     */
    public boolean isProductDisplayed(String productName) {
        try {
            getProductByName(productName);
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }
    
    /**
     * Get page title
     * @return Page title
     */
    public String getPageTitle() {
        String title = driver.getTitle();
        logger.info("Page title: " + title);
        return title;
    }
    
    /**
     * Get current page URL
     * @return Current page URL
     */
    public String getCurrentUrl() {
        String url = driver.getCurrentUrl();
        logger.info("Current URL: " + url);
        return url;
    }
}