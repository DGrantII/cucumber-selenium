package com.revature.steps;

import static com.revature.hooks.Hooks.*;

import com.revature.pom.Home;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.junit.jupiter.api.Assertions.*;

public class MoonSteps {
    Home home = pages.getHomePage();

    // Logging in is covered in PlanetSteps

    @When("User submits moon {string}")
    public void enterMoon(String name) {
        home.selectOption("moon");
        home.enterMoonInfo(name, "1");
        home.submitForm();
    }

    @When("User submits moon {string} under planet {string}")
    public void enterMoonUnderPlanet(String moon, String planet) {
        String id = home.getIDofPlanet(planet);
        home.selectOption("moon");
        if (id.equals("-1")) {
            home.enterMoonInfo(moon, "-1"); // Should fail test
        } else {
            home.enterMoonInfo(moon, id);
        }
        home.submitForm();
    }

    // Validating the moon exists is covered in PlanetSteps

    @When("User submits moon {string} with image {string}")
    public void enterPlanetWithImage(String name, String path) {
        home.selectOption("moon");
        home.enterMoonInfo(name, "1", path);
        home.submitForm();
    }


    @When("User deletes moon {string}")
    public void deleteMoon(String name) {
        home.selectOption("moon");
        home.enterCelestialBodyToDelete(name);
        home.deleteCelestialBody();
    }
}
