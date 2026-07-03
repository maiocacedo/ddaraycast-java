package com.ddaraycast.core;

public class GridMap {
    private final int width;
    private final int height;
    private final int[][] grid;

    public GridMap(int width, int height) {
        this.width = width;
        this.height = height;
        this.grid = new int[width][height];
    }
    
    public GridMap(int[][] initialGrid) {
        this.width = initialGrid.length;
        this.height = initialGrid[0].length;
        this.grid = new int[width][height];
        for(int x = 0; x < width; x++) {
            System.arraycopy(initialGrid[x], 0, this.grid[x], 0, height);
        }
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }

    public int getCell(int x, int y) {
        if (isOutOfBounds(x, y)) return 1; // Default to wall out of bounds
        return grid[x][y];
    }

    public void setCell(int x, int y, int value) {
        if (!isOutOfBounds(x, y)) {
            grid[x][y] = value;
        }
    }

    public boolean isWall(int x, int y) {
        return getCell(x, y) > 0;
    }

    private boolean isOutOfBounds(int x, int y) {
        return x < 0 || x >= width || y < 0 || y >= height;
    }
}
