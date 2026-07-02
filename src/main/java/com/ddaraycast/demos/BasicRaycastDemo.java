package com.ddaraycast.demos;

import com.ddaraycast.core.DDAAlgorithm;
import com.ddaraycast.core.GridMap;
import com.ddaraycast.core.RayResult;
import com.ddaraycast.rendering.EntityRenderer;
import com.ddaraycast.rendering.GridRenderer;
import com.ddaraycast.rendering.RayRenderer;
import com.ddaraycast.rendering.RendererConfig;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;

import java.util.HashSet;
import java.util.Set;

public class BasicRaycastDemo implements Demo {
    private Canvas canvas;
    private GridMap map;
    
    private double playerX = 3.5;
    private double playerY = 3.5;
    private double playerAngle = 0;
    
    private double targetX = 0;
    private double targetY = 0;
    
    private Set<KeyCode> activeKeys = new HashSet<>();
    
    @Override
    public String getName() {
        return "Basic Raycast";
    }

    @Override
    public String getDescription() {
        return "Visualizes a single ray using the DDA algorithm. Move with WASD, aim with Mouse.";
    }

    @Override
    public void init(Canvas canvas) {
        this.canvas = canvas;
        
        // Simple map: 20x15
        int[][] initialGrid = {
            {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
            {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
            {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0, 1},
            {1, 0, 0, 1, 1, 0, 0, 0, 0, 0, 1, 0, 0, 0, 1},
            {1, 0, 0, 1, 1, 0, 0, 0, 0, 0, 1, 0, 0, 0, 1},
            {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
            {1, 0, 0, 0, 0, 0, 1, 1, 1, 0, 0, 0, 0, 0, 1},
            {1, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 1},
            {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
            {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1}
        };
        // The array above is 10x15, we need to adapt our map initialization 
        // to pass width and height correctly, or just use the GridMap constructor
        // taking int[][]. Let's just create a 25x18 map and add some random walls.
        map = new GridMap(25, 18);
        for(int x=0; x<25; x++) {
            map.setCell(x, 0, 1); map.setCell(x, 17, 1);
        }
        for(int y=0; y<18; y++) {
            map.setCell(0, y, 1); map.setCell(24, y, 1);
        }
        map.setCell(5, 5, 1); map.setCell(6, 5, 1); map.setCell(7, 5, 1);
        map.setCell(15, 10, 1); map.setCell(15, 11, 1);
        map.setCell(10, 14, 1); map.setCell(11, 14, 1); map.setCell(12, 14, 1);
        
        // Listeners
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

    private boolean isColliding(double x, double y) {
        double r = 0.25; // Player radius for collision
        return map.isWall((int)(x - r), (int)(y - r)) ||
               map.isWall((int)(x + r), (int)(y - r)) ||
               map.isWall((int)(x - r), (int)(y + r)) ||
               map.isWall((int)(x + r), (int)(y + r));
    }

    @Override
    public void update(double deltaTime) {
        double speed = 5.0 * deltaTime;
        
        double newX = playerX;
        double newY = playerY;
        
        if (activeKeys.contains(KeyCode.W)) newY -= speed;
        if (activeKeys.contains(KeyCode.S)) newY += speed;
        if (activeKeys.contains(KeyCode.A)) newX -= speed;
        if (activeKeys.contains(KeyCode.D)) newX += speed;
        
        if (!isColliding(newX, playerY)) playerX = newX;
        if (!isColliding(playerX, newY)) playerY = newY;
        
        // Update angle to face mouse
        playerAngle = Math.atan2(targetY - playerY, targetX - playerX);
    }

    @Override
    public void render(GraphicsContext gc) {
        GridRenderer.draw(gc, map);
        
        RayResult result = DDAAlgorithm.castRay(map, playerX, playerY, playerAngle);
        RayRenderer.drawRay(gc, playerX, playerY, result);
        
        EntityRenderer.drawEntity(gc, playerX, playerY, 0.3, RendererConfig.COLOR_PLAYER, playerAngle);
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
