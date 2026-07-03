# DDA RayCast Showcase (Java & JavaFX)

Este projeto é um showcase interativo projetado para demonstrar e visualizar as múltiplas aplicações do algoritmo **DDA (Digital Differential Analyzer)** para Raycasting bidimensional e tridimensional.

---

## 📖 Contexto e Origem

Este projeto teve origem a partir de um algoritmo de campo de visão (Line of Sight) desenvolvido originalmente para um jogo de furtividade (stealth), elaborado como parte de um trabalho prático para a disciplina de **Programação Orientada a Objetos (POO)**. 

Dada a excelente modularidade, precisão matemática e desempenho do algoritmo estruturado, a lógica foi desacoplada do jogo original e expandida neste repositório. O objetivo principal do showcase é ilustrar, de forma altamente visual e em tempo real, como um único algoritmo de varredura de grade (Grid Traversal) pode ser aplicado em contextos completamente distintos: desde IA de furtividade e iluminação dinâmica, até refração de luz e renderização pseudo-3D no estilo de clássicos como *Wolfenstein 3D* e *Doom*.

---

## ⚡ O Algoritmo DDA

O **Digital Differential Analyzer (DDA)** é um algoritmo clássico de travessia de grade com complexidade linear $O(N)$ em relação ao número de células visitadas. Em vez de avançar o raio por pequenos incrementos fixos (o que causa imprecisão e falhas de colisão em quinas), o DDA calcula matematicamente as interseções exatas com as linhas da grade em cada eixo horizontal e vertical.

Ele é preferido em motores de raycasting por ser:
* **Livre de quinas cegas:** Nunca pula células ou atravessa paredes na diagonal.
* **Extremamente rápido:** Utiliza apenas somas e comparações simples em seu loop principal.
* **Preciso:** Retorna a distância euclidiana/perpendicular exata e se o impacto ocorreu em uma face norte/sul ou leste/oeste (essencial para sombreamento cardinal).

---

## 🎮 Demonstrações Disponíveis

O showcase é dividido em **8 demos** interativas selecionáveis no menu lateral:

### 1. Tutorial
Uma introdução guiada e interativa para aprender os controles básicos do showcase e se familiarizar com a interface.

### 2. Basic Raycast
Demonstração fundamental do algoritmo rastreando um único raio. 
* **Funcionamento:** Mova a fonte de luz com `WASD` e mire com o cursor do mouse para visualizar detalhadamente os pontos de interseção na grade em tempo real.

### 3. Stealth System
A aplicação original do projeto de POO. Simula um sistema de inteligência artificial de patrulha.
* **Funcionamento:** Guardas patrulham o mapa projetando cones de visão (compostos de múltiplos raios DDA). Se qualquer raio tocar a colisão do jogador, o alerta é disparado. Demonstra como calcular Campo de Visão (LOS) para jogos 2D de forma performática.

### 4. Field of View (FOV)
Geração de um polígono de visibilidade dinâmica.
* **Funcionamento:** O jogador emite 360 raios ao seu redor (um para cada grau). O sistema conecta os pontos finais de impacto para renderizar o polígono de visão exato, ocultando áreas do mapa que estão atrás de obstáculos.

### 5. Lighting & Shadows
Iluminação radial dinâmica baseada em raycasting de precisão de pixel.
* **Funcionamento:** Simula uma fonte de luz omnidirecional emitindo raios para calcular sombras projetadas por obstáculos na grade em tempo real, gerando penumbras e degradês suaves.

### 6. Map Editor
Um editor de grade em tempo real.
* **Funcionamento:** Adicione paredes com **Botão Esquerdo do Mouse** e remova-as com o **Botão Direito**. Veja o comportamento dos raios DDA se adaptarem instantaneamente às mudanças de topologia.

### 7. Optics (Reflection/Refraction)
Simulação de física óptica avançada usando reflexão e refração.
* **Funcionamento:** Um raio laser de alta precisão é disparado. Ao colidir com superfícies translúcidas (água, vidro) ou espelhadas, o raio se divide: parte dele é refletida (bate e volta) e parte é refratada (entra no obstáculo sofrendo desvio angular baseado no Índice de Refração $n$ do meio físico, aplicando a Lei de Snell).

### 8. FPS Simulation
Uma simulação clássica de motor 3D retrô (estilo *Doom* / *Wolfenstein 3D*).
* **Funcionamento:** Tela dividida. O lado esquerdo mostra a visão clássica superior 2D emitindo raios na direção do olhar do jogador. O lado direito projeta esses raios em uma perspectiva pseudo-3D em tempo real.
* **Recursos Otimizados:** Correção de efeito olho de peixe, neblina de profundidade por distância, sombreamento baseado na orientação da parede (leste/oeste vs norte/sul), e cache 3D de cores pré-processadas para eliminar o estresse de Coletor de Lixo (GC).
* **Controles:** `W/S` (Mover para frente/trás), `Q/E` (Strafe lateral), `A/D` ou **Arrastar do Mouse** (Olhar/Girar a câmera).

---

## 🛠️ Como Executar o Projeto

O projeto utiliza **Java 17** e **JavaFX 21**, gerenciado pelo Maven. Ele inclui os scripts wrapper `mvnw` e `mvnw.cmd` para que você não precise instalar o Maven globalmente.

### Pré-requisitos
* **Java Development Kit (JDK) 17** ou superior instalado e configurado no seu `PATH` (ou variável `JAVA_HOME`).

### Executando a Aplicação

1. Abra o terminal na pasta raiz do projeto.
2. Execute o comando correspondente ao seu sistema operacional:

**No Windows (PowerShell ou CMD):**
```bash
.\mvnw.cmd javafx:run
```

**No Linux / macOS (Terminal):**
```bash
chmod +x mvnw
./mvnw javafx:run
```

---

## 🧪 Como Executar os Testes Unitários

Para garantir a integridade matemática das interseções do DDA e a consistência das grades, execute a suíte de testes:

**No Windows:**
```bash
.\mvnw.cmd test
```

**No Linux / macOS:**
```bash
./mvnw test
```