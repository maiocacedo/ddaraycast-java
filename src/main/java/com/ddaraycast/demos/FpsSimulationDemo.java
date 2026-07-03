package com.ddaraycast.demos;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;

public class FpsSimulationDemo implements Demo {
    @Override public String getName() { return "FPS Simulation"; }
    @Override public String getDescription() { return "Simulates an FPS (Doom-like) using DDA Raycast. W/S to move, A/D to rotate camera, Q/E to strafe, drag mouse to look."; }
    @Override public void init(Canvas canvas) {}
    @Override public void update(double deltaTime) {}
    @Override public void render(GraphicsContext gc) {}
    @Override public void cleanup() {}
}
