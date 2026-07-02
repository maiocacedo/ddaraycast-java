package com.ddaraycast.ui;

import com.ddaraycast.demos.Demo;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;

public class MainView extends StackPane {
    private final Canvas canvas;
    private final GraphicsContext gc;
    private final SidebarDrawer sidebar;
    private Demo currentDemo;

    public MainView() {
        // Set canvas to a fixed internal resolution, or bind to window size
        canvas = new Canvas(1280, 720);
        gc = canvas.getGraphicsContext2D();

        sidebar = new SidebarDrawer(this::switchDemo);
        
        // Align sidebar to left
        StackPane.setAlignment(sidebar, javafx.geometry.Pos.CENTER_LEFT);

        getChildren().addAll(canvas, sidebar);

        // Toggle sidebar with ESC
        setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                sidebar.toggle();
            }
        });
    }

    public void switchDemo(String demoName) {
        System.out.println("Switching to demo: " + demoName);
        if ("Basic Raycast".equals(demoName)) {
            setDemo(new com.ddaraycast.demos.BasicRaycastDemo());
        } else if ("Stealth System".equals(demoName)) {
            setDemo(new com.ddaraycast.demos.StealthDemo());
        } else if ("Field of View".equals(demoName)) {
            setDemo(new com.ddaraycast.demos.FieldOfViewDemo());
        } else if ("Lighting & Shadows".equals(demoName)) {
            setDemo(new com.ddaraycast.demos.LightingDemo());
        } else if ("Map Editor".equals(demoName)) {
            setDemo(new com.ddaraycast.demos.MapEditorDemo());
        }
    }

    public void setDemo(Demo demo) {
        if (this.currentDemo != null) {
            this.currentDemo.cleanup();
        }
        this.currentDemo = demo;
        if (this.currentDemo != null) {
            this.currentDemo.init(canvas);
        }
    }

    public void update(double deltaTime) {
        if (currentDemo != null) {
            currentDemo.update(deltaTime);
        }
    }

    public void render() {
        if (currentDemo != null) {
            // Clear screen
            gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
            currentDemo.render(gc);
        }
    }
}
