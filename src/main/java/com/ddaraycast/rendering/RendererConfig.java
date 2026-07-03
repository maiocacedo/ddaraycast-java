package com.ddaraycast.rendering;

import javafx.scene.paint.Color;

public class RendererConfig {
    public static final double TILE_SIZE = 32.0;

    public static final Color COLOR_BG = Color.web("#0a0a0f");
    public static final Color COLOR_WALL = Color.web("#1a1a24");
    public static final Color COLOR_GRID_LINE = Color.web("#12121a");
    
    public static final Color COLOR_RAY_NORMAL = Color.web("#c5003c", 0.5);
    public static final Color COLOR_RAY_HIT = Color.web("#ff003c", 0.8);
    
    public static final Color COLOR_PLAYER = Color.web("#00f0ff");
    public static final Color COLOR_ENEMY = Color.web("#ff003c");
}
