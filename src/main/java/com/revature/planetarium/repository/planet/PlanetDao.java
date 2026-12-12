package com.revature.planetarium.repository.planet;

import com.revature.planetarium.entities.Planet;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface PlanetDao {

    Optional<Planet> createPlanet(Planet planet) throws SQLException;
    Optional<Planet> readPlanet(String name) throws SQLException;
    List<Planet> readPlanetsByOwner(int ownerId) throws SQLException;
    boolean deletePlanet(String name) throws SQLException;

}
