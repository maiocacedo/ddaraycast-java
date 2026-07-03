package com.ddaraycast.demos;

import com.ddaraycast.core.GridMap;
import com.ddaraycast.core.RayResult;
import com.ddaraycast.core.DDAAlgorithm;
import com.ddaraycast.rendering.EntityRenderer;
import com.ddaraycast.rendering.RendererConfig;
import javafx.beans.value.ChangeListener;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import java.util.HashSet;
import java.util.Set;

public class FpsSimulationDemo implements Demo {
    private static final Color COLOR_CYAN = Color.web("#00f0ff");
    private static final Color COLOR_PINK = Color.web("#ff007f");
    private static final Color COLOR_GREEN = Color.web("#00ff66");
    private static final Color COLOR_BG_2D = Color.web("#050508");
    private static final Color COLOR_GRID_LINE = Color.web("#12121a");
    private static final Color COLOR_CEILING = Color.web("#0c0c16");
    private static final Color COLOR_FLOOR = Color.web("#06060a");
    private static final Color COLOR_BORDER = Color.web("#c5003c");
    private static final Color COLOR_TEXT = Color.web("#ffffff", 0.7);
    private static final Color COLOR_RAY = Color.web("#ffffff", 0.15);
    private static final Color COLOR_CYAN_DARK = COLOR_CYAN.darker().darker();
    private static final Color COLOR_PINK_DARK = COLOR_PINK.darker().darker();
    private static final Color COLOR_GREEN_DARK = COLOR_GREEN.darker().darker();
    private static final int NUM_RAYS = 320;

    private Canvas canvas;
    private GridMap map;
    
    private double playerX = 3.5;
    private double playerY = 3.5;
    private double playerAngle = 0.0;
    private final double fov = Math.PI / 3.0; // 60 degrees Field of View
    private double currentFps = 60.0;
    
    private final Color[][][] colorCache = new Color[4][2][32]; // [cellType 1..3][hitVertical 0..1][fogLevel 0..31]
    private final RayResult[] rayResults = new RayResult[NUM_RAYS];
    private String hudText = "";
    private int frameCounter = 0;

    private final Set<KeyCode> activeKeys = new HashSet<>();
    private double lastMouseX = 0;
    private boolean isMousePressed = false;

