package com.revature.repositoryTests;

import com.revature.planetarium.entities.Planet;
import com.revature.planetarium.repository.planet.PlanetDaoImp;
import com.revature.utility.Image;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.revature.planetarium.utility.test.Utility.resetTestDatabase;


public class PlanetRepoTests {
    // The planet class object that we will use
    private final PlanetDaoImp planet = new PlanetDaoImp();

    @BeforeEach
    public void setup() {
        // Resetting the database
        try {
            resetTestDatabase();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    // Tests for Planet Creation (TE-63)-------------------------------------------------------------------------------
    @ParameterizedTest
    @CsvFileSource(resources = {"/testData/happyPlanetCreationWithoutImage.csv"}, numLinesToSkip = 1)
    public void happyPlanetCreationWithoutImage(int planetId, String planetName, int ownerId) {
        // Test planet info
        Planet testPlanet = new Planet(planetId, planetName, ownerId);

        try {
            // Calling the method
            var response = planet.createPlanet(testPlanet);

            // Asserting Planet object with assigned planetId returned inside an Optional object
            Assertions.assertInstanceOf(Optional.class, response, "Expected response to be an Optional");
            Assertions.assertTrue(response.isPresent(), "Expected response to contain an element");
            var element = response.get();
            Assertions.assertInstanceOf(Planet.class, element, "Expected response to have a Planet inside the Optional");
            Assertions.assertTrue(element.getPlanetId() > 0, "Expected planetId to be > 0");
        } catch (SQLException e) {
            Assertions.fail("A SQLException occurred. " + e.getMessage());
        }
    }

    @ParameterizedTest
    @CsvFileSource(resources = {"/testData/sadPlanetCreationWithoutImage.csv"}, numLinesToSkip = 1)
    public void sadPlanetCreationWithoutImage(int planetId, String planetName, int ownerId, String message) {
        // Test planet info
        Planet testPlanet = new Planet(planetId, planetName, ownerId);

        // Asserting a SQLException is thrown and the message is correct
        SQLException exception = Assertions.assertThrows(
                SQLException.class,
                () -> planet.createPlanet(testPlanet)
        );
        Assertions.assertTrue(exception.getMessage().contains(message), "Expected SQL error message to contain match");
    }

    @ParameterizedTest
    @CsvFileSource(resources = "/testData/happyPlanetCreationWithImage.csv", numLinesToSkip = 1)
    public void happyPlanetCreationWithImage(int planetId, String planetName, int ownerId, String filename, String type) {
        try {
            // Test planet info
            byte[] image = Image.convertImageToByteArray(filename, type);
            Planet testPlanet = new Planet(planetId, planetName, ownerId, image);

            // Calling the method
            var response = planet.createPlanet(testPlanet);

            // Asserting Planet object with assigned planetId returned inside an Optional object
            Assertions.assertInstanceOf(Optional.class, response, "Expected response to be an Optional");
            Assertions.assertTrue(response.isPresent(), "Expected response to contain an element");
            var element = response.get();
            Assertions.assertInstanceOf(Planet.class, element, "Expected response to have a Planet inside the Optional");
            Assertions.assertTrue(element.getPlanetId() > 0, "Expected planetId to be > 0");
        } catch (IOException e) {
            Assertions.fail("Test Error: something went wrong inputting the image");
        } catch (SQLException e) {
            Assertions.fail("SQLException occurred: " + e.getMessage());
        }
    }

    @Test
    public void sadPlanetCreationWithImage() {
        try {
            // Test planet info
            byte[] image = Image.convertImageToByteArray("GIF-Planet.gif", "gif");
            Planet testPlanet = new Planet(0, "Mandalor", 1, image);

            // Asserting a SQLException is thrown and the message is correct
            SQLException exception = Assertions.assertThrows(
                    SQLException.class,
                    () -> planet.createPlanet(testPlanet)
            );
            Assertions.assertTrue(exception.getMessage().contains("CHECK constraint failed: image_type_check"), "Expected SQL error message to contain match");
        } catch (IOException e) {
            Assertions.fail("Test Error: something went wrong inputting the image");
        }
    }

    // Tests for Planet Retrieval for User (TE-64) ---------------------------------------------------------------------
    @Test
    public void happyPlanetRetrievalForUser() {
        // The id of the owner to test for
        final int OWNER_ID = 1;

        try {
            // Calling the method
            var response = planet.readPlanetsByOwner(OWNER_ID);

            // Asserting Planet objects returned inside a ArrayList object
            Assertions.assertInstanceOf(ArrayList.class, response, "Expected response to be a ArrayList");
            Assertions.assertFalse(response.isEmpty(), "Expected response to have at least one item");
            Assertions.assertInstanceOf(Planet.class, response.getFirst(), "Expected response to have Planet items");
        } catch (SQLException e) {
            Assertions.fail("SQLException occurred. " + e.getMessage());
        }
    }
    @Test
    public void sadPlanetRetrievalForUser() {
        // The id of the owner to test for
        final int OWNER_ID = 103;

        try {
            // Calling the method to test
            var response = planet.readPlanetsByOwner(OWNER_ID);

            // Asserting an empty List object is returned
            Assertions.assertInstanceOf(List.class, response, "Expected response to be a List");
            Assertions.assertTrue(response.isEmpty(), "Expected response to be empty");
        } catch (SQLException e) {
            Assertions.fail("SQLException occurred. " + e.getMessage());
        }
    }

    // Tests for Planet retrieval by name (TE-65)-----------------------------------------------------------------------
    @Test
    public void happyPlanetRetrievalByName() {
        // The name to test for
        final String PLANET_NAME = "Earth";

        try {
            // Calling the method to test
            var response = planet.readPlanet(PLANET_NAME);

            // Asserting an Optional object containing a Planet is returned
            Assertions.assertInstanceOf(Optional.class, response, "Expected response to be an Optional");
            Assertions.assertTrue(response.isPresent(), "Expected response to contain an element");
            Assertions.assertInstanceOf(Planet.class, response.get(), "Expected response to have a Planet inside the Optional");
        } catch (SQLException e) {
            Assertions.fail("SQLException occurred. " + e.getMessage());
        }
    }
    @Test
    public void sadPlanetRetrievalByName() {
        // The name to test for
        final String PLANET_NAME = "Arrakis";

        try {
            // Calling the method to test
            var response = planet.readPlanet(PLANET_NAME);

            // Asserting an empty Optional object is returned
            Assertions.assertInstanceOf(Optional.class, response, "Expected response to be an Optional");
            Assertions.assertTrue(response.isEmpty(), "Expected response to be empty");
        } catch (SQLException e) {
            Assertions.fail("SQLException occurred. " + e.getMessage());
        }
    }

    // Tests for Planet deletion (TE-66)--------------------------------------------------------------------------------
    @Test
    public void happyPlanetDeletion() {
        // The name to test for
        final String PLANET_NAME = "Earth";

        try {
            // Calling the method to test
            var response = planet.deletePlanet(PLANET_NAME);

            // Asserting the response is true
            Assertions.assertTrue(response);
        } catch (SQLException e) {
            Assertions.fail("SQLException occurred. " + e.getMessage());
        }
    }

    @Test
    public void sadPlanetDeletion() {
        // The name to test for
        final String PLANET_NAME = "Cybertron";

        try {
            // Calling the method to test
            var response = planet.deletePlanet(PLANET_NAME);

            // Asserting the response is false
            Assertions.assertFalse(response);
        } catch (SQLException e) {
            Assertions.fail("SQLException occurred. " + e.getMessage());
        }
    }
}
