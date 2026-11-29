# CHECKPOINT 2026-11-29 — UI v41 (mareo centrado, avatar y paneles ordenados)

**Rama de código:** `ui/v40-f0-f1` en `J:\MTG\Laboratorio\XMage-1.4.62V1-src`.
**Estado:** implementado y compilado; verificado visualmente en laboratorio (puerto 17191).
**NO desplegado** en la instalación oficial (pendiente de aprobación de Kabutosan).

## Cambios

1. **Mareo de invocación centrado y translúcido**
   - `CardPanelRenderModeImage.java` (overlayPanel): el badge pasa de la esquina
     superior derecha (se salía del borde en cartas pequeñas) al **centro** de la
     carta, tamaño `min(w,h)*0.38` acotado a [24,140] px, disco translúcido
     (alpha 70), anillo ámbar (190) y glifo crema (235): no ocupa toda la carta ni
     tapa ilustración/texto. Se conserva la niebla inferior existente.
   - `CardRenderer.java` (`drawOverlays`, modo texto): la X pasa de cubrir
     20%–80% con trazos 7/5 px a un cuadrado centrado 35%–65% con trazos
     escalados y alpha 140/110; se elimina el triángulo relleno oscuro.
2. **Ventana del avatar (vida)** — `HoverButton.java`: `centerTextArea` pasa de
   `(5,18,75,40)` (número gigante sobre la cara) a un badge compacto
   `(44,3,34,22)` con píldora oscura translúcida y borde ámbar; fuentes 17/15/13/11.
   La preferencia `KEY_DISPLAY_LIVE_ON_AVATAR` se respeta (solo cambia el dónde).
3. **Panel de jugador ordenado** — `PlayerPanelExt.java`:
   - Vida protagonista: fila centrada con corazón + número en negrita 16 pt.
   - Columnas fijas (icono 18 + valor 20) y filas reapareadas para que los
     contadores ocultos no dejen celdas sueltas: mano|biblioteca,
     cementerio|exilio, energía|veneno, experiencia|rad, ticket, manás W|R U|G B|C.
   - Iconos de zona normalizados a 20 px (biblioteca/cementerio/exilio/comando).
   - Altura dinámica: `fitPanelHeight()` recalcula el alto preferido al cambiar
     visibilidades (elimina el hueco muerto bajo los contadores).
   - `zonesPanel`: etiqueta de comando alineada a la columna de valores.

## Verificación en laboratorio

- Build: `mvn -B -q -DskipTests -pl Mage.Client package` OK (jar 23 603 424 B).
- Jar copiado a `LAB-UI-1.4.62-V2/cliente/lib/`; lab arrancado con
  `lanzar-lab-v41-smoke.ps1` (servidor 17191 en 12–14 s + cliente con smoke-agent).
- Capturas: `LAB-UI-1.4.62-V2/capturas/v41-lab-020802.png`, `v41-lab-020822.png`,
  `v41-lab-021212.png`, `v41-lab-021257.png`: badge de vida en la esquina del
  avatar (cara visible), vida protagonista y columnas alineadas en ambos paneles.

## Pendientes (ver HANDOFF-2026-11-29-ui-v41-pendientes.md)

- `libraryLabel` muestra "..." en vez del número (elisión por ancho); revisar
  `setTextForLabel`/ancho de celda de biblioteca.
- El smoke-agent (`create,hotkeys`) se queda en el diálogo de mulligan: no hay
  captura con criaturas en mesa, falta evidencia visual del badge de mareo nuevo.
- Despliegue oficial pendiente de aprobación (exige cerrar cliente oficial + backup).
