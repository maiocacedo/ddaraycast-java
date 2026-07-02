package com.ddaraycast.core;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class DDAAlgorithmTest {
    @Test
    public void testHorizontalRayHit() {
        GridMap map = new GridMap(10, 10);
        map.setCell(5, 2, 1);
        
        // Ray starts at (2.5, 2.5), pointing right (angle 0)
        RayResult result = DDAAlgorithm.castRay(map, 2.5, 2.5, 0);
        
        assertTrue(result.hitWall());
        assertTrue(result.hitVertical());
        assertEquals(5.0, result.hitX(), 0.001);
        assertEquals(2.5, result.hitY(), 0.001);
        assertEquals(5, result.mapX());
        assertEquals(2, result.mapY());
        assertEquals(2.5, result.distance(), 0.001);
    }
    
    @Test
    public void testVerticalRayHit() {
        GridMap map = new GridMap(10, 10);
        map.setCell(2, 5, 1);
        
        // Ray starts at (2.5, 2.5), pointing down (angle PI/2)
        RayResult result = DDAAlgorithm.castRay(map, 2.5, 2.5, Math.PI / 2);
        
        assertTrue(result.hitWall());
        assertFalse(result.hitVertical());
        assertEquals(2.5, result.hitX(), 0.001);
        assertEquals(5.0, result.hitY(), 0.001);
        assertEquals(2, result.mapX());
        assertEquals(5, result.mapY());
        assertEquals(2.5, result.distance(), 0.001);
    }
    
    @Test
    public void testNoHit() {
        GridMap map = new GridMap(200, 200);
        
        RayResult result = DDAAlgorithm.castRay(map, 2.5, 2.5, 0);
        
        assertFalse(result.hitWall());
        assertEquals(DDAAlgorithm.MAX_DISTANCE, result.distance(), 0.001);
    }
}
