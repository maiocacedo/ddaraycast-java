package com.ddaraycast.demos;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.geometry.Insets;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.StackPane;
import javafx.scene.control.Label;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

public class TutorialDemo implements Demo {
    
    private StackPane parentPane;
    private HBox uiOverlay;

    @Override
    public String getName() { return "Tutorial"; }
    @Override
    public String getDescription() { return "Aprenda a controlar o DDA RayCast Showcase."; }
    
    @Override
    public void init(Canvas canvas) {
        if (canvas.getParent() instanceof StackPane) {
            parentPane = (StackPane) canvas.getParent();
            
            uiOverlay = new HBox(50); // 50px spacing between columns
            uiOverlay.setPadding(new Insets(80, 50, 50, 50));
            uiOverlay.setMouseTransparent(true); // Let mouse events pass through to canvas
            
            // Left Column: Theory & Controls
            VBox leftCol = new VBox(20);
            leftCol.setPrefWidth(550);
            
            Label title = new Label("TUTORIAL & CONTROLES");
            title.setStyle("-fx-text-fill: #c5003c; -fx-font-size: 36px; -fx-font-weight: bold;");
            
            Label subtitle = new Label("DDA RayCast Engine v1.0. Uma demonstração interativa de algoritmos de Raycasting em grade bidimensional, construída do zero em JavaFX.");
            subtitle.setStyle("-fx-text-fill: #b0b0c0; -fx-font-size: 18px;");
            subtitle.setWrapText(true);
            
            Label controlsTitle = new Label("CONTROLES GERAIS:");
            controlsTitle.setStyle("-fx-text-fill: white; -fx-font-size: 22px; -fx-font-weight: bold;");
            
            Label controls = new Label(
                "• W, A, S, D: Mover o personagem\n" +
                "• Mouse: Mirar / Direcionar a visão\n" +
                "• Botão Esquerdo: Adicionar parede\n" +
                "• Botão Direito: Remover parede"
            );
            controls.setStyle("-fx-text-fill: white; -fx-font-size: 18px;");
            
            Label theoryTitle = new Label("A TEORIA: O ALGORITMO DDA");
            theoryTitle.setStyle("-fx-text-fill: #c5003c; -fx-font-size: 24px; -fx-font-weight: bold;");
            
            Label theoryDesc = new Label("O DDA (Digital Differential Analyzer) é um algoritmo ultra-rápido para calcular a interseção de uma reta com uma grade 2D. Ao invés de avançar pixel por pixel de forma pesada, o DDA avança 'célula por célula', calculando matematicamente a distância exata até a próxima borda da grade. Isso permite detectar colisões com paredes instantaneamente, sendo a tecnologia base por trás de motores clássicos como Wolfenstein 3D e DOOM.");
            theoryDesc.setStyle("-fx-text-fill: #b0b0c0; -fx-font-size: 18px;");
            theoryDesc.setWrapText(true);
            
            leftCol.getChildren().addAll(title, subtitle, controlsTitle, controls, theoryTitle, theoryDesc);
            
            // Right Column: Demos
            VBox rightCol = new VBox(20);
            rightCol.setPrefWidth(550);
            
            Label demosTitle = new Label("AS DEMONSTRAÇÕES");
            demosTitle.setStyle("-fx-text-fill: #c5003c; -fx-font-size: 36px; -fx-font-weight: bold;");
            
            Label demo1 = new Label("1. Basic Raycast (Sombras Dinâmicas)\nDescobre e aplica o DDA emitindo 360 raios em volta do jogador para calcular a visibilidade em tempo real, criando oclusão perfeita e sombras afiadas baseadas na geometria do nível.");
            demo1.setStyle("-fx-text-fill: #b0b0c0; -fx-font-size: 18px;");
            demo1.setWrapText(true);
            
            Label demo2 = new Label("2. Stealth System (Inteligência Artificial)\nLimita o DDA a um 'cone de visão' para simular guardas e NPCs táticos. O raycast intercepta tudo à frente: se um raio atingir o jogador sem bater em uma parede antes, o alarme soa e a cor de alerta é disparada.");
            demo2.setStyle("-fx-text-fill: #b0b0c0; -fx-font-size: 18px;");
            demo2.setWrapText(true);
            
            Label demo3 = new Label("3. Optics Demo (Física da Luz)\nEleva o DDA a um simulador de fótons baseado nas leis da Óptica Geométrica:\n\n• Reflexão: Os raios de luz calculam a Normal da superfície da parede (espelho) e quicam simetricamente até 7 vezes.\n• Refração (Lei de Snell): A luz diminui a velocidade e sofre um desvio angular ao entrar e sair de meios translúcidos (vidros) dependendo de seus Índices de Refração.");
            demo3.setStyle("-fx-text-fill: #b0b0c0; -fx-font-size: 18px;");
            demo3.setWrapText(true);
            
            rightCol.getChildren().addAll(demosTitle, demo1, demo2, demo3);
            
            uiOverlay.getChildren().addAll(leftCol, rightCol);
            parentPane.getChildren().add(uiOverlay);
        }
    }
    
    @Override
    public void update(double deltaTime) {}
    
    @Override
    public void render(GraphicsContext gc) {
        gc.setFill(Color.web("#0a0a0f"));
        gc.fillRect(0, 0, 1280, 720);
    }
    
    @Override
    public void cleanup() {
        if (parentPane != null && uiOverlay != null) {
            parentPane.getChildren().remove(uiOverlay);
            uiOverlay = null;
        }
    }
}
