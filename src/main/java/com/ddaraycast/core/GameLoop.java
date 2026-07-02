package com.ddaraycast.core;

import javafx.animation.AnimationTimer;
import java.util.function.Consumer;

public class GameLoop {
    private final AnimationTimer timer;
    private long lastNanoTime;
    private final Consumer<Double> updateHandler;

    public GameLoop(Consumer<Double> updateHandler) {
        this.updateHandler = updateHandler;
        this.timer = new AnimationTimer() {
            @Override
            public void handle(long currentNanoTime) {
                if (lastNanoTime == 0) {
                    lastNanoTime = currentNanoTime;
                    return;
                }
                double deltaTime = (currentNanoTime - lastNanoTime) / 1_000_000_000.0;
                lastNanoTime = currentNanoTime;
                
                // Cap deltaTime to prevent huge jumps if the app freezes/pauses
                if (deltaTime > 0.1) {
                    deltaTime = 0.1;
                }
                
                updateHandler.accept(deltaTime);
            }
        };
    }

    public void start() {
        lastNanoTime = 0;
        timer.start();
    }

    public void stop() {
        timer.stop();
    }
}
