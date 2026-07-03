# Spec: Simulação FPS (Doom-like) via DDA Raycast

Este documento define a especificação de design para a nova simulação de visão 3D em primeira pessoa no estilo Doom/Wolfenstein 3D, acoplada à visualização 2D clássica de raio.

## Contexto e Objetivo

O projeto `DDARayCast` demonstra visualmente o algoritmo DDA (Digital Differential Analyzer). Atualmente, as demos mostram o raycasting a partir de uma perspectiva de cima para baixo (top-down 2D). 
O objetivo desta nova demo (`FPS Simulation`) é mostrar como essa mesma lógica DDA e os raios calculados em 2D são projetados em uma perspectiva pseudo-3D em tempo real.

## Decisões de Design (Aprovadas)

1. **Layout de Tela Dividida (Split Screen):**
   - Lado Esquerdo (0 a width/2): Mapa 2D mostrando o jogador, a direção do olhar, os raios sendo traçados e as paredes.
   - Lado Direito (width/2 a width): Projeção pseudo-3D (primeira pessoa) a partir da perspectiva do jogador.
2. **Estilo de Renderização 3D:**
   - Cores sólidas com sombreamento de profundidade (efeito de neblina linear para o preto à distância).
   - Sombreamento direcional: paredes atingidas no eixo vertical (Leste/Oeste) recebem um multiplicador de escurecimento (ex: 20% mais escuro) para criar volume e destacar as quinas 3D.
   - Tetos e chãos renderizados com cores sólidas escuras (azul cyberpunk escuro para o teto, cinza escuro para o chão).
   - Paredes com cores diferentes dependendo do ID da célula do mapa (ex: 1 = Azul Neon, 2 = Rosa/Magenta Neon, 3 = Verde Neon).
3. **Esquema de Controles:**
   - **W / S:** Andar para frente e para trás na direção em que o jogador está olhando.
   - **A / D:** Rotacionar o ângulo da câmera (olhar para esquerda/direita).
   - **Mouse Drag (Arrastar):** Arrastar o mouse na tela também rotaciona a câmera (útil para rotação livre sem travar o cursor do mouse do sistema).

---

## Arquitetura e Implementação

### Modificações na UI Existente

#### [MODIFY] [SidebarDrawer.java](file:///c:/Projetos/DDARayCast/src/main/java/com/ddaraycast/ui/SidebarDrawer.java)
- Adicionar `"FPS Simulation"` à lista de demos disponíveis no menu lateral.

#### [MODIFY] [MainView.java](file:///c:/Projetos/DDARayCast/src/main/java/com/ddaraycast/ui/MainView.java)
- Adicionar o mapeamento correspondente para instanciar `com.ddaraycast.demos.FpsSimulationDemo` ao selecionar a opção no menu.

### Nova Classe

#### [NEW] [FpsSimulationDemo.java](file:///c:/Projetos/DDARayCast/src/main/java/com/ddaraycast/demos/FpsSimulationDemo.java)
Esta classe implementará a interface `Demo` com a seguinte lógica:

- **Propriedades:**
  - `playerX`, `playerY` (posição em coordenadas de bloco/grid).
  - `playerAngle` (ângulo da câmera em radianos).
  - `activeKeys` (conjunto de teclas pressionadas).
  - `map` (instância de `GridMap`).
  - `fov` (campo de visão, ex: 60 graus = `Math.PI / 3`).
  - `lastMouseX` (para controle de arrasto do mouse).

- **Inicialização (`init`):**
  - Configura o mapa com salas e múltiplos tipos de paredes (IDs 1, 2, 3).
  - Define os listeners de eventos de teclado (pressionado/solto) e mouse (pressionado/arrastado/liberado).

- **Atualização (`update`):**
  - Processa a entrada de teclado:
    - `W`/`S` para deslocamento relativo à orientação:
      ```java
      double moveX = Math.cos(playerAngle) * speed;
      double moveY = Math.sin(playerAngle) * speed;
      ```
    - `A`/`D` para ajuste do `playerAngle`.
  - Executa detecção de colisão deslizante (sliding collision) para eixos X e Y independentes.

- **Desenho (`render`):**
  - **Lado Esquerdo (2D):**
    - Salva a área de clip ou simplesmente renderiza o mapa 2D escalado para a metade da largura (`width / 2`).
    - Desenha o jogador e o cone de visão (FOVs com raios individuais do DDA).
  - **Lado Direito (3D):**
    - Desenha teto e chão (retângulos na metade superior e inferior).
    - Para cada coluna `colX` da tela 3D (de 0 até `width / 2`):
      - Calcula o ângulo do raio específico:
        ```java
        double rayAngle = playerAngle - (fov / 2) + ((double) colX / (width / 2)) * fov;
        ```
      - Invoca `DDAAlgorithm.castRay(map, playerX, playerY, rayAngle)`.
      - Corrige a distância (evitando olho de peixe):
        ```java
        double correctedDist = result.distance() * Math.cos(rayAngle - playerAngle);
        ```
      - Calcula a altura da fatia projetada:
        ```java
        double wallHeight = (height / correctedDist) * scaleFactor;
        double drawStart = Math.max(0, (height - wallHeight) / 2.0);
        double drawEnd = Math.min(height, drawStart + wallHeight);
        ```
      - Determina a cor base com base em `map.getCell(result.mapX(), result.mapY())`.
      - Aplica sombreamento de profundidade e redutor para colisões verticais (`result.hitVertical()`).
      - Desenha uma linha ou retângulo vertical de largura 1 ou 2 pixels correspondente à coluna no Canvas.

---

## Plano de Verificação

### Testes Manuais
1. Executar a aplicação e selecionar a demo `FPS Simulation` no menu lateral.
2. Mover o jogador com WASD e verificar se o movimento é suave e se o jogador desliza corretamente ao colidir com as paredes.
3. Rotacionar a câmera usando A/D ou clicando e arrastando com o mouse, observando a renderização 3D atualizar simultaneamente à esquerda (2D) e à direita (3D).
4. Validar se a cor das paredes corresponde ao tipo de bloco no mapa (Azul, Rosa, Verde) e se o escurecimento das paredes distantes funciona (efeito de neblina).
