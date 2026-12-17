package com.revature.serviceTests;

import com.revature.planetarium.entities.User;
import com.revature.planetarium.exceptions.UserFail;
import com.revature.planetarium.repository.user.UserDaoImp;
import com.revature.planetarium.service.user.UserServiceImp;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.sql.SQLException;
import java.util.Optional;

public class UserServiceTests {
    // Mocking the UserDaoImp so that the database isn't actually updated
    @Mock
    private UserDaoImp userDao;

    // The class that we are testing
    @InjectMocks
    private UserServiceImp userService;

    // Used to avoid a NullPointerException
    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    // Tests for User Creation (TE-74)----------------------------------------------------------------------------------
    @ParameterizedTest
    @CsvFileSource(resources = "/testData/happyUserCreation.csv", numLinesToSkip = 1)
    public void happyUserCreation(int id, String username, String password) {
        // Initializing test user
        User newUser = new User(id, username, password);

        try {
            // Mocking findUserByUsername to return an empty Optional since the user is new
            Mockito.when(userDao.findUserByUsername(username)).thenReturn(Optional.empty());
            // Mocking createUser to return a User within an Optional
            Mockito.when(userDao.createUser(newUser)).thenReturn(Optional.of(newUser));

            // Calling the method to test
            var response = userService.createUser(newUser);

            // Asserting the message is correct
            Assertions.assertEquals("User created successfully", response, "Expected success message to be correct");
        } catch (SQLException e) {
            Assertions.fail("A SQLException occurred. " + e.getMessage());
        }

    }

    @ParameterizedTest
    @CsvFileSource(resources = "/testData/serviceTestData/sadUserCreation.csv", numLinesToSkip = 1)
    public void sadUserCreation(int id, String username, String password, String errorMessage) {
        // Initializing test user
        User newUser = new User(id, username, password);

        try {
            // Mocking findUserByUsername to return an empty Optional since the user is new
            if (username != null && username.equals("Batman")) {
                // Unless its Batman which should exist
                Mockito.when(userDao.findUserByUsername("Batman")).thenReturn(Optional.of(newUser));
            } else {
                Mockito.when(userDao.findUserByUsername(username)).thenReturn(Optional.empty());
            }

            // Calling the method and expecting a UserFail exception
            UserFail exception = Assertions.assertThrows(
                    UserFail.class,
                    () -> userService.createUser(newUser)
            );

            // Asserting the error message is correct
            Assertions.assertEquals(errorMessage, exception.getMessage(), "Expected error message to match");
        } catch (SQLException e) {
            Assertions.fail("A SQLException occurred. " + e.getMessage());
        }
    }

    // Tests for Authentication (TE-75)---------------------------------------------------------------------------------
    @Test
    public void happyAuthenticate() {
        // Initializing test user
        User testUser = new User(0, "Batman", "Iamthenight1939");

        try {
            // Mocking findUserByUsername to return a User within an Optional
            Mockito.when(userDao.findUserByUsername("Batman")).thenReturn(Optional.of(testUser));

            // Calling the method to test
            var response = userService.authenticate(testUser);

            // Asserting User object returned within an Optional and the password field unset
            Assertions.assertInstanceOf(User.class, response, "Expected response to be a User");
            Assertions.assertEquals(0, response.getId(), "Expected the ID to be set");
            Assertions.assertEquals("Batman", response.getUsername(), "Expected the username to match");
            Assertions.assertNull(response.getPassword(), "Expected the password to be unset");
        } catch (SQLException e) {
            Assertions.fail("A SQLException occurred. " + e.getMessage());
        }
    }

    @Test
    public void sadUsernameAuthenticate() {
        // Initializing test user
        User testUser = new User(0, "Matban", "Iamthenight1939");

        try {
            // Mocking findUserByUsername to return an empty Optional
            Mockito.when(userDao.findUserByUsername("Matban")).thenReturn(Optional.empty());

            // Calling the method and expecting a UserFail exception
            UserFail exception = Assertions.assertThrows(
                    UserFail.class,
                    () -> userService.authenticate(testUser)
            );
            // Asserting the error message is correct
            Assertions.assertEquals("Invalid credentials", exception.getMessage(), "Expected error message to match");
        } catch (SQLException e) {
            Assertions.fail("A SQLException occurred. " + e.getMessage());
        }
    }

    @Test
    public void sadPasswordAuthenticate() {
        // Initializing test user
        User testUser = new User(0, "Batman", "Iamthekite1939");
        User actualUser = new User(0, "Batman", "Iamthenight1939");

        try {
            // Mocking findUserByUsername to return an empty Optional
            Mockito.when(userDao.findUserByUsername("Batman")).thenReturn(Optional.of(actualUser));

            // Calling the method and expecting a UserFail exception
            UserFail exception = Assertions.assertThrows(
                    UserFail.class,
                    () -> userService.authenticate(testUser)
            );
            // Asserting the error message is correct
            Assertions.assertEquals("Invalid credentials", exception.getMessage(), "Expected error message to match");
        } catch (SQLException e) {
            Assertions.fail("A SQLException occurred. " + e.getMessage());
        }
    }
}