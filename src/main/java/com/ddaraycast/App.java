package com.ddaraycast;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        Canvas canvas = new Canvas(800, 576);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setFill(Color.web("#0a0a0f"));
        gc.fillRect(0, 0, 800, 576);
        gc.setFill(Color.web("#c5003c"));
        gc.fillText("DDA RAYCAST — Setup OK", 320, 288);

        StackPane root = new StackPane(canvas);
        root.setStyle("-fx-background-color: #0a0a0f;");
        Scene scene = new Scene(root, 800, 576);

        stage.setTitle("DDA RayCast Showcase");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
