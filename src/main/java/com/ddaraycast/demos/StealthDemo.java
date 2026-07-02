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
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class StealthDemo implements Demo {
    private Canvas canvas;
    private GridMap map;
    
    private double playerX = 2.5;
    private double playerY = 2.5;
    private double playerRadius = 0.3;
    
    private Set<KeyCode> activeKeys = new HashSet<>();
    private boolean detected = false;
    
    static class Guard {
        double x, y, angle;
        public Guard(double x, double y, double angle) {
            this.x = x; this.y = y; this.angle = angle;
        }
    }
    
    private List<Guard> guards = new ArrayList<>();
    
    @Override
    public String getName() {
        return "Stealth System";
    }

    @Override
    public String getDescription() {
        return "Guards cast multiple rays in a cone. If a ray hits the player, you are detected.";
    }

    @Override
    public void init(Canvas canvas) {
        this.canvas = canvas;
        
        map = new GridMap(25, 18);
        for(int x=0; x<25; x++) { map.setCell(x, 0, 1); map.setCell(x, 17, 1); }
        for(int y=0; y<18; y++) { map.setCell(0, y, 1); map.setCell(24, y, 1); }
        
        // Add some walls to hide behind
        map.setCell(5, 5, 1); map.setCell(5, 6, 1); map.setCell(5, 7, 1);
        map.setCell(15, 10, 1); map.setCell(16, 10, 1); map.setCell(17, 10, 1);
        
        guards.clear();
        guards.add(new Guard(10.5, 3.5, Math.PI / 2)); // looking down
        guards.add(new Guard(20.5, 14.5, Math.PI)); // looking left
        
        playerX = 2.5;
        playerY = 2.5;
        detected = false;
        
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
        if (detected) return; // Stop movement if detected
        
        double speed = 4.0 * deltaTime;
        
        double newX = playerX;
        double newY = playerY;
        
        if (activeKeys.contains(KeyCode.W)) newY -= speed;
        if (activeKeys.contains(KeyCode.S)) newY += speed;
        if (activeKeys.contains(KeyCode.A)) newX -= speed;
        if (activeKeys.contains(KeyCode.D)) newX += speed;
        
        if (!isColliding(newX, playerY)) playerX = newX;
        if (!isColliding(playerX, newY)) playerY = newY;
        
        // Rotate guards slowly
        guards.get(0).angle += 0.5 * deltaTime;
        guards.get(1).angle -= 0.5 * deltaTime;
    }

    @Override
    public void render(GraphicsContext gc) {
        GridRenderer.draw(gc, map);
        
        detected = false;
        int raysPerGuard = 30;
        double fov = Math.PI / 3; // 60 degrees
        
        for (Guard guard : guards) {
            EntityRenderer.drawEntity(gc, guard.x, guard.y, 0.4, RendererConfig.COLOR_ENEMY, guard.angle);
            
            double startAngle = guard.angle - fov / 2;
            double angleStep = fov / raysPerGuard;
            
            for (int i = 0; i < raysPerGuard; i++) {
                double rayAngle = startAngle + i * angleStep;
                RayResult result = DDAAlgorithm.castRay(map, guard.x, guard.y, rayAngle);
                
                // Draw ray
                RayRenderer.drawRay(gc, guard.x, guard.y, result);
                
                // Check if ray hits player
                // A ray hits the player if the distance to player is less than ray length 
                // AND the ray passes close enough to player center
                double distToPlayer = Math.hypot(playerX - guard.x, playerY - guard.y);
                if (distToPlayer < result.distance()) {
                    // Check angle to player
                    double angleToPlayer = Math.atan2(playerY - guard.y, playerX - guard.x);
                    // Normalize angles
                    double diff = Math.abs(angleToPlayer - rayAngle);
                    diff = Math.min(diff, Math.PI * 2 - diff);
                    
                    // Simple hit detection: if angle diff is small enough based on distance
                    double angularRadius = Math.asin(playerRadius / distToPlayer);
                    if (diff < angularRadius) {
                        detected = true;
                    }
                }
            }
        }
        
        EntityRenderer.drawEntity(gc, playerX, playerY, playerRadius, RendererConfig.COLOR_PLAYER, 0);
        
        if (detected) {
            gc.setFill(Color.web("#ff003c", 0.5));
            gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
            
            gc.setFill(Color.WHITE);
            gc.setFont(new Font("Consolas", 40));
            gc.fillText("DETECTED!", canvas.getWidth()/2 - 100, canvas.getHeight()/2);
        }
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
