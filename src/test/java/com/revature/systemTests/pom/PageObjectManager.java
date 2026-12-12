package com.revature.systemTests.pom;

import org.openqa.selenium.WebDriver;

/** One place to create page objects for a browser session. */
public class PageObjectManager {
    private final Login loginPage;
    private final Home homePage;
    private final Registration registrationPage;

    // Constructor initializes all the objects
    public PageObjectManager(WebDriver driver) {
        loginPage = new Login(driver);
        homePage = new Home(driver);
        registrationPage = new Registration(driver);
    }

    // Getters will return the object to be used
    public Login getLoginPage() { return loginPage; }
    public Home getHomePage() { return homePage; }
    public Registration getRegistrationPage() { return registrationPage; }
}
