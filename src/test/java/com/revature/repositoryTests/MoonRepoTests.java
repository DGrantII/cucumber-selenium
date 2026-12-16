package com.revature.repositoryTests;

import com.revature.planetarium.entities.Moon;
import com.revature.planetarium.repository.moon.MoonDaoImp;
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

public class MoonRepoTests {
    // The moon class object that we will use
    private final MoonDaoImp moon = new MoonDaoImp();

    @BeforeEach
    public void setup() {
        // Resetting the database
        try {
            resetTestDatabase();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    // Tests for Moon Creation (TE-67)----------------------------------------------------------------------------------
    @ParameterizedTest
    @CsvFileSource(resources = "/testData/happyMoonCreationWithoutImage.csv", numLinesToSkip = 1)
    public void happyMoonCreationWithoutImage(int moonId, String moonName, int ownerId) {
        // Test moon info
        Moon testMoon = new Moon(moonId, moonName, ownerId);

        try {
            // Calling the method
            var response = moon.createMoon(testMoon);

            // Asserting Moon object returned with assigned moonId inside an Optional object
            Assertions.assertInstanceOf(Optional.class, response, "Expected response to be an Optional");
            Assertions.assertTrue(response.isPresent(), "Expected response to contain an element");
            var element = response.get();
            Assertions.assertInstanceOf(Moon.class, element, "Expected response to have a Moon inside the Optional");
            Assertions.assertTrue(element.getMoonId() > 0, "Expected moonId to be > 0");
        } catch (SQLException e) {
            Assertions.fail("A SQLException occurred. " + e.getMessage());
        }
    }

    @ParameterizedTest
    @CsvFileSource(resources = "/testData/sadMoonCreationWithoutImage.csv", numLinesToSkip = 1)
    public void sadMoonCreationWithoutImage(int moonId, String moonName, int ownerId, String message) {
        // Test moon info
        Moon testMoon = new Moon(moonId, moonName, ownerId);

        // Asserting a SQLException is thrown and the message is correct
        SQLException exception = Assertions.assertThrows(
                SQLException.class,
                () -> moon.createMoon(testMoon)
        );
        Assertions.assertTrue(exception.getMessage().contains(message), "Expected SQL error message to contain match");
    }

    @ParameterizedTest
    @CsvFileSource(resources = "/testData/happyMoonCreationWithImage.csv", numLinesToSkip = 1)
    public void happyPlanetCreationWithImage(int moonId, String moonName, int ownerId, String filename, String type) {
        try {
            // Test moon info
            byte[] image = Image.convertImageToByteArray(filename, type);
            Moon testMoon = new Moon(moonId, moonName, ownerId, image);

            // Calling the method
            var response = moon.createMoon(testMoon);

            // Asserting Moon object returned with assigned moonId inside an Optional object
            Assertions.assertInstanceOf(Optional.class, response, "Expected response to be an Optional");
            Assertions.assertTrue(response.isPresent(), "Expected response to contain an element");
            var element = response.get();
            Assertions.assertInstanceOf(Moon.class, element, "Expected response to have a Moon inside the Optional");
            Assertions.assertTrue(element.getMoonId() > 0, "Expected moonId to be > 0");
        } catch (IOException e) {
            Assertions.fail("Test Error: something went wrong inputting the image");
        } catch (SQLException e) {
            Assertions.fail("SQLException occurred: " + e.getMessage());
        }
    }

    @Test
    public void sadMoonCreationWithImage() {
        try {
            // Test planet info
            byte[] image = Image.convertImageToByteArray("GIF-Moon.gif", "gif");
            Moon testMoon = new Moon(0, "Andor", 1, image);

            // Asserting a SQLException is thrown and the message is correct
            SQLException exception = Assertions.assertThrows(
                    SQLException.class,
                    () -> moon.createMoon(testMoon)
            );
            Assertions.assertTrue(exception.getMessage().contains("CHECK constraint failed: image_type_check"), "Expected SQL error message to contain match");
        } catch (IOException e) {
            Assertions.fail("Test Error: something went wrong inputting the image");
        }
    }

    // Tests for Moon Retrieval for Planet (TE-68)----------------------------------------------------------------------
    @Test
    public void happyMoonRetrievalForPlanet() {
        // The id of the planet to test for
        final int PLANET_ID = 1;

        try {
            // Calling the method to test
            var response = moon.readMoonsByPlanet(PLANET_ID);

            // Asserting Moon objects returned inside a ArrayList object
            Assertions.assertInstanceOf(ArrayList.class, response, "Expected response to be an ArrayList");
            Assertions.assertFalse(response.isEmpty(), "Expected response to have at least one item");
            Assertions.assertInstanceOf(Moon.class, response.getFirst(), "Expected response to have Moon items");
        } catch (SQLException e) {
            Assertions.fail("SQLException occurred. " + e.getMessage());
        }
    }

    @Test
    public void sadMoonRetrievalForPlanet() {
        // The id of the planet to test for
        final int PLANET_ID = 1002;

        try {
            // Calling the method to test
            var response = moon.readMoonsByPlanet(PLANET_ID);

            // Asserting empty List object is returned
            Assertions.assertInstanceOf(List.class, response, "Expected response to be a List");
            Assertions.assertTrue(response.isEmpty(), "Expected response to be empty");
        } catch (SQLException e) {
            Assertions.fail("SQLException occurred. " + e.getMessage());
        }
    }

    // Tests for Moon retrieval by name (TE-69)-------------------------------------------------------------------------
    @Test
    public void happyMoonRetrievalByName() {
        // The name to test for
        final String MOON_NAME = "Luna";

        try {
            // Calling the method to test
            var response = moon.readMoon(MOON_NAME);

            // Asserting an Optional object containing a Moon is returned
            Assertions.assertInstanceOf(Optional.class, response, "Expected response to be an Optional");
            Assertions.assertTrue(response.isPresent(), "Expected response to contain an element");
            Assertions.assertInstanceOf(Moon.class, response.get(), "Expected response to have a Moon inside the Optional");
        } catch (SQLException e) {
            Assertions.fail("SQLException occurred. " + e.getMessage());
        }
    }

    @Test
    public void sadMoonRetrievalByName() {
        // The name to test for
        final String MOON_NAME = "Endor";

        try {
            // Calling the method to test
            var response = moon.readMoon(MOON_NAME);

            // Asserting an empty Optional object is returned
            Assertions.assertInstanceOf(Optional.class, response, "Expected response to be an Optional");
            Assertions.assertTrue(response.isEmpty(), "Expected response to be empty");
        } catch (SQLException e) {
            Assertions.fail("SQLException occurred. " + e.getMessage());
        }
    }

    // Tests for Moon deletion (TE-70)----------------------------------------------------------------------------------
    @Test
    public void happyMoonDeletion() {
        // The name to test for
        final String MOON_NAME = "Luna";

        try {
            // Calling the method to test
            var response = moon.deleteMoon(MOON_NAME);

            // Asserting the response is true
            Assertions.assertTrue(response);
        } catch (SQLException e) {
            Assertions.fail("SQLException occurred. " + e.getMessage());
        }
    }

    @Test
    public void sadMoonDeletion() {
        // The name to test for
        final String MOON_NAME = "Pandora";

        try {
            // Calling the method to test
            var response = moon.deleteMoon(MOON_NAME);

            // Asserting the response is false
            Assertions.assertFalse(response);
        } catch (SQLException e) {
            Assertions.fail("SQLException occurred. " + e.getMessage());
        }
    }
}
