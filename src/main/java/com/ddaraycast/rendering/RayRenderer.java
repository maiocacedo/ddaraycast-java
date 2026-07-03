package com.ddaraycast.rendering;

import com.ddaraycast.core.RayResult;
import javafx.scene.canvas.GraphicsContext;

public class RayRenderer {
    
    public static void drawRay(GraphicsContext gc, double startX, double startY, RayResult result) {
        double tileSize = RendererConfig.TILE_SIZE;
        
        gc.setStroke(result.hitWall() ? RendererConfig.COLOR_RAY_HIT : RendererConfig.COLOR_RAY_NORMAL);
        gc.setLineWidth(1.5);
        gc.strokeLine(startX * tileSize, startY * tileSize, result.hitX() * tileSize, result.hitY() * tileSize);
        
        if (result.hitWall()) {
            gc.setFill(RendererConfig.COLOR_RAY_HIT);
            gc.fillOval(result.hitX() * tileSize - 3, result.hitY() * tileSize - 3, 6, 6);
        }
    }
}
