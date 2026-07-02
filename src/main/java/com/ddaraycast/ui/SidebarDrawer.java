package com.ddaraycast.ui;

import javafx.animation.TranslateTransition;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.util.function.Consumer;

public class SidebarDrawer extends VBox {
    private boolean isExpanded = false;
    private final TranslateTransition transition;

    public SidebarDrawer(Consumer<String> onDemoSelected) {
        getStyleClass().add("sidebar");
        setPrefWidth(250);
        setMaxWidth(250);
        setTranslateX(-250); // Hidden by default

        transition = new TranslateTransition(Duration.millis(300), this);

        Label title = new Label("DDA SHOWCASE");
        title.getStyleClass().add("sidebar-title");
        getChildren().add(title);

        String[] demos = {
            "Basic Raycast",
            "Stealth System",
            "Field of View",
            "Lighting & Shadows",
            "Map Editor"
        };

        for (String demo : demos) {
            Button btn = new Button(demo);
            btn.getStyleClass().add("menu-button");
            btn.setMaxWidth(Double.MAX_VALUE);
            btn.setOnAction(e -> {
                onDemoSelected.accept(demo);
                toggle();
            });
            getChildren().add(btn);
        }
    }

    public void toggle() {
        isExpanded = !isExpanded;
        transition.setToX(isExpanded ? 0 : -250);
        transition.play();
    }
}
