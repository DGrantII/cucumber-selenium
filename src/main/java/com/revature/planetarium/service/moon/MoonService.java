package com.revature.planetarium.service.moon;

import com.revature.planetarium.entities.Moon;

import java.util.List;

public interface MoonService {
    
    boolean createMoon(Moon moon);
    List<Moon> selectByPlanet(int planetId);
    boolean deleteMoon(String name);

}
