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


public class BpPagetests extends BaseTest {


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



}
