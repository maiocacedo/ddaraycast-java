package com.ddaraycast;

import com.ddaraycast.core.GameLoop;
import com.ddaraycast.demos.BasicRaycastDemo;
import com.ddaraycast.ui.MainView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    private GameLoop gameLoop;

    @Override
    public void start(Stage stage) {
        MainView mainView = new MainView();
        
        // Start with Tutorial
        com.ddaraycast.demos.TutorialDemo demo = new com.ddaraycast.demos.TutorialDemo();
        mainView.setDemo(demo);

        // Create the game loop
        gameLoop = new GameLoop(deltaTime -> {
            mainView.update(deltaTime);
            mainView.render();
        });

        Scene scene = new Scene(mainView, 1280, 720);
        
        // Load Cyberpunk theme
        String css = getClass().getResource("/cyberpunk.css").toExternalForm();
        scene.getStylesheets().add(css);

        stage.setTitle("DDA RayCast Showcase");
        stage.setScene(scene);
        stage.show();

        mainView.requestFocus(); // Important so Canvas receives KeyEvents
        gameLoop.start();
    }
    
    @Override
    public void stop() {
        if (gameLoop != null) {
            gameLoop.stop();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
