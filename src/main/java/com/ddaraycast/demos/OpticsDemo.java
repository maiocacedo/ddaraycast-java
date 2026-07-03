package com.ddaraycast.demos;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Slider;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.geometry.Point2D;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.geometry.Pos;
import java.util.HashSet;
import java.util.Set;

public class OpticsDemo implements Demo {
    private Canvas canvas;
    private Pane parentPane;
    private VBox uiOverlay;
    
    private final int tileSize = 32;
    private final int cols = 40;
    private final int rows = 22;
    private final int[][] map = new int[cols][rows];

    private Point2D playerPos = new Point2D(150, 150);
    private Point2D mousePos = new Point2D(250, 250);
    private Set<KeyCode> activeKeys = new HashSet<>();
    private double playerSpeed = 150.0; // pixels per second
    
    private double glassIndex = 1.5;
    private final double airIndex = 1.0;

    @Override
    public String getName() {
        return "Optics (Reflection/Refraction)";
    }

    @Override
    public String getDescription() {
        return "Simulates light reflection and refraction using DDA.";
    }

    @Override
    public void init(Canvas canvas) {
        this.canvas = canvas;
        
        // Setup Map
        for (int i = 0; i < cols; i++) {
            map[i][0] = 1;
            map[i][rows - 1] = 1;
        }
        for (int i = 0; i < rows; i++) {
            map[0][i] = 1;
            map[cols - 1][i] = 1;
        }
        
        // Mirror Blocks
        map[5][5] = 1; map[5][6] = 1; map[5][7] = 1;
        map[10][8] = 1; map[11][8] = 1; map[12][8] = 1;
        map[25][3] = 1; map[25][4] = 1; map[25][5] = 1;
        map[30][15] = 1; map[31][15] = 1; map[32][15] = 1;
        
        // Glass Blocks (Prism shape approximation)
        for(int x = 12; x <= 18; x++) {
            for(int y = 12; y <= 16; y++) {
                map[x][y] = 2;
            }
        }
        
        // Event listeners        
        canvas.setOnMouseMoved(this::onMouseMoved);
        canvas.setOnMouseDragged(this::onMouseDragged);
        canvas.setOnKeyPressed(this::handleKeyPressed);
        canvas.setOnKeyReleased(this::handleKeyReleased);
        canvas.setFocusTraversable(true);
        
        // UI overlay for Slider
        if (canvas.getParent() instanceof StackPane) {
            parentPane = (StackPane) canvas.getParent();
            
            uiOverlay = new VBox(5);
            uiOverlay.setStyle("-fx-background-color: rgba(10, 10, 15, 0.85); -fx-padding: 15; -fx-border-color: #c5003c; -fx-border-width: 2; -fx-background-radius: 5; -fx-border-radius: 5;");
            
            // CRITICAL FIX: Prevent VBox from filling the StackPane and blocking Canvas mouse events!
            uiOverlay.setMaxSize(300, 80);
            StackPane.setAlignment(uiOverlay, javafx.geometry.Pos.TOP_RIGHT);
            StackPane.setMargin(uiOverlay, new javafx.geometry.Insets(30, 30, 0, 0));
            
            Label label = new Label("Glass Refraction Index (n): 1.50");
            label.setTextFill(Color.WHITE);
            label.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 14;");
            
            Slider nSlider = new Slider(1.0, 3.0, 1.5);
            nSlider.setShowTickMarks(true);
            nSlider.setShowTickLabels(true);
            nSlider.setMajorTickUnit(0.5);
            nSlider.setMinorTickCount(4);
            nSlider.setBlockIncrement(0.01);
            
            nSlider.valueProperty().addListener((obs, oldV, newV) -> {
                glassIndex = newV.doubleValue();
                label.setText(String.format("Glass Refraction Index (n): %.2f", glassIndex));
            });
            
            uiOverlay.getChildren().addAll(label, nSlider);
            parentPane.getChildren().add(uiOverlay);
        }
    }

    private void onMouseMoved(MouseEvent e) {
        mousePos = new Point2D(e.getX(), e.getY());
    }

    private void onMouseDragged(MouseEvent e) {
        mousePos = new Point2D(e.getX(), e.getY());
    }

    private void handleKeyPressed(KeyEvent e) {
        activeKeys.add(e.getCode());
    }

    private void handleKeyReleased(KeyEvent e) {
        activeKeys.remove(e.getCode());
    }

