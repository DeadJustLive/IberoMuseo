# Ticket T-SCANNER-02 — Escáner Híbrido: Pestaña QR Patrimonial (JSON) y Coexistencia con EAN-13

## Metadatos
- **Tipo:** feat
- **Fase / Sprint:** F3 · Sprint 4 (Herramientas Técnicas y Patrimonio)
- **Rama sugerida:** `feature/T-SCANNER-02-qr-patrimonial-json`
- **Prioridad:** alta

## Contexto
El escáner actual soporta códigos de barras comerciales EAN-13 para la tienda/catálogo físico. Se requiere integrar la lectura de códigos QR que contengan estructuras JSON de fichas patrimoniales y conservación de sala de museos. Debe mantenerse la funcionalidad existente de códigos de barras intacta, permitiendo alternar entre ambos modos y probar la lectura de QR tanto con cámara en vivo como con presets de laboratorio 100% offline.

## Convenciones aplicables
- `CONV-GEN-01` — Código y modelos en inglés, mensajes al usuario en español.
- `CONV-UI-01` — Flujo UDF y separación de componentes.
- `CONV-TIP-01` — Modelado tipado estricto para la carga útil JSON del QR (`HeritageQrPayload`).
- `CONV-ERR-01` — Manejo defensivo ante JSONs con formato inválido o campos faltantes.
- `CMP-MOD-01` — Diálogo modal responsivo con control de estado interno.

## Alcance (Qué SÍ / Qué NO)
- **SÍ:**
  - Agregar selector de tipo de escáner en la cabecera del modal: `[ Código EAN-13 | Código QR Patrimonial ]`.
  - Definir modelo de datos `HeritageQrPayload` (tipo de ficha, identificador de inventario, obra, institución, estado de conservación, vínculo a catálogo).
  - En la pestaña QR (Modo Laboratorio), incluir presets sintéticos de códigos QR patrimoniales con JSONs válidos y uno corrupto para pruebas de resiliencia.
  - Implementar visor modal de Ficha Patrimonial (`HeritageQrResultDialog`) con datos parseados, formato visual limpio y acción "Vincular a Catálogo / Ver Insumos".
  - Mantener la cámara Camera2 y la lógica de laboratorio de `BarcodeScannerDialog` sin regresiones.
- **NO:**
  - Dependencias de apps externas propietarias (Google Lens) que rompan el soporte Offline / Modo Avión.

## Criterios de aceptación
- [x] El diálogo de escáner permite alternar sin trabas entre la pestaña de Código de Barras (EAN-13) y Código QR Patrimonial.
- [x] La pestaña EAN-13 sigue permitiendo simular y escanear códigos de productos de tienda hacia el catálogo.
- [x] La pestaña QR permite seleccionar presets de laboratorio que simulan la captura de un JSON patrimonial.
- [x] Al escanear/simular un QR con JSON válido, se muestra el visor de ficha patrimonial con los metadatos de conservación e inventario.
- [x] Si se escanea un QR con contenido corrupto o no compatible, se muestra un mensaje de error descriptivo sin que la app se detenga.

## Archivos afectados (previstos)
| Archivo | @kind | @limit |
| :--- | :--- | :--- |
| `features/scanner/model/ScannerModels.kt` | model | 120 |
| `features/scanner/ui/HeritageQrResultDialog.kt` | component | 150 |
| `features/scanner/ui/BarcodeScannerDialog.kt` | component | 260 |

## Casos límite (Edge Cases)
- QR con texto plano arbitrario (no JSON): el parser captura la excepción y muestra alerta de "Formato de QR no reconocido como ficha patrimonial".
- Cambio de pestaña mientras la cámara está activa: no debe reiniciar bruscamente la sesión de cámara ni provocar fugas de memoria.

## Definition of Done
- [x] Criterios de aceptación cumplidos.
- [x] Coexistencia fluida entre EAN-13 y QR.
- [x] Funcionamiento 100% verificado en Modo Avión sin caídas.
- [x] `docs/estado_proyecto.md` actualizado.
