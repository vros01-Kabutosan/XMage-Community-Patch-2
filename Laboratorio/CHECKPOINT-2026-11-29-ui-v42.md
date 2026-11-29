# CHECKPOINT UI v42 — 2026-11-29

Estado: **desplegado en cliente oficial** (aprobación de Kabutosan: "si esta todo ok despliega").
Rama de código: `ui/v40-f0-f1` commit `b72b76d836` (pusheado al fork).
Jar oficial y de laboratorio SHA256: `DBA3ABD1C31AD4A0317DC3B80D188C10522905F491DEA32CAC5FDC9BF937913B` (coincidentes).
Backups del jar oficial (v41 previo, para rollback): `Instalacion-XMage\xmage\backup-jars-1.4.63-20261129-165217_v42\cliente` y `backup-jars-1.4.63-20261129-165312_v42\cliente`.
Backup del jar anterior del laboratorio: `LAB-UI-1.4.62-V2\cliente\backup-jars-1.4.63-20261129-164012_v42`.
Captura oficial post-despliegue: `capturas-v42-oficial-165424.png` (cliente reconectado a la partida en 17171, panel alineado).
Nota: el lab tiene dos jars (`mage-client-1.4.63.jar` y `-shaded.jar`); el lanzador y el script de actualización usan el primero por orden alfabético (`-shaded`). Ambos quedaron sincronizados en v42 para que la comprobación SHA del despliegue no falle.

## Peticiones de Kabutosan atendidas en v42

1. **Indicadores del panel de jugador alineados y más grandes** (PlayerPanelExt):
   - Iconos de zona unificados a `sizeMod(20)` (antes mezclados 18/16/20 contra celdas fijas de 16, causa del desalineado).
   - Celdas del GroupLayout de iconos a `sizeMod(20)` en ambos ejes; márgenes laterales 6/4 → 2 para que quepan sin desbordar el ancho fijo de 94.
   - Fuentes de los contadores (`fontValuesZero/NonZero`) ahora escalables `sizeMod(14f)` (antes heredaban el tamaño sin escala y se veían diminutas en 4K).
   - Símbolos de maná 15 → 18.
2. **Vida más grande, mismo estilo**: `lifeLabel` bold `sizeMod(19f)` (antes 16f) y celda horizontal 30 → 38.
3. **Fases ocupando casi toda la barra blanca** (PhaseTrackBar.layoutPhaseCells): se eliminó la rama que agrupaba las píldoras medidas al centro cuando cabían; ahora siempre 7 celdas iguales a lo ancho con pad reducido (8→4·scale). `indexAt` usa el mismo pad.
4. **Sideboard (editor en partida) interfaz + accesibilidad** (DeckEditorPanel):
   - Timer y botones en español: `Enviar (X s)`, tooltip "Envía tu mazo…", `ENVIAR`, `<html>Enviar<br>en 1 min`, y botones del editor traducidos (NUEVO/CARGAR/GUARDAR/Generar/Importar/Exportar/Tierras/Validar/Salir, "Nombre del mazo:").
   - Accesibilidad: `setAccessibleName/Description` en btnSubmit y btnSubmitTimer, tooltips explicativos y foco inicial en el botón de envío (`requestFocusInWindow`) para manejo con teclado.

## Evidencia (carpeta `parches/evidencia-20261129-v42-panel-fases-sb/`)

- `v42-lab-164243.png` / `v42-lab-164328.png`: partida de humo en laboratorio; panel de jugador con columnas alineadas, iconos y números más grandes, vida protagonista mayor; X de mareo centrada en Orcish Settlers (regresión v41 OK).
- `fase-v42-164702.png` / `fase-v42-164716.png`: dump del componente PhaseTrackBar pintado; los 7 hitos repartidos de extremo a extremo de la barra con "Principal 1" activo y raíl de progreso completo.

## Pendientes

- Captura visual del editor de banquillo en partida (el humo no llega al sideboarding entre partidas); cambios de SB verificados por código, compilación y despliegue.
- Despliegue oficial v42: **ejecutado** con aprobación expresa; servidor 17171 y su BD sin tocar. Rollback: restaurar el jar desde `backup-jars-1.4.63-20261129-165217_v42\cliente`.
