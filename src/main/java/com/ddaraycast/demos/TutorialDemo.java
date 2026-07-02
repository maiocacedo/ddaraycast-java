package com.ddaraycast.demos;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class TutorialDemo implements Demo {
    @Override
    public String getName() { return "Tutorial"; }
    @Override
    public String getDescription() { return "Aprenda a controlar o DDA RayCast Showcase."; }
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
        gc.fillText("TUTORIAL & CONTROLES", 50, 80);
        
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("System", FontWeight.NORMAL, 24));
        int y = 160;
        int spacing = 40;
        
        gc.fillText("• W, A, S, D: Mover o personagem", 50, y); y += spacing;
        gc.fillText("• Mouse: Mirar / Direcionar a visão (apenas Basic Raycast)", 50, y); y += spacing;
        gc.fillText("• Botão Esquerdo do Mouse: Adicionar parede no mapa", 50, y); y += spacing;
        gc.fillText("• Botão Direito do Mouse: Remover parede do mapa", 50, y); y += spacing;
        gc.fillText("• ESC: Alternar barra lateral (versão anterior, agora é fixa)", 50, y); y += spacing;
        
        gc.setFill(Color.web("#c5003c"));
        y += spacing;
        gc.fillText("DICA: Experimente adicionar e remover paredes no modo Stealth", 50, y); y += spacing;
        gc.fillText("para ver os cones de visão dos guardas reagindo em tempo real!", 50, y);
    }
    @Override
    public void cleanup() {}
}
