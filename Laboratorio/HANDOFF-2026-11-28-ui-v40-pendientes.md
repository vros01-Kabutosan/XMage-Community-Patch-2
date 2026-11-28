# HANDOFF 2026-11-28 — UI v40 (remodelación visual, laboratorio)

**Estado:** F0–F4 implementados y verificados en laboratorio. **NO desplegado** en la instalación oficial.
**Rama de código:** `ui/v40-f0-f1` (desde `upgrade/official-1.4.63V2`), último commit de código `efda59a01b` + el de esta ronda.
**Rama de docs:** `docs-v2-20261121` en `J:\MTG`.
**Jar de referencia:** `Mage.Client\target\mage-client-1.4.63.jar` (SHA256 de la última build en `CHECKPOINT-2026-11-28-ui-v40.md`).

## Cómo retomar

1. Build: `mvn -B -q -DskipTests -pl Mage.Client package` desde `J:\MTG\Laboratorio\XMage-1.4.62V1-src`.
2. Copiar `Mage.Client\target\mage-client-1.4.63.jar` a `LAB-UI-1.4.62-V2\cliente\lib\`.
3. Laboratorio: `tools\lanzar-lab-detached.ps1` (servidor 17191 + cliente con prefs aisladas).
4. Smoke automático de partida: lanzar el cliente con
   `-javaagent:tools\smoke-agent\smoke-agent.jar=create,hotkeys` (crea mesa vs IA, arranca y abre F1);
   `=create,concede` concede y abre Game End; `=prefs` abre Preferencias; `=editor` intenta abrir el editor (hoy falla con NPE en el hook).
5. Capturas: `tools\ui.ps1 -Action capture -Out ...` con `XCP_HWND` apuntando al cliente del laboratorio (nunca al oficial).

## Qué está hecho

- **Fundación**: `ThemePalette` (tokens), `DialogKit` (escala/tipografía/roles/teclado), tema oscuro `Slate arcano` con arte de mesa histórico y retroceso por tema.
- **Barra de fases v2** (`PhaseTrackBar`): 7 hitos, combate con 5 sub-pasos, español, tokens, escala real, rail, skip, hover, F4–F11 y fallback clásico con clic derecho.
- **Chrome de partida**: barra superior compacta y en español, título corto, memoria discreta, log con superficie/tokens, mano auto-ajustada, carta grande neutra, divisores transparentes, paneles de jugador sin contadores vacíos y bordes de prioridad tokenizados.
- **Ventanas**: lobby (columnas/anchos/acciones con color), Connect, editor (nombre/tiempos/selector), torneo, draft, Game End, Pick Pile, About, peticiones, colección, descargas, Preferencias redimensionable con buscador Ctrl+F.
- **Agilidad**: overlay de atajos F1.
- **Verificación**: build OK, smoke de partida/lobby/Game End/Preferencias, `verificar-mods.sh` 66 OK / 0 fallos, capturas y checkpoints.

## Backlog restante (priorizado)

1. **Paneles de jugador**: rediseño real (vida protagonista + chips de mano/biblioteca/cementerio/exilio, prioridad visible); hoy solo se ocultó ruido.
2. **Iconografía**: migrar `resources/menu|buttons|phases|info` (213 PNG de 1 resolución) a SVG por tamaño usando `SvgUtils` y caché.
3. **Preferencias**: escalar toda la ventana con `dialogFont` (hoy solo el buscador) y recordar tamaño.
4. **Accesibilidad**: foco visible en lobby (toggles con `setFocusable(false)`), navegación Tab en tablas/diálogos, contraste AA.
5. **i18n**: filtros del lobby (Block/Standard/…), etiquetas del editor y tooltips restantes.
6. **Capturas pendientes**: editor real, Pick Pile, Preferencias (diálogo separado) y colección/descargas.
7. **Motion**: transiciones cortas (marcador de fase, hover) y estados pressed/focus homogéneos.

## Riesgos / notas

- `Select a starting player` aparece **vacío** al reincorporarse a una partida restaurada en el laboratorio (probable incompatibilidad del diálogo de elección con FlatLaf dark). Reproducir y arreglar antes de dar la UI por cerrada en partidas restauradas.
- El tema oscuro se diseñó para usarse con **FlatLaf dark**; si se elige Slate con Nimbus, parte del chrome queda claro (Nimbus ignora algunos fondos).
- No desplegar: el jar oficial, los 5 jars del cliente y el servidor 17171 no se han tocado. El despliegue exige backup + smoke final con partida real y aprobación de Kabutosan.
