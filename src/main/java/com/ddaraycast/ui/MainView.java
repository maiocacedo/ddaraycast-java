package com.ddaraycast.ui;

import com.ddaraycast.demos.Demo;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.Priority;

public class MainView extends HBox {
    private final Canvas canvas;
    private final GraphicsContext gc;
    private final SidebarDrawer sidebar;
    private StackPane canvasContainer;
    private Demo currentDemo;

    public MainView() {
        canvas = new Canvas(1280, 720);
        gc = canvas.getGraphicsContext2D();

        sidebar = new SidebarDrawer(this::switchDemo);
        
        canvasContainer = new StackPane(canvas);
        canvasContainer.setStyle("-fx-background-color: #0a0a0f;");
        HBox.setHgrow(canvasContainer, Priority.ALWAYS);
        
        canvas.widthProperty().bind(canvasContainer.widthProperty());
        canvas.heightProperty().bind(canvasContainer.heightProperty());
        
        getChildren().addAll(sidebar, canvasContainer);
    }

    public void switchDemo(String demoName) {
        System.out.println("Switching to demo: " + demoName);
        
        // Liquid/Smooth Fade Out
        javafx.animation.FadeTransition fadeOut = new javafx.animation.FadeTransition(javafx.util.Duration.millis(250), canvasContainer);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);
        fadeOut.setInterpolator(javafx.animation.Interpolator.EASE_OUT);
        
        fadeOut.setOnFinished(e -> {
            if ("Tutorial".equals(demoName)) {
                setDemo(new com.ddaraycast.demos.TutorialDemo());
            } else if ("Basic Raycast".equals(demoName)) {
                setDemo(new com.ddaraycast.demos.BasicRaycastDemo());
            } else if ("Stealth System".equals(demoName)) {
                setDemo(new com.ddaraycast.demos.StealthDemo());
            } else if ("Field of View".equals(demoName)) {
                setDemo(new com.ddaraycast.demos.FieldOfViewDemo());
            } else if ("Lighting & Shadows".equals(demoName)) {
                setDemo(new com.ddaraycast.demos.LightingDemo());
            } else if ("Map Editor".equals(demoName)) {
                setDemo(new com.ddaraycast.demos.MapEditorDemo());
            } else if ("Optics (Reflection/Refraction)".equals(demoName)) {
                setDemo(new com.ddaraycast.demos.OpticsDemo());
            } else if ("FPS Simulation".equals(demoName)) {
                setDemo(new com.ddaraycast.demos.FpsSimulationDemo());
            }
            
            // Fade In
            javafx.animation.FadeTransition fadeIn = new javafx.animation.FadeTransition(javafx.util.Duration.millis(350), canvasContainer);
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);
            fadeIn.setInterpolator(javafx.animation.Interpolator.EASE_IN);
            fadeIn.play();
            
            canvas.requestFocus();
        });
        
        fadeOut.play();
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
