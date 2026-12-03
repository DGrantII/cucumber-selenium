package com.revature.pom;

import org.openqa.selenium.Alert;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class Registration {
    // Initializing driver and alert object
    private WebDriver driver;
    private Alert alert;

    @FindBy(id = "usernameInput")
    private WebElement usernameInput;
    @FindBy(id = "passwordInput")
    private WebElement passwordInput;
    @FindBy(css = "form#loginForm input[type='submit']")
    private WebElement submitButton;
    @FindBy(linkText = "login")
    private WebElement loginLink;

    /**
     * Constructor to initialize the driver
     * @param driver the WebDriver used by the entire test suite
     */
    public Registration(WebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    private void enterUsername(String username) { usernameInput.sendKeys(username);}
    private void enterPassword(String password) { passwordInput.sendKeys(password);}
    private void clickSubmit() { submitButton.click();}

    /**
     * Method to simulate a registration attempt
     * @param username the username to be entered
     * @param password the password to be entered
     */
    public void register(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickSubmit();
    }

    /**
     * Method to get the text shown in the alert box
     * @return The text in the alert box
     */
    public String getAlertText() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(2));
        alert = wait.until(ExpectedConditions.alertIsPresent());
        return alert.getText();
    }

    /**
     * Method to clear the alert box away
     */
    public void clearAlertBox() { alert.accept(); }
}


