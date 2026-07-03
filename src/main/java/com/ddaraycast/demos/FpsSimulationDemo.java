package com.ddaraycast.demos;

import com.ddaraycast.core.GridMap;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import java.util.HashSet;
import java.util.Set;

public class FpsSimulationDemo implements Demo {
    private Canvas canvas;
    private GridMap map;
    
    private double playerX = 3.5;
    private double playerY = 3.5;
    private double playerAngle = 0.0;
    private final double fov = Math.PI / 3.0; // 60 degrees Field of View
    
    private final Set<KeyCode> activeKeys = new HashSet<>();
    private double lastMouseX = 0;
    private boolean isMousePressed = false;

    private final javafx.beans.value.ChangeListener<Boolean> focusListener = (obs, oldVal, newVal) -> {
        if (!newVal) {
            activeKeys.clear();
        }
    };

    @Override
    public String getName() {
        return "FPS Simulation";
    }

    @Override
    public String getDescription() {
        return "Simulates an FPS (Doom-like) using DDA Raycast. W/S to move, A/D to rotate camera, Q/E to strafe, drag mouse to look.";
    }

    @Override
    public void init(Canvas canvas) {
        this.canvas = canvas;
        
        // Layout do mapa retrô customizado: 20x15 (ajusta-se à metade esquerda de 640x480)
        // 1 = Parede Azul, 2 = Parede Rosa/Magenta, 3 = Parede Verde Neon
        int[][] initialGrid = {
            {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
            {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
            {1, 0, 2, 2, 2, 0, 0, 0, 0, 3, 3, 3, 3, 0, 0, 0, 0, 0, 0, 1},
            {1, 0, 2, 0, 0, 0, 0, 0, 0, 3, 0, 0, 3, 0, 0, 0, 0, 0, 0, 1},
            {1, 0, 2, 0, 0, 0, 0, 0, 0, 3, 0, 0, 3, 0, 0, 0, 0, 0, 0, 1},
            {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 0, 1},
            {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 1, 0, 1},
            {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 1, 0, 1},
            {1, 0, 3, 3, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 0, 1},
            {1, 0, 3, 3, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
            {1, 0, 0, 0, 0, 0, 2, 0, 0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
            {1, 0, 0, 0, 0, 0, 0, 2, 2, 0, 0, 0, 0, 0, 3, 3, 3, 0, 0, 1},
            {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 3, 0, 3, 0, 0, 1},
            {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
            {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1}
        };
        
        int width = initialGrid[0].length;
        int height = initialGrid.length;
        map = new GridMap(width, height);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                map.setCell(x, y, initialGrid[y][x]);
            }
        }

        canvas.setFocusTraversable(true);
        canvas.setOnKeyPressed(this::handleKeyPressed);
        canvas.setOnKeyReleased(this::handleKeyReleased);
        canvas.setOnMousePressed(this::handleMousePressed);
        canvas.setOnMouseDragged(this::handleMouseDragged);
        canvas.setOnMouseReleased(this::handleMouseReleased);
        canvas.focusedProperty().addListener(focusListener);
    }

    private void handleKeyPressed(KeyEvent e) { activeKeys.add(e.getCode()); }
    private void handleKeyReleased(KeyEvent e) { activeKeys.remove(e.getCode()); }

    private void handleMousePressed(MouseEvent e) {
        lastMouseX = e.getX();
        isMousePressed = true;
    }

    private void handleMouseDragged(MouseEvent e) {
        if (isMousePressed) {
            double dx = e.getX() - lastMouseX;
            playerAngle += dx * 0.005;
            lastMouseX = e.getX();
        }
    }

    private void handleMouseReleased(MouseEvent e) {
        isMousePressed = false;
    }

    private boolean isColliding(double x, double y) {
        double r = 0.22;
        return map.isWall((int) Math.floor(x - r), (int) Math.floor(y - r)) ||
               map.isWall((int) Math.floor(x + r), (int) Math.floor(y - r)) ||
               map.isWall((int) Math.floor(x - r), (int) Math.floor(y + r)) ||
               map.isWall((int) Math.floor(x + r), (int) Math.floor(y + r));
    }

    @Override
    public void update(double deltaTime) {
        double speed = 4.0 * deltaTime;
        double rotSpeed = 2.0 * deltaTime;

        // Handle camera rotation keys (A / D)
        if (activeKeys.contains(KeyCode.A)) {
            playerAngle -= rotSpeed;
        }
        if (activeKeys.contains(KeyCode.D)) {
            playerAngle += rotSpeed;
        }
        // Normalize angle
        playerAngle = (playerAngle % (Math.PI * 2) + Math.PI * 2) % (Math.PI * 2);

        double newX = playerX;
        double newY = playerY;

        // Forward (W) / Backward (S) relative to angle
        if (activeKeys.contains(KeyCode.W)) {
            newX += Math.cos(playerAngle) * speed;
            newY += Math.sin(playerAngle) * speed;
        }
        if (activeKeys.contains(KeyCode.S)) {
            newX -= Math.cos(playerAngle) * speed;
            newY -= Math.sin(playerAngle) * speed;
        }

        // Strafe left (Q) / right (E)
        if (activeKeys.contains(KeyCode.Q)) {
            newX += Math.cos(playerAngle - Math.PI / 2.0) * speed;
            newY += Math.sin(playerAngle - Math.PI / 2.0) * speed;
        }
        if (activeKeys.contains(KeyCode.E)) {
            newX += Math.cos(playerAngle + Math.PI / 2.0) * speed;
            newY += Math.sin(playerAngle + Math.PI / 2.0) * speed;
        }

        // Sliding collision check
        if (!isColliding(newX, playerY)) {
            playerX = newX;
        }
        if (!isColliding(playerX, newY)) {
            playerY = newY;
        }
    }
    @Override public void render(GraphicsContext gc) {}

    @Override
    public void cleanup() {
        if (canvas != null) {
            canvas.setOnKeyPressed(null);
            canvas.setOnKeyReleased(null);
            canvas.setOnMousePressed(null);
            canvas.setOnMouseDragged(null);
            canvas.setOnMouseReleased(null);
            canvas.focusedProperty().removeListener(focusListener);
        }
        activeKeys.clear();
    }
}