    @Override
    public void update(double deltaTime) {
        double dx = 0;
        double dy = 0;
        if (activeKeys.contains(KeyCode.W)) dy -= playerSpeed * deltaTime;
        if (activeKeys.contains(KeyCode.S)) dy += playerSpeed * deltaTime;
        if (activeKeys.contains(KeyCode.A)) dx -= playerSpeed * deltaTime;
        if (activeKeys.contains(KeyCode.D)) dx += playerSpeed * deltaTime;
        
        double newX = playerPos.getX() + dx;
        double newY = playerPos.getY() + dy;
        
        // Simple bounds check so player stays inside map
        if(newX > 10 && newX < canvas.getWidth() - 10) {
            playerPos = new Point2D(newX, playerPos.getY());
        }
        if(newY > 10 && newY < canvas.getHeight() - 10) {
            playerPos = new Point2D(playerPos.getX(), newY);
        }
    }

    @Override
    public void render(GraphicsContext gc) {
        // Clear background with standard COLOR_BG
        gc.setFill(Color.web("#0a0a0f"));
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        // Draw map to match GridRenderer aesthetics
        for (int x = 0; x < cols; x++) {
            for (int y = 0; y < rows; y++) {
                if (map[x][y] == 1) { // Mirror
                    gc.setFill(Color.web("#1a1a24")); // Standard COLOR_WALL
                    gc.fillRect(x * tileSize, y * tileSize, tileSize, tileSize);
                    gc.setStroke(Color.web("#3a3a44")); // Slight highlight for mirror
                    gc.setLineWidth(1.0);
                    gc.strokeRect(x * tileSize, y * tileSize, tileSize, tileSize);
                } else if (map[x][y] == 2) { // Glass
                    gc.setFill(Color.web("#151a25")); // Very slight blue tint
                    gc.fillRect(x * tileSize, y * tileSize, tileSize, tileSize);
                    gc.setStroke(Color.web("#2a4060")); // Glassy border
                    gc.setLineWidth(1.0);
                    gc.strokeRect(x * tileSize, y * tileSize, tileSize, tileSize);
                } else { // Air
                    gc.setStroke(Color.web("#12121a")); // Standard COLOR_GRID_LINE
                    gc.setLineWidth(1.0);
                    gc.strokeRect(x * tileSize, y * tileSize, tileSize, tileSize);
                }
            }
        }
        
        // 5 generic directional rays (Stealth style)
        gc.setLineWidth(1.5); // Thinner rays
        
        double dirX = mousePos.getX() - playerPos.getX();
        double dirY = mousePos.getY() - playerPos.getY();
        double mag = Math.sqrt(dirX*dirX + dirY*dirY);
        
        if (mag > 0.0001) {
            double baseAngle = Math.atan2(dirY, dirX);
            int numRays = 5;
            double fov = Math.toRadians(40); // 40 degree cone
            double startAngle = baseAngle - fov / 2;
            double angleStep = fov / (numRays - 1);
            
            for(int i = 0; i < numRays; i++) {
                double rayAngle = startAngle + i * angleStep;
                double dx = Math.cos(rayAngle);
                double dy = Math.sin(rayAngle);
                
                boolean isCentral = (i == numRays / 2); // Ray 2 is central for 5 rays
                
                double alphaScale = isCentral ? 1.0 : 0.5;
                
                String airColor = isCentral ? "#33ff33" : "#c5003c";
                gc.setStroke(Color.web(airColor, 0.8 * alphaScale)); 
                
                traceRay(gc, playerPos.getX(), playerPos.getY(), dx, dy, airIndex, 7, isCentral);
            }
        }
        
        // Draw Light Source Core (Player)
        gc.setFill(Color.web("#00f0ff")); // Standard COLOR_PLAYER
        gc.fillOval(playerPos.getX() - 5, playerPos.getY() - 5, 10, 10);
    }
    
