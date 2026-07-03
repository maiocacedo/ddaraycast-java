# Tutorial Demo Design Spec

## Overview
Refactor `TutorialDemo.java` to use a native JavaFX UI overlay for displaying large amounts of text, instead of manually drawing text strings via `GraphicsContext`. This allows for automatic text wrapping, rich styling, and much easier maintenance when updating the tutorial content.

## Architecture & Components

### UI Overlay Management
- The `TutorialDemo` will intercept the root `StackPane` via `canvas.getParent()` during the `init(Canvas canvas)` lifecycle hook.
- A new root layout container (`HBox` or `GridPane`) will be instantiated to serve as the overlay and added to the `StackPane`.
- The `cleanup()` lifecycle hook will be implemented to safely remove this UI overlay from the `StackPane` when switching demos.

### Layout Structure
The interface will be divided into two main columns (e.g., using an `HBox` with spacing and equal width allocations):

**Left Column (Theory & Controls):**
- **O que é o Algoritmo DDA:** Explanation of the Digital Differential Analyzer. It will explain how it finds intersections on a grid cell-by-cell instead of pixel-by-pixel, making it incredibly fast for raycasting.
- **Controles Gerais:** W,A,S,D for movement, Mouse for aiming, Left/Right clicks for map editing.

**Right Column (Demos Explained):**
- **Basic Raycast:** Explanation of 360º visibility and dynamic shadows.
- **Stealth System:** Explanation of vision cones and directional AI detection.
- **Optics Demo:** Explanation of physical light simulation, reflection (mirrors), and refraction (Snell's law in glass).

### Styling
- The overlay will use native JavaFX styling (`-fx-text-fill`, `-fx-font-family`).
- Headings will use a prominent color (`#c5003c` or `#00f0ff`) and bold fonts.
- Paragraphs will use the standard gray/white text (`#b0b0c0`) with `setWrapText(true)` on `Label` or `Text` components to ensure it fits perfectly within half the window width (around 600px each column).
- The Canvas will still render the dark background `#0a0a0f` via the `render()` loop to keep the aesthetic intact.

## Error Handling & Edge Cases
- **Null Safety:** `cleanup()` must check if the overlay exists before attempting removal.
- **Resize/Switch Safety:** The UI must strictly belong to `TutorialDemo` and not leak into other demos when the user clicks the sidebar.
