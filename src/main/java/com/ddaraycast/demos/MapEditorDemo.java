package com.ddaraycast.demos;

import com.ddaraycast.core.DDAAlgorithm;
import com.ddaraycast.core.GridMap;
import com.ddaraycast.core.RayResult;
import com.ddaraycast.rendering.GridRenderer;
import com.ddaraycast.rendering.RendererConfig;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;

public class MapEditorDemo implements Demo {
    private Canvas canvas;
    private GridMap map;
    
    private double sourceX = 12.5;
    private double sourceY = 9.0;
    
    @Override
    public String getName() {
        return "Map Editor";
    }

    @Override
    public String getDescription() {
        return "Left Click: Add Wall. Right Click: Remove Wall. See DDA react in real-time.";
    }

    @Override
    public void init(Canvas canvas) {
        this.canvas = canvas;
        
        map = new GridMap(25, 18);
        for(int x=0; x<25; x++) { map.setCell(x, 0, 1); map.setCell(x, 17, 1); }
        for(int y=0; y<18; y++) { map.setCell(0, y, 1); map.setCell(24, y, 1); }
        
        canvas.setFocusTraversable(true);
        canvas.setOnMousePressed(this::handleMouse);
        canvas.setOnMouseDragged(this::handleMouse);
    }

    private void handleMouse(MouseEvent e) {
        int gridX = (int) (e.getX() / RendererConfig.TILE_SIZE);
        int gridY = (int) (e.getY() / RendererConfig.TILE_SIZE);
        
        // Prevent editing the outer boundary
        if (gridX > 0 && gridX < map.getWidth() - 1 && gridY > 0 && gridY < map.getHeight() - 1) {
            if (e.getButton() == MouseButton.PRIMARY) {
                map.setCell(gridX, gridY, 1);
            } else if (e.getButton() == MouseButton.SECONDARY) {
                map.setCell(gridX, gridY, 0);
            }
        }
    }

    @Override
    public void update(double deltaTime) {
        // Source is static in this demo, just let user edit map
    }

    @Override
    public void render(GraphicsContext gc) {
        GridRenderer.draw(gc, map);
        
        int numRays = 360;
        double[] xPoints = new double[numRays];
        double[] yPoints = new double[numRays];
        
        for (int i = 0; i < numRays; i++) {
            double angle = (i / (double)numRays) * Math.PI * 2;
            RayResult result = DDAAlgorithm.castRay(map, sourceX, sourceY, angle);
            
            xPoints[i] = result.hitX() * RendererConfig.TILE_SIZE;
            yPoints[i] = result.hitY() * RendererConfig.TILE_SIZE;
        }
        
        gc.setFill(Color.web("#c5003c", 0.3)); 
        gc.fillPolygon(xPoints, yPoints, numRays);
        
        gc.setFill(Color.WHITE);
        gc.fillOval(sourceX * RendererConfig.TILE_SIZE - 5, sourceY * RendererConfig.TILE_SIZE - 5, 10, 10);
    }

    @Override
    public void cleanup() {
        if (canvas != null) {
            canvas.setOnMousePressed(null);
            canvas.setOnMouseDragged(null);
        }
    }
}
