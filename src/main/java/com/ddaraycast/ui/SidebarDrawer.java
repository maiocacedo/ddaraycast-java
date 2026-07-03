package com.ddaraycast.ui;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.Pane;
import javafx.application.Platform;

import java.util.function.Consumer;

public class SidebarDrawer extends StackPane {

    public SidebarDrawer(Consumer<String> onDemoSelected) {
        getStyleClass().add("sidebar");
        setMinWidth(260);
        setPrefWidth(260);

        VBox vbox = new VBox();
        vbox.setSpacing(5);
        vbox.setPadding(new javafx.geometry.Insets(0, 0, 0, 0));

        Label title = new Label("DDA SHOWCASE");
        title.getStyleClass().add("sidebar-title");
        vbox.getChildren().add(title);

        String[] demos = {
            "Tutorial",
            "Basic Raycast",
            "Stealth System",
            "Field of View",
            "Lighting & Shadows",
            "Map Editor",
            "Optics (Reflection/Refraction)",
            "FPS Simulation"
        };
        
        java.util.List<Button> buttons = new java.util.ArrayList<>();

        // Animated Glassmorphism Selector (SVG)
        SVGPath selector = new SVGPath();
        // Cyberpunk shape: rounded left, chamfered right
        selector.setContent("M 10 0 L 220 0 L 235 15 L 235 25 L 220 40 L 10 40 Q 0 40 0 30 L 0 10 Q 0 0 10 0 Z");
        selector.setFill(javafx.scene.paint.Color.web("#ffffff", 0.08));
        selector.setStroke(javafx.scene.paint.Color.web("#c5003c", 0.6));
        selector.setStrokeWidth(1.5);
        
        javafx.scene.effect.DropShadow glow = new javafx.scene.effect.DropShadow(15, javafx.scene.paint.Color.web("#c5003c", 0.5));
        javafx.scene.effect.InnerShadow glass = new javafx.scene.effect.InnerShadow(8, javafx.scene.paint.Color.web("#ffffff", 0.2));
        glow.setInput(glass);
        selector.setEffect(glow);
        
        Pane selectorPane = new Pane(selector);
        selectorPane.setMouseTransparent(true);
        // Align selector inside the pane
        selector.setLayoutX(10); 
        
        for (int i = 0; i < demos.length; i++) {
            String demo = demos[i];
            Button btn = new Button("[///] " + demo);
            btn.getStyleClass().add("menu-button");
            btn.setPrefHeight(40);
            btn.setMaxWidth(Double.MAX_VALUE);
            buttons.add(btn);
            
            btn.setOnAction(e -> {
                buttons.forEach(b -> b.getStyleClass().remove("active"));
                btn.getStyleClass().add("active");
                
                // Liquid Glass Animation!
                double targetY = btn.getBoundsInParent().getMinY();
                javafx.animation.Timeline timeline = new javafx.animation.Timeline(
                    new javafx.animation.KeyFrame(javafx.util.Duration.millis(350),
                        new javafx.animation.KeyValue(selector.translateYProperty(), targetY, javafx.animation.Interpolator.SPLINE(0.25, 0.1, 0.25, 1.0))
                    )
                );
                timeline.play();
                
                onDemoSelected.accept(demo);
            });
            vbox.getChildren().add(btn);
        }
        
        // Push footer to bottom
        javafx.scene.layout.Region spacer = new javafx.scene.layout.Region();
        javafx.scene.layout.VBox.setVgrow(spacer, javafx.scene.layout.Priority.ALWAYS);
        vbox.getChildren().add(spacer);
        
        Label footer = new Label("SYS.VER. 1.0.0");
        footer.getStyleClass().add("sidebar-footer");
        vbox.getChildren().add(footer);
        
        getChildren().addAll(selectorPane, vbox);
        
        // Initialize position
        Platform.runLater(() -> {
            if (!buttons.isEmpty()) {
                selector.setTranslateY(buttons.get(0).getBoundsInParent().getMinY());
                buttons.get(0).getStyleClass().add("active");
            }
        });
    }
}
