package com.revature.serviceTests;

import com.revature.planetarium.entities.Moon;
import com.revature.planetarium.exceptions.MoonFail;
import com.revature.planetarium.repository.moon.MoonDaoImp;
import com.revature.planetarium.service.moon.MoonServiceImp;
import com.revature.utility.Image;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class MoonServiceTests {
    @Mock
    private MoonDaoImp moonDao;

    @InjectMocks
    private MoonServiceImp moonService;

    // Tests for Moon Creation (TE-79)----------------------------------------------------------------------------------
    @ParameterizedTest
    @CsvFileSource(resources = "/testData/serviceTestData/happyMoonCreation.csv", numLinesToSkip = 1)
    public void happyMoonCreation(String moonName, int ownerId, String filename) {
        try {
            // Initializing test moon
            Moon testMoon = new Moon(0, moonName, ownerId);

            // Adding image if test data has image
            if (filename != null) {
                String image = Image.convertImageToBase64String(filename);
                testMoon.setImageData(image);
            }

            // Mocking readMoon to return an empty Optional since the moon will be new
            Mockito.when(moonDao.readMoon(moonName)).thenReturn(Optional.empty());
            // Mocking createMoon to return a Moon within an Optional (the result when a moon is successfully created in DB)
            Mockito.when(moonDao.createMoon(testMoon)).thenReturn(Optional.of(testMoon));

            // Calling the method to be tested
            var response = moonService.createMoon(testMoon);

            // Asserting the response is true
            Assertions.assertTrue(response, "Expected the return value to be true");
        } catch (IOException e) {
            Assertions.fail("Test Error: Something went wrong when uploading image. " + e.getMessage());
        } catch (SQLException e) {
            Assertions.fail("Test Error: A SQLException occurred. planetDao was not properly stubbed");
        }
    }

    @ParameterizedTest
    @CsvFileSource(resources = "/testData/serviceTestData/sadMoonCreation.csv", numLinesToSkip = 1)
    public void sadMoonCreation(String moonName, int ownerId, String filename, String message) {
        // Checking if moonName is null
        if (moonName == null) {
            moonName = "";
        }

        // Initializing test moon
        Moon testMoon = new Moon(0, moonName, ownerId);

        // Initializing constant of the current owner (used to check if ownerId parameter and OWNER matches)
        final int OWNER = 1;

        try {
            // Adding image if test data has image
            if (filename != null) {
                String image = Image.convertImageToBase64String(filename);
                testMoon.setImageData(image);
            }

            // Mocking readMoon to return an Optional
            Mockito.lenient().when(moonDao.readMoon(moonName)).thenAnswer(invocation -> {
                // Getting the moon name from invocation
                String name = invocation.getArgument(0);

                if (name.equals("Luna")) {
                    Moon luna = new Moon(1, "Luna", 1);
                    return Optional.of(luna);
                } else if (name.equals("Titan")) {
                    Moon titan = new Moon(2, "Titan", 2);
                    return Optional.of(titan);
                } else {
                    return Optional.empty();
                }
            });

            // Calling the method and expecting a MoonFail exception
            MoonFail exception = Assertions.assertThrows(
                    MoonFail.class,
                    () -> moonService.createMoon(testMoon)
            );

            // Asserting the error message is correct
            Assertions.assertEquals(message, exception.getMessage(), "Expected error message to match");
        } catch (IOException e) {
            Assertions.fail("Test Error: Something went wrong when uploading image. " + e.getMessage());
        } catch (SQLException e) {
            Assertions.fail("Test Error: A SQLException occurred. planetDao was not properly stubbed");
        }
    }

    @Test
    public void sadMoonCreation2() {
        // Initializing test moon
        Moon testMoon = new Moon(0, "Yavin IV", 1);

        try {
            // Mocking readMoon to return an empty Optional since the moon will be new
            Mockito.when(moonDao.readMoon("Yavin IV")).thenReturn(Optional.empty());
            // Mocking createMoon to return an empty Optional (simulating something going wrong on the database side)
            Mockito.when(moonDao.createMoon(testMoon)).thenReturn(Optional.empty());

            // Calling the method and expecting a MoonFail exception
            MoonFail exception = Assertions.assertThrows(
                    MoonFail.class,
                    () -> moonService.createMoon(testMoon)
            );

            // Asserting the error message is correct
            Assertions.assertEquals("Failed to create moon", exception.getMessage(), "Expected error message to match");
        } catch (SQLException e) {
            Assertions.fail("A SQLException occurred. " + e.getMessage());
        }
    }

    // Tests for Moon Retrieval for Planet (TE-80)----------------------------------------------------------------------
    @Test
    public void happyMoonRetrievalForPlanet() {
        // Initializing test data
        List<Moon> moons = new ArrayList<>();
        Moon testMoon = new Moon(1, "Luna", 1);
        moons.add(testMoon);

        // Planet ID to test for
        final int PLANET_ID = 1;

        try {
            // Mocking readMoonsByPlanet to return a Moon within an ArrayList
            Mockito.when(moonDao.readMoonsByPlanet(1)).thenReturn(moons);

            // Calling the method
            var response = moonService.selectByPlanet(PLANET_ID);

            // Asserting Moon object is returned inside an ArrayList
            Assertions.assertInstanceOf(ArrayList.class, response, "Expected response to be an ArrayList");
            Assertions.assertFalse(response.isEmpty(), "Expected response to contain an element");
            Assertions.assertInstanceOf(Moon.class, response.getFirst(), "Expected response to contain Moon objects");
        } catch (SQLException e) {
            Assertions.fail("A SQLException occurred. Planet DAO was not properly stubbed.");
        }
    }

    @Test
    public void sadMoonRetrievalForPlanet() {
        // Planet ID to test for
        final int PLANET_ID = 103;

        try {
            // Mocking readMoonsByPlanet to return an empty List
            Mockito.when(moonDao.readMoonsByPlanet(PLANET_ID)).thenReturn(List.of());

            // Calling the method
            var response = moonService.selectByPlanet(PLANET_ID);

            // Asserting an empty List object returned
            Assertions.assertInstanceOf(List.class, response, "Expected response to be a List");
            Assertions.assertTrue(response.isEmpty(), "Expected response to be empty List");
        } catch (SQLException e) {
            Assertions.fail("A SQLException occurred. Planet DAO was not properly stubbed.");
        }
    }

    // Tests for Moon Deletion (TE-81)----------------------------------------------------------------------------------
    @Test
    public void happyMoonDeletion() {
        // Initializing test data
        final String MOON_NAME = "Luna";

        try {
            // Mocking deleteMoon to return true (simulating the moon has successfully been deleted)
            Mockito.when(moonDao.deleteMoon(MOON_NAME)).thenReturn(true);

            // Calling the method
            var response = moonService.deleteMoon(MOON_NAME);

            // Asserting the response is true
            Assertions.assertTrue(response, "Expected response to be true");
        } catch (SQLException e) {
            Assertions.fail("A SQLException occurred. Planet DAO was not properly stubbed.");
        }
    }

    // This tests for moon name not existing or not the correct owner
    @ParameterizedTest
    @CsvSource({"K-32, Could not delete the moon", "Titan, Invalid planet identifier"})
    public void sadMoonDeletion1(String moonName, String message) {
        // Initializing moon data

        try {
            // Mocking deleteMoon to return false (simulating the moon has not been deleted)
            Mockito.when(moonDao.deleteMoon(moonName)).thenReturn(false);

            MoonFail exception = Assertions.assertThrows(
                    MoonFail.class,
                    () -> moonService.deleteMoon(moonName)
            );

            Assertions.assertEquals(message, exception.getMessage(), "Expected message to match");
        } catch (SQLException e) {
            Assertions.fail("A SQLException occurred. Planet DAO was not properly stubbed.");
        }
    }

    // This tests for DAO not returning true
    @Test
    public void sadMoonDeletion2() {
        // Initializing test data
        final String MOON_NAME = "Luna";

        try {
            // Mocking deleteMoon to return false (simulating the moon has not been deleted)
            Mockito.when(moonDao.deleteMoon(MOON_NAME)).thenReturn(false);

            MoonFail exception = Assertions.assertThrows(
                    MoonFail.class,
                    () -> moonService.deleteMoon(MOON_NAME)
            );

            Assertions.assertEquals("Could not delete the moon", exception.getMessage(), "Expected message to match");
        } catch (SQLException e) {
            Assertions.fail("A SQLException occurred. Planet DAO was not properly stubbed.");
        }
    }
}
