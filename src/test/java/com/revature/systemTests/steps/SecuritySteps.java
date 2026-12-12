package com.revature.systemTests.steps;

import static com.revature.systemTests.hooks.Hooks.*;

import com.revature.systemTests.pom.Home;
import com.revature.systemTests.pom.Login;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.junit.jupiter.api.Assertions.*;

public class SecuritySteps {
    Login login = pages.getLoginPage();
    Home home = pages.getHomePage();

    @Given("The user is on the login page")
    public void the_user_is_on_the_login_page() {
        login.openLoginPage();
    }

    @When("The user logs in with credentials: {string}, {string}")
    public void the_user_logs_in_with_credentials(String username, String password) {
        login.login(username, password);
    }

    @Then("The password should not be visible in the DOM: {string}")
    public void the_password_should_not_be_visible_in_the_dom(String password) {
        home.waitForPageToLoad();
        assertFalse(home.isPlainTextPasswordInDOM(password));
        home.logout();
    }

    @Then("Other user resources should not be visible: {string}")
    public void other_user_resources_should_not_be_visible(String planet) {
        assertFalse(home.doesCelestialBodyExist(planet));
        home.logout();
    }

    @When("The user attempts to access planetarium without logging in")
    public void the_user_attempts_to_access_planetarium_without_logging_in() {
        login.unauthorizedNavigateToPlanetarium();
    }
    @Then("Login page should be displayed")
    public void login_page_should_be_displayed() {
        assertAll(
                "Grouped Assertions",
                () -> assertEquals("Planetarium Login", driver.getTitle()),
                () -> assertTrue(login.isFormDisplayed())
        );
    }

    @Then("The user should still be on the login page")
    public void the_user_should_still_be_on_the_login_page() {
        assertEquals("Invalid credentials", login.getAlertText());
        login.clearAlertBox();
    }

    @When("User refreshes page")
    public void user_refreshes_page() {
        home.refreshPage();
    }

    @When("User opens new tab")
    public void user_opens_new_tab() {
        home.openNewHomepageTab();
    }

    @Then("Homepage and content should be displayed with username: {word}")
    public void homepage_and_content_should_be_displayed(String username) {
        assertAll(
                "Asserting both page and content are displayed",
                () -> assertTrue(home.isHomepageDisplayed()),
                () -> assertTrue(home.isPersonalContentDisplayed(username))
        );
        home.closeTabAndReturn();
    }
}