    private void traceRay(GraphicsContext gc, double startX, double startY, double dirX, double dirY, double currentMediumN, int depth, boolean isCentral) {
        if (depth <= 0) return;
        
        double alphaScale = isCentral ? 1.0 : 0.5;
        
        double rayUnitStepSizeX = (dirX == 0) ? 1e30 : Math.abs(tileSize / dirX);
        double rayUnitStepSizeY = (dirY == 0) ? 1e30 : Math.abs(tileSize / dirY);
        
        int mapCheckX = (int) (startX / tileSize);
        int mapCheckY = (int) (startY / tileSize);
        
        if(mapCheckX >= cols) mapCheckX = cols - 1;
        if(mapCheckX < 0) mapCheckX = 0;
        if(mapCheckY >= rows) mapCheckY = rows - 1;
        if(mapCheckY < 0) mapCheckY = 0;

        double rayLength1D_X, rayLength1D_Y;
        int stepX, stepY;

        if (dirX < 0) {
            stepX = -1;
            rayLength1D_X = (startX - mapCheckX * tileSize) * Math.abs(1.0 / dirX);
        } else {
            stepX = 1;
            rayLength1D_X = ((mapCheckX + 1) * tileSize - startX) * Math.abs(1.0 / dirX);
        }
        
        if (dirY < 0) {
            stepY = -1;
            rayLength1D_Y = (startY - mapCheckY * tileSize) * Math.abs(1.0 / dirY);
        } else {
            stepY = 1;
            rayLength1D_Y = ((mapCheckY + 1) * tileSize - startY) * Math.abs(1.0 / dirY);
        }

        boolean hit = false;
        double maxDistance = 2000.0;
        double distance = 0;
        int hitType = 0; // 1 = Mirror, 2 = Glass transition
        int side = 0; // 0 for horizontal hit (moving in X), 1 for vertical hit (moving in Y)
        
        int prevMapX = mapCheckX;
        int prevMapY = mapCheckY;
        
        while (!hit && distance < maxDistance) {
            if (rayLength1D_X < rayLength1D_Y) {
                mapCheckX += stepX;
                distance = rayLength1D_X;
                rayLength1D_X += rayUnitStepSizeX;
                side = 0;
            } else {
                mapCheckY += stepY;
                distance = rayLength1D_Y;
                rayLength1D_Y += rayUnitStepSizeY;
                side = 1;
            }

            if (mapCheckX >= 0 && mapCheckX < cols && mapCheckY >= 0 && mapCheckY < rows) {
                int currentBlockType = map[mapCheckX][mapCheckY];
                int prevBlockType = map[prevMapX][prevMapY];
                
                if(currentBlockType == 1) { 
                    hit = true;
                    hitType = 1;
                } else if(currentBlockType != prevBlockType && (currentBlockType == 2 || prevBlockType == 2)) { 
                    hit = true;
                    hitType = 2;
                }
                prevMapX = mapCheckX;
                prevMapY = mapCheckY;
            } else {
                break;
            }
        }
        
        double hitX = startX + dirX * distance;
        double hitY = startY + dirY * distance;
        
        gc.strokeLine(startX, startY, hitX, hitY);
        
        if (hit) {
            hitX -= dirX * 0.0001; // Back up slightly to avoid getting stuck
            hitY -= dirY * 0.0001;

            if (hitType == 1) { 
                double nx = (side == 0) ? -stepX : 0;
                double ny = (side == 1) ? -stepY : 0;
                
                double dot = dirX*nx + dirY*ny;
                double rx = dirX - 2 * dot * nx;
                double ry = dirY - 2 * dot * ny;
                String refColor = isCentral ? "#99ff33" : "#ff3366";
                gc.setStroke(Color.web(refColor, 0.7 * alphaScale)); // Shift to pink/yellowish-green for reflection
                traceRay(gc, hitX, hitY, rx, ry, currentMediumN, depth - 1, isCentral);
            } 
            else if (hitType == 2) { 
                double nx = (side == 0) ? -stepX : 0;
                double ny = (side == 1) ? -stepY : 0;
                
                double nextMediumN = (currentMediumN == airIndex) ? glassIndex : airIndex;
                
                double nRatio = currentMediumN / nextMediumN;
                double cosI = -(dirX*nx + dirY*ny);
                
                double sinT2 = nRatio * nRatio * (1.0 - cosI * cosI);
                
                if (sinT2 > 1.0) {
                    // Total Internal Reflection
                    double rx = dirX + 2 * cosI * nx;
                    double ry = dirY + 2 * cosI * ny;
                    String tirColor = isCentral ? "#00ff00" : "#ff003c";
                    gc.setStroke(Color.web(tirColor, 0.7 * alphaScale)); // Intense color for TIR
                    traceRay(gc, hitX, hitY, rx, ry, currentMediumN, depth - 1, isCentral);
                } else {
                    double cosT = Math.sqrt(1.0 - sinT2);
                    double rx = nRatio * dirX + (nRatio * cosI - cosT) * nx;
                    double ry = nRatio * dirY + (nRatio * cosI - cosT) * ny;
                    String refrColor = isCentral ? "#66ffff" : "#00f0ff";
                    gc.setStroke(Color.web(refrColor, 0.6 * alphaScale)); // Cyan for refraction
                    
                    // Minor step forward into the new medium
                    hitX += rx * 0.0002;
                    hitY += ry * 0.0002;
                    
                    traceRay(gc, hitX, hitY, rx, ry, nextMediumN, depth - 1, isCentral);
                }
            }
        }
    }

    @Override
    public void cleanup() {
        canvas.setOnMouseMoved(null);
        canvas.setOnMouseDragged(null);
        if (parentPane != null && uiOverlay != null) {
            parentPane.getChildren().remove(uiOverlay);
        }
    }
}
