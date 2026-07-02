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

        for (String demo : demos) {
            Button btn = new Button(demo);
            btn.getStyleClass().add("menu-button");
            btn.setMaxWidth(Double.MAX_VALUE);
            btn.setOnAction(e -> {
                onDemoSelected.accept(demo);
            });
            getChildren().add(btn);
        }
    }
}
