package com.ddaraycast.rendering;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class EntityRenderer {
    
    public static void drawEntity(GraphicsContext gc, double x, double y, double radius, Color color, double directionAngle) {
        drawEntity(gc, x, y, radius, color, directionAngle, RendererConfig.TILE_SIZE);
    }

    public static void drawEntity(GraphicsContext gc, double x, double y, double radius, Color color, double directionAngle, double tileSize) {
        double screenX = x * tileSize;
        double screenY = y * tileSize;
        double screenR = radius * tileSize;
        
        // Draw body
        gc.setFill(color);
        gc.fillOval(screenX - screenR, screenY - screenR, screenR * 2, screenR * 2);
        
        // Draw direction indicator
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(2);
        double endX = screenX + Math.cos(directionAngle) * screenR * 1.5;
        double endY = screenY + Math.sin(directionAngle) * screenR * 1.5;
        gc.strokeLine(screenX, screenY, endX, endY);
    }
}
