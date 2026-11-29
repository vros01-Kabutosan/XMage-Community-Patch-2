# CHECKPOINT 2026-11-29 — UI v41 (mareo centrado, avatar y paneles ordenados)

**Rama de código:** `ui/v40-f0-f1` en `J:\MTG\Laboratorio\XMage-1.4.62V1-src`.
**Commits:** `dad4583043` (v41), `6243b0aa89` (hotfix fuente/celdas),
`b44ad42320` (fix X del mareo), pusheados al fork.
**Estado:** implementado, compilado y verificado en laboratorio (puerto 17191),
incluida evidencia visual del mareo con criaturas en mesa.
**Desplegado** en el cliente oficial el 2026-11-29 con aprobación de Kabutosan:
jar SHA256 `1CCDB3B44AF552E300AED02EA38F1B301A7BF3F636B3D0E497483D7513D395D1`
(idéntico al verificado en lab), backup del jar anterior en
`Instalacion-XMage\xmage\backup-jars-1.4.63-20261129-161618_v41\cliente\`.
Servidor oficial 17171 y su DB intactos (estaba parado y no se tocó).

## Cambios

1. **Mareo de invocación centrado y translúcido**
   - `CardPanelRenderModeImage.java` (overlayPanel): el badge pasa de la esquina
     superior derecha (se salía del borde en cartas pequeñas) al **centro** de la
     carta, tamaño `min(w,h)*0.38` acotado a [24,140] px, disco translúcido
     (alpha 70), anillo ámbar (190) y glifo crema (235): no ocupa toda la carta ni
     tapa ilustración/texto. Se conserva la niebla inferior existente.
   - `CardRenderer.java` (`drawOverlays`, modo MTGO/texto): X centrada en el
     cuadrado 35%–65% de la carta, dos diagonales por capa (blanca alpha 140,
     negra alpha 110) con trazos escalados; se elimina el triángulo relleno
     oscuro. Fix `b44ad42320`: el `drawPolygon` original cerraba el polígono con
     barras horizontales (reloj de arena); ahora son `Line2D` sueltos = X real.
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

- Build: `C:/Users/vros0/apache-maven-3.9.6/bin/mvn.cmd -B -q -DskipTests -pl Mage.Client package` OK.
- Jar copiado a `LAB-UI-1.4.62-V2/cliente/lib/` (jar anterior respaldado en
  `LAB-UI-1.4.62-V2/backup-jars-v41a/`); lab arrancado con
  `lanzar-lab-v41-smoke.ps1` (servidor 17191 + cliente con smoke-agent `create,hotkeys,play`).
- Capturas de paneles/avatar: `v41-lab-025027.png`, `v41-lab-030633.png`
  (biblioteca 53/60 visible, columnas alineadas, vida protagonista, badge de vida
  en esquina del avatar sin tapar la cara).
- Evidencia de mareo (criaturas en mesa, modo MTGO): el smoke-agent exporta la
  carta renderizada (`renderCard` por reflexión) y una pantalla con Robot en el
  instante en que `hasSickness()` es true. Carpeta commiteable
  `parches/evidencia-20261129-v41-mareo/`:
  - `01-antes-fix-reloj-de-arena.png`: Wall of Blossoms con mareo, símbolo en
    forma de reloj de arena (bug del polígono cerrado).
  - `02-sin-mareo-limpia.png`: la misma carta sin mareo, sin símbolo.
  - `03-despues-fix-X-centrada.png`: Birds of Paradise con mareo, X centrada
    translúcida sobre la ilustración, texto legible.
  - `04-pantalla-partida-con-mareo.png`: pantalla completa en el momento del mareo.

## Pendientes

- Ninguno de código. Despliegue oficial realizado el 2026-11-29 (cliente solo;
  arranque verificado con `capturas-v41-oficial-161649.png`; el mensaje de
  servidor offline es esperado porque 17171 estaba parado y no se tocó).
- Resueltos en esta sesión: elisión "..." de biblioteca (hotfix `6243b0aa89`),
  mulligan/starting-player/descartes automatizados en el smoke-agent, y forma de
  reloj de arena del mareo (fix `b44ad42320`). Detalle en
  `HANDOFF-2026-11-29-ui-v41-pendientes.md`.
