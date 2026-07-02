package com.ddaraycast.core;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class GridMapTest {

    @Test
    public void testEmptyConstructor() {
        GridMap map = new GridMap(10, 20);
        assertEquals(10, map.getWidth());
        assertEquals(20, map.getHeight());
        
        // Ensure all cells are initialized to 0
        for (int x = 0; x < 10; x++) {
            for (int y = 0; y < 20; y++) {
                assertEquals(0, map.getCell(x, y));
                assertFalse(map.isWall(x, y));
            }
        }
    }

    @Test
    public void testArrayConstructor() {
        int[][] initial = {
            {1, 0, 1},
            {0, 2, 0}
        };
        GridMap map = new GridMap(initial);
        assertEquals(2, map.getWidth());
        assertEquals(3, map.getHeight());
        
        assertEquals(1, map.getCell(0, 0));
        assertEquals(0, map.getCell(0, 1));
        assertEquals(1, map.getCell(0, 2));
        
        assertEquals(0, map.getCell(1, 0));
        assertEquals(2, map.getCell(1, 1));
        assertEquals(0, map.getCell(1, 2));
    }

    @Test
    public void testSetCell() {
        GridMap map = new GridMap(5, 5);
        map.setCell(2, 3, 42);
        assertEquals(42, map.getCell(2, 3));
        assertTrue(map.isWall(2, 3));
    }

    @Test
    public void testOutOfBoundsGetCell() {
        GridMap map = new GridMap(5, 5);
        
        // Out of bounds should return 1
        assertEquals(1, map.getCell(-1, 0));
        assertEquals(1, map.getCell(0, -1));
        assertEquals(1, map.getCell(5, 0));
        assertEquals(1, map.getCell(0, 5));
        
        // Out of bounds should be considered a wall
        assertTrue(map.isWall(-1, 0));
    }

    @Test
    public void testOutOfBoundsSetCell() {
        GridMap map = new GridMap(5, 5);
        
        // This should not throw an exception and should not modify valid cells
        assertDoesNotThrow(() -> map.setCell(-1, -1, 5));
        assertDoesNotThrow(() -> map.setCell(5, 5, 5));
    }
}
