package com.ddaraycast.demos;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;

public interface Demo {
    String getName();
    String getDescription();
    
    // Called when the demo is loaded. It is passed the canvas to attach event listeners if needed.
    void init(Canvas canvas);
    
    // Called every frame to update logic
    void update(double deltaTime);
    
    // Called every frame to render to the canvas
    void render(GraphicsContext gc);
    
    // Called when switching to another demo to clean up event listeners
    void cleanup();
}
