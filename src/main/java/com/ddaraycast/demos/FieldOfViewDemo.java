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
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;

import java.util.HashSet;
import java.util.Set;

public class FieldOfViewDemo implements Demo {
    private Canvas canvas;
    private GridMap map;
    
    private double playerX = 12.5;
    private double playerY = 9.0;
    private double targetX = 12.5;
    private double targetY = 9.0;
    
    private Set<KeyCode> activeKeys = new HashSet<>();
    
    @Override
    public String getName() {
        return "Field of View";
    }

    @Override
    public String getDescription() {
        return "Casts 360 rays to construct a visibility polygon.";
    }

    @Override
    public void init(Canvas canvas) {
        this.canvas = canvas;
        
        map = new GridMap(25, 18);
        for(int x=0; x<25; x++) { map.setCell(x, 0, 1); map.setCell(x, 17, 1); }
        for(int y=0; y<18; y++) { map.setCell(0, y, 1); map.setCell(24, y, 1); }
        
        // Random pillars
        map.setCell(4, 4, 1); map.setCell(4, 5, 1); map.setCell(5, 4, 1);
        map.setCell(18, 5, 1); map.setCell(18, 6, 1); map.setCell(19, 5, 1);
        map.setCell(8, 12, 1); map.setCell(9, 12, 1); map.setCell(9, 13, 1);
        map.setCell(16, 14, 1);
        map.setCell(12, 8, 1); map.setCell(12, 9, 1);
        
        canvas.setFocusTraversable(true);
        canvas.setOnKeyPressed(this::handleKeyPressed);
        canvas.setOnKeyReleased(this::handleKeyReleased);
        canvas.setOnMouseMoved(this::handleMouseMoved);
        canvas.setOnMousePressed(this::handleMapEdit);
        canvas.setOnMouseDragged(e -> {
            handleMouseMoved(e);
            handleMapEdit(e);
        });
    }

    private void handleKeyPressed(KeyEvent e) { activeKeys.add(e.getCode()); }
    private void handleKeyReleased(KeyEvent e) { activeKeys.remove(e.getCode()); }
    private void handleMouseMoved(MouseEvent e) {
        targetX = e.getX() / RendererConfig.TILE_SIZE;
        targetY = e.getY() / RendererConfig.TILE_SIZE;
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
        
        // Simple collision
        if (!map.isWall((int)newX, (int)playerY)) playerX = newX;
        if (!map.isWall((int)playerX, (int)newY)) playerY = newY;
    }

    @Override
    public void render(GraphicsContext gc) {
        GridRenderer.draw(gc, map);
        
        int numRays = 360;
        double[] xPoints = new double[numRays];
        double[] yPoints = new double[numRays];
        
        for (int i = 0; i < numRays; i++) {
            double angle = (i / (double)numRays) * Math.PI * 2;
            RayResult result = DDAAlgorithm.castRay(map, playerX, playerY, angle);
            
            xPoints[i] = result.hitX() * RendererConfig.TILE_SIZE;
            yPoints[i] = result.hitY() * RendererConfig.TILE_SIZE;
        }
        
        gc.setFill(Color.web("#c5003c", 0.3)); // Cyberpunk red, semi-transparent
        gc.fillPolygon(xPoints, yPoints, numRays);
        
        double angleToMouse = Math.atan2(targetY - playerY, targetX - playerX);
        EntityRenderer.drawEntity(gc, playerX, playerY, 0.3, RendererConfig.COLOR_PLAYER, angleToMouse);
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
            canvas.setOnMouseMoved(null);
            canvas.setOnMousePressed(null);
            canvas.setOnMouseDragged(null);
        }
        activeKeys.clear();
    }
}
