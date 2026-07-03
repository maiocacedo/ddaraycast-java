package com.ddaraycast.rendering;

import com.ddaraycast.core.GridMap;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class GridRenderer {
    
    public static void draw(GraphicsContext gc, GridMap map) {
        double tileSize = RendererConfig.TILE_SIZE;
        
        // Background
        gc.setFill(RendererConfig.COLOR_BG);
        gc.fillRect(0, 0, map.getWidth() * tileSize, map.getHeight() * tileSize);

        // Draw Walls and Grid Lines
        for (int y = 0; y < map.getHeight(); y++) {
            for (int x = 0; x < map.getWidth(); x++) {
                if (map.isWall(x, y)) {
                    gc.setFill(RendererConfig.COLOR_WALL);
                    gc.fillRect(x * tileSize, y * tileSize, tileSize, tileSize);
                }
                
                gc.setStroke(RendererConfig.COLOR_GRID_LINE);
                gc.setLineWidth(1.0);
                gc.strokeRect(x * tileSize, y * tileSize, tileSize, tileSize);
            }
        }
    }
}
