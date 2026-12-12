package com.revature.planetarium.repository.user;

import com.revature.planetarium.entities.User;

import java.sql.SQLException;
import java.util.Optional;

public interface UserDao {

    Optional<User> createUser(User newUser) throws SQLException;
    Optional<User> findUserByUsername(String username) throws SQLException;
}
