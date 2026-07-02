package com.ddaraycast.ui;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

public class SidebarDrawer extends VBox {

    public SidebarDrawer(Consumer<String> onDemoSelected) {
        getStyleClass().add("sidebar");
        setPrefWidth(250);
        setMaxWidth(250);

        Label title = new Label("DDA SHOWCASE");
        title.getStyleClass().add("sidebar-title");
        getChildren().add(title);

        String[] demos = {
            "Tutorial",
            "Basic Raycast",
            "Stealth System",
            "Field of View",
            "Lighting & Shadows",
            "Map Editor",
            "Settings"
        };
        
        java.util.List<Button> buttons = new java.util.ArrayList<>();

        for (String demo : demos) {
            Button btn = new Button("[///] " + demo);
            btn.getStyleClass().add("menu-button");
            btn.setMaxWidth(Double.MAX_VALUE);
            buttons.add(btn);
            
            btn.setOnAction(e -> {
                buttons.forEach(b -> b.getStyleClass().remove("active"));
                btn.getStyleClass().add("active");
                onDemoSelected.accept(demo);
            });
            getChildren().add(btn);
        }
        
        // Push footer to bottom
        javafx.scene.layout.Region spacer = new javafx.scene.layout.Region();
        javafx.scene.layout.VBox.setVgrow(spacer, javafx.scene.layout.Priority.ALWAYS);
        getChildren().add(spacer);
        
        Label footer = new Label("SYS.VER. 1.0.0");
        footer.getStyleClass().add("sidebar-footer");
        getChildren().add(footer);
    }
}