    private final ChangeListener<Boolean> focusListener = (obs, oldVal, newVal) -> {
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
        
        // Custom retro map layout: 20x15 (fits on left half of 640x480)
        // 1 = Blue/Cyan wall, 2 = Pink/Magenta wall, 3 = Neon Green wall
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

        // Pre-populate color cache for wall types 1..3
        Color[] baseColors = { null, COLOR_CYAN, COLOR_PINK, COLOR_GREEN };
        for (int cellType = 1; cellType <= 3; cellType++) {
            Color baseColor = baseColors[cellType];
            for (int hitVert = 0; hitVert <= 1; hitVert++) {
                double shade = (hitVert == 1) ? 0.75 : 1.0;
                for (int fogLvl = 0; fogLvl < 32; fogLvl++) {
                    double fogFactor = fogLvl / 31.0; // 0.0 to 1.0
                    colorCache[cellType][hitVert][fogLvl] = Color.color(
                        baseColor.getRed() * shade * fogFactor,
                        baseColor.getGreen() * shade * fogFactor,
                        baseColor.getBlue() * shade * fogFactor
                    );
                }
            }
        }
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
        if (deltaTime > 0) {
            currentFps = 0.95 * currentFps + 0.05 * (1.0 / deltaTime);
        }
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

        frameCounter++;
        if (frameCounter >= 10 || hudText.isEmpty()) {
            frameCounter = 0;
            hudText = String.format("FPS: %.0f | POS: %.2f, %.2f | DIR: %.2f rad", 
                currentFps, playerX, playerY, playerAngle);
        }
    }
    @Override
    public void render(GraphicsContext gc) {
        double w = canvas.getWidth();
        double h = canvas.getHeight();
        double halfW = w / 2.0;

        int numRays = NUM_RAYS;
        for (int i = 0; i < numRays; i++) {
            double rayAngle = playerAngle - (fov / 2.0) + ((double) i / numRays) * fov;
            rayResults[i] = DDAAlgorithm.castRay(map, playerX, playerY, rayAngle);
        }

        // Draw Split Screen backgrounds
        gc.setFill(COLOR_BG_2D);
        gc.fillRect(0, 0, w, h);

        // ----------------------------------------------------
        // LEFT SIDE: 2D Top-down Map
        // ----------------------------------------------------
        gc.save();
        double tileSize = Math.floor(Math.min(halfW / map.getWidth(), h / map.getHeight()));
        double mapW = map.getWidth() * tileSize;
        double mapH = map.getHeight() * tileSize;
        double mapOffsetX = (halfW - mapW) / 2.0;
        double mapOffsetY = (h - mapH) / 2.0;
        gc.translate(mapOffsetX, mapOffsetY);
        
        // Draw grid manually to use the custom wall colors
        gc.setStroke(COLOR_GRID_LINE);
        gc.setLineWidth(1.0);
        for (int y = 0; y < map.getHeight(); y++) {
            for (int x = 0; x < map.getWidth(); x++) {
                int cell = map.getCell(x, y);
                if (cell > 0) {
                    if (cell == 1) gc.setFill(COLOR_CYAN_DARK);
                    else if (cell == 2) gc.setFill(COLOR_PINK_DARK);
                    else if (cell == 3) gc.setFill(COLOR_GREEN_DARK);
                    gc.fillRect(x * tileSize, y * tileSize, tileSize, tileSize);
                }
                gc.strokeRect(x * tileSize, y * tileSize, tileSize, tileSize);
            }
        }

        // Cast and draw rays on 2D map using cached ray results
        gc.setStroke(COLOR_RAY);
        gc.setLineWidth(1.0);
        for (int i = 0; i < NUM_RAYS; i++) {
            RayResult result = rayResults[i];
            gc.strokeLine(playerX * tileSize, playerY * tileSize, result.hitX() * tileSize, result.hitY() * tileSize);
        }

        // Draw player on 2D Map (left side)
        EntityRenderer.drawEntity(
            gc, playerX, playerY, 0.25, 
            RendererConfig.COLOR_PLAYER, playerAngle, tileSize
        );
        
        gc.restore();

        // ----------------------------------------------------
        // RIGHT SIDE: 3D Projection
        // ----------------------------------------------------
        // Draw ceiling (top half of right side)
        gc.setFill(COLOR_CEILING);
        gc.fillRect(halfW, 0, halfW, h / 2.0);
        
        // Draw floor (bottom half of right side)
        gc.setFill(COLOR_FLOOR);
        gc.fillRect(halfW, h / 2.0, halfW, h / 2.0);

        double colW = halfW / numRays;

        for (int i = 0; i < numRays; i++) {
            RayResult result = rayResults[i];
            if (result.hitWall()) {
                double rayAngle = playerAngle - (fov / 2.0) + ((double) i / numRays) * fov;
                // Correct fish-eye effect
                double correctedDist = result.distance() * Math.cos(rayAngle - playerAngle);
                if (correctedDist < 0.1) correctedDist = 0.1;

                double wallHeight = (h / correctedDist) * 1.0;
                double drawStart = (h - wallHeight) / 2.0;
                double drawHeight = wallHeight;
                if (drawStart < 0) {
                    drawHeight = h;
                    drawStart = 0;
                }

                int cell = map.getCell(result.mapX(), result.mapY());
                int cacheCell = (cell >= 1 && cell <= 3) ? cell : 1;
                int hitVertIdx = result.hitVertical() ? 1 : 0;

                double maxFogDist = 15.0;
                double fogFactor = Math.max(0.0, 1.0 - (result.distance() / maxFogDist));
                int fogLvl = (int) Math.round(fogFactor * 31.0);
                fogLvl = Math.max(0, Math.min(31, fogLvl));

                Color finalColor = colorCache[cacheCell][hitVertIdx][fogLvl];

                gc.setFill(finalColor);
                gc.fillRect(halfW + (i * colW), drawStart, colW + 0.5, drawHeight);
            }
        }

        // Draw neon border separating the screens
        gc.setStroke(COLOR_BORDER);
        gc.setLineWidth(3);
        gc.strokeLine(halfW, 0, halfW, h);

        // Add subtle scanlines and UI overlay
        gc.setFill(COLOR_TEXT);
        gc.fillText(hudText, halfW + 20, 30);
    }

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
