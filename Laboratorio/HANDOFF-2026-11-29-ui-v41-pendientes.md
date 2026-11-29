# HANDOFF 2026-11-29 — UI v41 pendientes (mareo/avatar/paneles)

**Punto exacto de continuación:** rama `ui/v40-f0-f1` de
`J:\MTG\Laboratorio\XMage-1.4.62V1-src`, últimos commits v41 + microfixes + fix de
fuente de valores (sin commitear al cierre del 2026-11-29; ver estado git).
Laboratorio montado con `J:\MTG\Laboratorio\lanzar-lab-v41-smoke.ps1` (modo
`create,play`) y capturas con `J:\MTG\Laboratorio\capturar-lab-v41.ps1`
(`-WaitSeconds 110`), recortes con `J:\MTG\Laboratorio\crop-sonda.ps1` (usa la
captura más reciente; ajustar regiones Y según alto del panel).

## Pendiente 1 — libraryLabel mostraba "..." : RESUELTO 2026-11-29

Causa raíz (demostrada con volcado runtime en `debug-panel.txt`): los valores del
panel usan `fontValuesZero/NonZero`, que se derivaban de `this.getFont()` —y ese
font YA venía escalado por `sizeMod()` en `createAllComponents` (línea ~133)—,
produciendo doble escalado (font 41 px en lab con GUI scale alto). "53" en bold a
41 px mide 48 px y no cabe en la celda de 46 px → JLabel elisiona a "...".
Los valores de 1 dígito sí cabían, por eso solo fallaba biblioteca.
Fix aplicado en `PlayerPanelExt.createAllComponents`:
`fontValuesZero/NonZero = this.defaultFont.deriveFont(Font.PLAIN/BOLD)` (sin
re-escalar). Además las celdas de labels de zona quedaron fijas
`sizeMod(24), sizeMod(24), sizeMod(24)` en el GroupLayout (horizontal y vertical).
Evidencia: capturas `v41-lab-025027.png` y `v41-lab-030633.png` (biblioteca 53/60
visible, columnas alineadas, vida protagonista, badge de vida en esquina del
avatar sin tapar la cara).

## Pendiente 2 — smoke-agent modo play: mulligan dentro de GamePane

`SmokeAgent.java` (LAB-UI-1.4.62-V2/tools/smoke-agent/) tiene ahora modo `play`:
tras entrar en GamePane resuelve mulligan y pulsa F2 (pasar prioridad) vía
inputMap/actionMap cada 1,2 s durante 5 min. Compilar SIEMPRE con
`javac --release 8` (el cliente del lab corre con JRE 1.8.0_201) y empaquetar con
`jar cfm smoke-agent.jar MANIFEST.MF -C classes .` (incluir clases internas
`SmokeAgent$*.class`, si no el cliente muere al arrancar). Si el jar está
bloqueado: `matar-lab.ps1` antes.
Estado: los pases F2 funcionan (log `pases F2: N`), pero el mulligan no se
resuelve: el volcado `dumpUI()` (log cliente-lab.log, ~26 s) muestra que los
botones "Mulligan" (x2) viven DENTRO de `GamePane` (55 botones), no en un diálogo
con título/label "mulligan"; por eso `findMulliganKeep()` no los encuentra.
Siguiente paso: en `findMulliganKeep()`, escanear directamente los botones de
`mage.client.game.GamePanel`/GamePane y pulsar el que tenga texto
`(?i)^keep.*$` (o el par del botón "Mulligan" que corresponda a mantener mano);
si ninguno, volcar todos los textos de botones de GamePane una vez para
identificarlo. Con mulligan resuelto, la IA juega criaturas y el badge de mareo
centrado será visible en capturas (+110 s / +155 s).

## Pendiente 3 — despliegue oficial

NO desplegado. Requiere: aprobación expresa de Kabutosan, cerrar cliente oficial,
backup de jars en `Instalacion-XMage\xmage\backup-jars-*`, y NUNCA tocar el
servidor oficial 17171.

## Prompt listo para el siguiente worker

> Continúa la UI v41 de XMage en J:\MTG\Laboratorio\XMage-1.4.62V1-src (rama
> ui/v40-f0-f1). Lee CHECKPOINT-2026-11-29-ui-v41.md y este HANDOFF. Completa el
> modo play del smoke-agent (pendiente 2) para resolver el mulligan pulsando el
> botón Keep dentro de GamePane, relanza el lab (`lanzar-lab-v41-smoke.ps1`),
> captura (`capturar-lab-v41.ps1 -WaitSeconds 110`) y verifica el badge de mareo
> centrado y translúcido sobre una criatura con mareo. Commitea los cambios de
> código en ui/v40-f0-f1 y la doc en docs-v2-20261121. Después despliega en
> oficial SOLO con aprobación de Kabutosan (backup previo).
