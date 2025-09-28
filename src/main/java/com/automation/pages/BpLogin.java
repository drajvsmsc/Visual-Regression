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


public class BpLogin
{

    private static final Logger logger = LogManager.getLogger(HomePage.class);
    private final WebDriver driver;
    private final WebDriverWait wait;

    public BpLogin(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        PageFactory.initElements(driver, this);
        logger.info("BP login page initialized successfully");
    }

    @FindBy(xpath = "//a[normalize-space()='Log in with your e-mail and password']")
    private WebElement loginWithEmailLink;

    @FindBy(xpath = "//label[@for='input28']")
    private WebElement input28Label;

    @FindBy(xpath = "//h2[normalize-space()='Sign In']")
    private WebElement signInHeader;

    @FindBy(xpath = "//img[@aria-label='Pega logo logo']")
    private WebElement pegaLogoImage;

    @FindBy(xpath = "//div[contains(text(),'By clicking \"Next\" and accessing Pega websites, I ')]")
    private WebElement accessAgreementText;

    @FindBy(xpath = "//a[normalize-space()='Build a Blueprint']")
    private WebElement buildFromBP;


    public void clickBp(){

    }




}
