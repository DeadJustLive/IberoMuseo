# Manual de Identidad Visual y Diseño de Marca

Este documento establece las directrices visuales, tipográficas y cromáticas de la marca. Su cumplimiento garantiza la consistencia estética en todos los medios y productos digitales.

---

## 🎨 Paleta de Colores

La selección cromática evoca una atmósfera clásica, elegante y profunda, combinando tonos nocturnos y grises con un acento dorado texturizado.

### 1. New Cork (Acento Principal)
*   **Muestra Visual:** `■ #B89C6B`
*   **HEX:** `#B89C6B`
*   **RGB:** `184, 156, 106`
*   **CMYK:** `0%, 15%, 42%, 28%`
*   **Uso Recomendado:** Elementos de llamada a la acción (CTA), botones destacados, bordes de acento y tipografía secundaria para títulos especiales.

### 2. Folkstone Grey (Color de Soporte)
*   **Muestra Visual:** `■ #5F677A`
*   **HEX:** `#5F677A`
*   **RGB:** `95, 103, 122`
*   **CMYK:** `22%, 16%, 0%, 52%`
*   **Uso Recomendado:** Textos secundarios, iconos secundarios, estados deshabilitados y fondos de tarjetas suaves en interfaces oscuras.

### 3. Haunted Dreams (Color Base Medio)
*   **Muestra Visual:** `■ #323754`
*   **HEX:** `#323754`
*   **RGB:** `50, 55, 84`
*   **CMYK:** `40%, 35%, 0%, 67%`
*   **Uso Recomendado:** Contenedores principales, tarjetas de información, barras de navegación secundarias y elementos de UI elevados.

### 4. Nightwalker (Color de Fondo Primario)
*   **Muestra Visual:** `■ #161A37`
*   **HEX:** `#161A37`
*   **RGB:** `22, 26, 56`
*   **CMYK:** `60%, 53%, 0%, 78%`
*   **Uso Recomendado:** Fondo general de la aplicación o sitio web, secciones amplias y bloques de contenido masivos.

### 5. River Styx (Color de Fondo Profundo)
*   **Muestra Visual:** `■ #141625`
*   **HEX:** `#141625`
*   **RGB:** `21, 23, 38`
*   **CMYK:** `46%, 41%, 0%, 85%`
*   **Uso Recomendado:** Fondos extremos de interfaces oscuras (Dark Mode puro), pies de página (footers), y tipografía principal en modo claro.

---

## 🔤 Tipografía Recomendada

Al no haber una fuente definida explícitamente en el material base, se ha elegido una combinación de alta legibilidad que mantiene el tono majestuoso y digital de la marca:

### Fuente para Títulos: **Playfair Display** (Serif)
*   **Estilo:** Serif clásica y sofisticada.
*   **Aplicación:** Encabezados (`H1`, `H2`, `H3`).
*   **Configuración CSS sugerida:**
    ```css
    font-family: 'Playfair Display', Georgia, serif;
    font-weight: 700;
    color: #B89C6B; /* New Cork para títulos */
    ```

### Fuente para Cuerpo de Texto: **Inter** (Sans-Serif)
*   **Estilo:** Neo-grotesca, limpia y optimizada para pantallas.
*   **Aplicación:** Párrafos, tablas, listas y textos pequeños.
*   **Configuración CSS sugerida:**
    ```css
    font-family: 'Inter', system-ui, sans-serif;
    font-weight: 400;
    color: #F8F9FA; /* Blanco roto para contraste sobre fondos oscuros */
    ```

---

## 📐 Aplicación Práctica en Interfaces (UI)

*   **Fondo General:** Se utiliza de base `#161A37` (Nightwalker).
*   **Estructura:** Las tarjetas de información y bloques principales usan `#323754` (Haunted Dreams).
*   **Foco Visual:** Los botones interactivos de máxima prioridad lucen el color `#B89C6B` (New Cork) con texto oscuro en `#141625` (River Styx) para garantizar la accesibilidad.
