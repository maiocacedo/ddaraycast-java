import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * DDADemo - Uma demonstração interativa do algoritmo Digital Differential Analyzer (DDA) para Raycasting.
 * O mouse controla o destino do raio, e o algoritmo calcula a colisão com o grid em tempo real.
 */
public class DDADemo extends JPanel implements MouseMotionListener {
    private final int tileSize = 32;
    private final int cols = 25;
    private final int rows = 18;
    private final boolean[][] map = new boolean[cols][rows];

    private Point playerPos = new Point(100, 100);
    private Point collisionPoint = null;
    private Point collisionTile = null;

    public DDADemo() {
        setPreferredSize(new Dimension(cols * tileSize, rows * tileSize));
        addMouseMotionListener(this);
        setBackground(Color.BLACK);

        // Inicializa o mapa com algumas paredes (bordas e obstáculos)
        for (int i = 0; i < cols; i++) {
            map[i][0] = true;
            map[i][rows - 1] = true;
        }
        for (int i = 0; i < rows; i++) {
            map[0][i] = true;
            map[cols - 1][i] = true;
        }

        // Obstáculos aleatórios para teste
        map[5][5] = true; map[5][6] = true; map[5][7] = true;
        map[10][8] = true; map[11][8] = true; map[12][8] = true;
        map[15][12] = true; map[15][13] = true;
        map[20][5] = true; map[19][5] = true;
    }

    /**
     * Algoritmo DDA isolado.
     * Calcula a colisão de um raio partindo de (startX, startY) em direção a (targetX, targetY).
     */
    public void performDDA(double startX, double startY, double targetX, double targetY) {
        double rayEndX = targetX - startX;
        double rayEndY = targetY - startY;

        // Evita divisão por zero
        double rayUnitStepSizeX = (rayEndX == 0) ? 1e30 : Math.sqrt(1 + (rayEndY * rayEndY) / (rayEndX * rayEndX));
        double rayUnitStepSizeY = (rayEndY == 0) ? 1e30 : Math.sqrt(1 + (rayEndX * rayEndX) / (rayEndY * rayEndY));

        int mapCheckX = (int) (startX / tileSize);
        int mapCheckY = (int) (startY / tileSize);

        double rayLength1D[] = { 0, 0 };
        int stepX, stepY;

        if (rayEndX < 0) {
            stepX = -1;
            rayLength1D[0] = (startX - mapCheckX * tileSize) * rayUnitStepSizeX;
        } else {
            stepX = 1;
            rayLength1D[0] = ((mapCheckX + 1) * tileSize - startX) * rayUnitStepSizeX;
        }
        if (rayEndY < 0) {
            stepY = -1;
            rayLength1D[1] = (startY - mapCheckY * tileSize) * rayUnitStepSizeY;
        } else {
            stepY = 1;
            rayLength1D[1] = ((mapCheckY + 1) * tileSize - startY) * rayUnitStepSizeY;
        }

        boolean tileFound = false;
        double maxDistance = Math.sqrt(Math.pow(cols * tileSize, 2) + Math.pow(rows * tileSize, 2));
        double distance = 0;

        collisionTile = null;
        collisionPoint = null;

        while (!tileFound && distance < maxDistance) {
            if (rayLength1D[0] < rayLength1D[1]) {
                mapCheckX += stepX;
                distance = rayLength1D[0];
                rayLength1D[0] += rayUnitStepSizeX;
            } else {
                mapCheckY += stepY;
                distance = rayLength1D[1];
                rayLength1D[1] += rayUnitStepSizeY;
            }

            if (mapCheckX >= 0 && mapCheckX < cols && mapCheckY >= 0 && mapCheckY < rows) {
                if (map[mapCheckX][mapCheckY]) {
                    tileFound = true;
                    collisionTile = new Point(mapCheckX, mapCheckY);

                    // Cálculo do ponto exato de colisão para renderização suave
                    double mag = Math.sqrt(rayEndX * rayEndX + rayEndY * rayEndY);
                    if (mag > 0) {
                        collisionPoint = new Point(
                            (int)(startX + (rayEndX / mag) * (distance / (mag/mag == 0 ? 1 : 1))), // Simplificado
                            (int)(startY + (rayEndY / mag) * (distance / 1))
                        );
                        // Ajuste manual: a distância do DDA no loop original é baseada na escala do UnitStepSize.
                        // Para converter de volta para pixels:
                        double angle = Math.atan2(rayEndY, rayEndX);
                        collisionPoint = new Point(
                            (int)(startX + Math.cos(angle) * distance),
                            (int)(startY + Math.sin(angle) * distance)
                        );
                    }
                }
            } else {
                break;
            }
        }

        if (!tileFound) {
            collisionPoint = new Point((int)targetX, (int)targetY);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Desenha o Grid/Mapa
        for (int x = 0; x < cols; x++) {
            for (int y = 0; y < rows; y++) {
                if (map[x][y]) {
                    g2.setColor(new Color(60, 60, 60));
                } else {
                    g2.setColor(new Color(30, 30, 30));
                }
                g2.fillRect(x * tileSize, y * tileSize, tileSize, tileSize);
                g2.setColor(Color.DARK_GRAY);
                g2.drawRect(x * tileSize, y * tileSize, tileSize, tileSize);
            }
        }

        // Destaca o tile de colisão
        if (collisionTile != null) {
            g2.setColor(new Color(200, 50, 50));
            g2.fillRect(collisionTile.x * tileSize, collisionTile.y * tileSize, tileSize, tileSize);
        }

        // Desenha o Jogador (Origem)
        g2.setColor(Color.CYAN);
        g2.fillOval(playerPos.x - 6, playerPos.y - 6, 12, 12);

        // Desenha o Raio (Ray)
        if (collisionPoint != null) {
            g2.setColor(Color.PINK);
            g2.setStroke(new BasicStroke(2));
            g2.drawLine(playerPos.x, playerPos.y, collisionPoint.x, collisionPoint.y);

            // Ponto de impacto
            g2.setColor(Color.YELLOW);
            g2.fillOval(collisionPoint.x - 4, collisionPoint.y - 4, 8, 8);
        }

        // Instruções
        g2.setColor(Color.WHITE);
        g2.drawString("Mova o mouse para testar o Raycast DDA", 10, 25);
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        performDDA(playerPos.x, playerPos.y, e.getX(), e.getY());
        repaint();
    }

    @Override public void mouseDragged(MouseEvent e) {
        playerPos = e.getPoint(); // Permite "arrastar" o jogador com o mouse
        repaint();
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("DDA Raycast Interativo");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(new DDADemo());
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
