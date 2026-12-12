package com.revature.systemTests.steps;

import static com.revature.systemTests.hooks.Hooks.*;

import com.revature.systemTests.pom.Registration;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.junit.jupiter.api.Assertions.*;

public class RegistrationSteps {
    Registration registration = pages.getRegistrationPage();

    @Given("The navigates to the registration page")
    public void navigateToRegistation() {
        pages.getLoginPage().openLoginPage();
        pages.getLoginPage().navigateToRegistration();
    }

    @When("A user registers with credentials: {string}, {string}")
    public void registrationAttempt(String username, String password) {
        registration.register(username, password);
    }

    @Then("Username validation should be: {string}")
    public void validateUsername(String expected) {
        if (expected.equalsIgnoreCase("valid")) {
            assertEquals("Account created successfully", registration.getAlertText());
        } else {
            assertEquals("Invalid username", registration.getAlertText());
        }
        registration.clearAlertBox();
    }

    @Then("Password validation should be: {string}")
    public void validatePassword(String expected) {
        if (expected.equalsIgnoreCase("valid")) {
            assertEquals("Account created successfully", registration.getAlertText());
        } else {
            assertEquals("Invalid password", registration.getAlertText());
        }
        registration.clearAlertBox();
    }
}
