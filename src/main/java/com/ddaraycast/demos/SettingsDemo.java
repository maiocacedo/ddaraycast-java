package com.ddaraycast.demos;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class SettingsDemo implements Demo {
    @Override
    public String getName() { return "Settings"; }
    @Override
    public String getDescription() { return "Configurações do sistema."; }
    @Override
    public void init(Canvas canvas) {}
    @Override
    public void update(double deltaTime) {}
    @Override
    public void render(GraphicsContext gc) {
        gc.setFill(Color.web("#0a0a0f"));
        gc.fillRect(0, 0, 1280, 720);
        
        gc.setFill(Color.web("#c5003c"));
        gc.setFont(Font.font("System", FontWeight.BOLD, 36));
        gc.fillText("CONFIGURAÇÕES", 50, 80);
        
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("System", FontWeight.NORMAL, 24));
        gc.fillText("Painel de configurações em desenvolvimento...", 50, 160);
        gc.fillText("Para customizações profundas, edite o arquivo cyberpunk.css.", 50, 200);
    }
    @Override
    public void cleanup() {}
}
