package com.ddaraycast.demos;

import com.ddaraycast.core.DDAAlgorithm;
import com.ddaraycast.core.GridMap;
import com.ddaraycast.core.RayResult;
import com.ddaraycast.rendering.EntityRenderer;
import com.ddaraycast.rendering.GridRenderer;
import com.ddaraycast.rendering.RendererConfig;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;

import java.util.HashSet;
import java.util.Set;

public class LightingDemo implements Demo {
    private Canvas canvas;
    private GridMap map;
    
    private double playerX = 12.5;
    private double playerY = 9.0;
    
    private Set<KeyCode> activeKeys = new HashSet<>();
    
    @Override
    public String getName() {
        return "Lighting & Shadows";
    }

    @Override
    public String getDescription() {
        return "Uses DDA to calculate pixel-perfect 2D shadows and radial lighting.";
    }

    @Override
    public void init(Canvas canvas) {
        this.canvas = canvas;
        
        map = new GridMap(25, 18);
        for(int x=0; x<25; x++) { map.setCell(x, 0, 1); map.setCell(x, 17, 1); }
        for(int y=0; y<18; y++) { map.setCell(0, y, 1); map.setCell(24, y, 1); }
        
        // Random pillars and rooms
        map.setCell(4, 4, 1); map.setCell(4, 5, 1);
        map.setCell(18, 5, 1); map.setCell(18, 6, 1);
        map.setCell(8, 12, 1); map.setCell(9, 12, 1); 
        map.setCell(16, 14, 1);
        
        // A small room
        map.setCell(10, 4, 1); map.setCell(11, 4, 1); map.setCell(12, 4, 1); map.setCell(13, 4, 1);
        map.setCell(10, 5, 1); map.setCell(10, 6, 1); map.setCell(10, 7, 1);
        
        canvas.setFocusTraversable(true);
        canvas.setOnKeyPressed(this::handleKeyPressed);
        canvas.setOnKeyReleased(this::handleKeyReleased);
        canvas.setOnMousePressed(this::handleMapEdit);
        canvas.setOnMouseDragged(this::handleMapEdit);
    }

    private void handleKeyPressed(KeyEvent e) { activeKeys.add(e.getCode()); }
    private void handleKeyReleased(KeyEvent e) { activeKeys.remove(e.getCode()); }

    private boolean isColliding(double x, double y) {
        double r = 0.25; // Player radius for collision
        return map.isWall((int)(x - r), (int)(y - r)) ||
               map.isWall((int)(x + r), (int)(y - r)) ||
               map.isWall((int)(x - r), (int)(y + r)) ||
               map.isWall((int)(x + r), (int)(y + r));
    }

    @Override
    public void update(double deltaTime) {
        double speed = 6.0 * deltaTime;
        
        double newX = playerX;
        double newY = playerY;
        
        if (activeKeys.contains(KeyCode.W)) newY -= speed;
        if (activeKeys.contains(KeyCode.S)) newY += speed;
        if (activeKeys.contains(KeyCode.A)) newX -= speed;
        if (activeKeys.contains(KeyCode.D)) newX += speed;
        
        if (!isColliding(newX, playerY)) playerX = newX;
        if (!isColliding(playerX, newY)) playerY = newY;
    }

    @Override
    public void render(GraphicsContext gc) {
        // Draw base map
        GridRenderer.draw(gc, map);
        
        // Darken the entire screen
        gc.setFill(Color.web("#050508", 0.95)); // Almost pitch black
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        
        int numRays = 720; // High resolution for smooth lighting
        double[] xPoints = new double[numRays];
        double[] yPoints = new double[numRays];
        
        double maxLightDist = 8.0; // Light radius in tiles
        
        for (int i = 0; i < numRays; i++) {
            double angle = (i / (double)numRays) * Math.PI * 2;
            RayResult result = DDAAlgorithm.castRay(map, playerX, playerY, angle);
            
            // Limit distance by max light radius
            double dist = Math.min(result.distance(), maxLightDist);
            
            xPoints[i] = (playerX + Math.cos(angle) * dist) * RendererConfig.TILE_SIZE;
            yPoints[i] = (playerY + Math.sin(angle) * dist) * RendererConfig.TILE_SIZE;
        }
        
        // Draw the light polygon using a Radial Gradient
        double screenPX = playerX * RendererConfig.TILE_SIZE;
        double screenPY = playerY * RendererConfig.TILE_SIZE;
        double screenRadius = maxLightDist * RendererConfig.TILE_SIZE;
        
        RadialGradient lightGradient = new RadialGradient(
                0, 0, screenPX, screenPY, screenRadius, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#c5003c", 0.6)), // Bright center (Cyberpunk red)
                new Stop(1, Color.TRANSPARENT)          // Fades to dark
        );
        
        gc.setFill(lightGradient);
        gc.fillPolygon(xPoints, yPoints, numRays);
        
        // Draw player
        EntityRenderer.drawEntity(gc, playerX, playerY, 0.25, Color.WHITE, 0);
    }

    private void handleMapEdit(javafx.scene.input.MouseEvent e) {
        int gridX = (int) (e.getX() / com.ddaraycast.rendering.RendererConfig.TILE_SIZE);
        int gridY = (int) (e.getY() / com.ddaraycast.rendering.RendererConfig.TILE_SIZE);
        
        if (gridX > 0 && gridX < map.getWidth() - 1 && gridY > 0 && gridY < map.getHeight() - 1) {
            if (e.getButton() == javafx.scene.input.MouseButton.PRIMARY) {
                map.setCell(gridX, gridY, 1);
            } else if (e.getButton() == javafx.scene.input.MouseButton.SECONDARY) {
                map.setCell(gridX, gridY, 0);
            }
        }
    }

    @Override
    public void cleanup() {
        if (canvas != null) {
            canvas.setOnKeyPressed(null);
            canvas.setOnKeyReleased(null);
            canvas.setOnMousePressed(null);
            canvas.setOnMouseDragged(null);
        }
        activeKeys.clear();
    }
}
