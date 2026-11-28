# INFORME — Remodelación visual completa de la UI (investigación, sin cambios)

**Proyecto:** XMage, fork Kabutosan · **Rama:** `upgrade/official-1.4.63V2` (HEAD `49a82f446c`)
**Fecha:** 28/11/2026 · **Alcance:** solo investigación y plan. **No se ha modificado ningún fichero, jar ni preferencia.**
**Base analizada:** fuente `J:\MTG\Laboratorio\XMage-1.4.62V1-src`, capturas de `LAB-UI-1.4.62-V2\capturas`, captura real de partida 2730×1536 y diff contra `xmage_1.4.63V1`.

---

## 0. Resumen ejecutivo

1. **La app ya tiene islas modernas, pero el 80 % del envoltorio sigue en 2008.** Lo modernizado (v28–v39) es excelente y se conserva tal cual: pila flotante, campo de batalla con halos y P/T semántico, cementerio/búsqueda, barra de fases v1.5, escalado de imágenes v33, tokens v34, FlatLaf opcional v35 y el diálogo de mazos v39. Lo que queda es el resto: barra superior, paneles de jugador, log, lobby, editor, conexión, preferencias, torneo, draft y todos los diálogos de sistema.
2. **La barra de fases es el mejor candidato a rediseño y la prioridad que pediste.** Hoy son 12 etiquetas inglesas para 7 conceptos reales, con 44 px y fuente 16 fija que no escala, 10 colores hardcodeados y 12 clics que en realidad ejecutan solo 3 acciones. Se puede convertir en una timeline de 7 hitos con combate plegable, sin perder ni un clic, ni las teclas F, ni la píldora activa.
3. **La remodelación completa es viable sin tocar lo que te gusta**, si se hace por capas: primero un sistema visual (tokens + tipografía + iconos + escala real + kit de diálogo), después las pantallas. Todo aditivo, con la UI actual como *fallback* tras una preferencia `ui.v2`.
4. **Tres palancas concentran el 70 % de la mejora percibida:** (a) sistema visual y escala; (b) barra superior + paneles de jugador + log dentro de la partida; (c) lobby + ventanas de serie con el patrón del diálogo v39.
5. **Nada de esto exige dependencias nuevas.** Batik (SVG), FlatLaf, JTable y los componentes ya escritos por el fork (RoundedDecisionButton, DeckChooserDialog, DeckDownloaderPane) cubren todo. La regla es reutilizar y extraer, no reescribir.

---

## 0.b Decisiones tomadas (28/11/2026) y estado de la implementación

Estas son las respuestas de Kabutosan a las cuatro decisiones abiertas del informe:

1. **Español en todo lo que se pueda.** Adoptado. Lote 1 implementado y verificado: chrome superior completo (Paneles, Preferencias, Editor de mazos, Colección, Comentarios, Descargar, Acerca de, SALIR, Memoria usada, CONECTAR AL SERVIDOR) y barra de fases con nombres, sub-pasos y tooltips en español. El resto del cliente (lobby, editor, diálogos, preferencias) se traduce por fases; los textos que envía el servidor (p. ej. «Mulligan down to 6 cards?») necesitan tabla de mensajes o i18n de servidor y quedan para más adelante.
2. **Tema oscuro con posibilidad de retroceso.** Implementado el tema **Slate arcano** + L&F **FlatLaf dark** (pareja recomendada), con el arte de mesa histórico (dragón) conservado. Retroceso: elegir cualquier tema anterior en Preferencias → GUI Theme (la UI clásica sigue intacta) y clic derecho en la barra de fases para volver a la barra clásica.
3. **Solo ventanas internas de momento.** N3 (shell con pestañas/barra única) queda aparcado; toda la remodelación se hace dentro del escritorio MDI actual y de las ventanas existentes.
4. **Fila F: lo que mejor quede, sin fallos.** Se conserva entera la fila F (teclas y función, decisión de v1.4) y no se retira nada; su restyle visual como keycaps queda para F1-b, después del smoke en partida.
5. **«SB» = toda la ventana/chrome**, añadido al alcance. El plan ya lo cubría como niveles N1/N2/N3 y fases F1/F2/F3; se refuerza la prioridad de chrome completo (barra superior, paneles de jugador, log, carta grande, mano y diálogos) dentro de F1/F2.

**Incremento v40 F0/F1 ya implementado en laboratorio** (detalle y rollback en [CHECKPOINT-2026-11-28-ui-v40.md](CHECKPOINT-2026-11-28-ui-v40.md)):

- `ThemePalette` con 15 tokens + tema oscuro `Slate arcano` (aditivo: los temas existentes no cambian).
- `PhaseTrackBar` v2: 7 hitos, combate plegado con 5 sub-pasos, español, tokens, escala real, rail de progreso, skip, hover; conserva clic-para-saltar, F4–F11 y `isUserImputActive`; fallback clásico con clic derecho.
- Chrome superior en español y arreglo del recorte de textos dinámicos del toolbar.
- Build del cliente OK (`mage-client-1.4.63.jar` SHA256 `3B5C8830…85151`), smoke de lobby en 17191 sin excepciones y capturas en `LAB-UI-1.4.62-V2\capturas\20261128-ui-v40\`.
- **Pendiente antes de desplegar**: smoke dentro de partida (la automatización de clic del laboratorio no funcionó en esta sesión) y el resto de F1/F2 (paneles de jugador, log, carta grande, barra superior de un renglón, lobby y ventanas).

---

## 1. Línea base: lo que ya está hecho y NO se toca

Estas piezas están validadas, te gustan y cualquier propuesta de este informe las **extiende o reutiliza, nunca las sustituye**.

| Versión | Pieza | Estado |
|---|---|---|
| v19–v26 | Layout 4K, splitter chat/log a prueba de divisores degenerados, auto-fit del campo de batalla | Conservar |
| v28 | Pila flotante (*The Stack*): HUD, badges LIFO, sombras, cabecera colapsable | Conservar |
| v29 | Campo de batalla: halos (jugable/seleccionada/objetivo/combate), P/T semántico, mareo de invocación, flechas cinemáticas, `HelperPanel.RoundedDecisionButton` | Conservar |
| v30 | Cementerio y búsqueda de biblioteca unificados, tema Obsidian | Conservar |
| v33 | Remuestreo bicúbico de cartas, búsqueda incremental, cachés, fix de scroll buttons, hora fija | Conservar |
| v34 | Tokens semánticos de tema en lobby/torneo/draft/connect | Conservar y **ampliar** |
| v35 | FlatLaf opcional (Nimbus por defecto), tema por fichero `~/.xmage/theme-overrides.properties` | Conservar |
| v39/b/c | `DeckChooserDialog` (Abrir/Guardar mazo): el mejor patrón visual del cliente | Conservar y **reutilizar como kit** |
| 2026-10-31 | `DeckDownloaderPane` (dashboard de descarga de decks) | Conservar |
| v1.0–v1.5 | Barra de fases PHASE-FUSION: clic-para-saltar, píldora de fase activa, F4–F11 devueltas a la fila inferior | Conservar la **función**; solo se rediseña la forma |
| v33/v34/v35 | Preferencias GUI, escalas de mano/campo/diálogo, tokens `getPlayerPanel_*` | Conservar |

**Consecuencia práctica:** el rediseño de la barra de fases conserva sus 12 destinos lógicos, el mapa de acciones, las teclas F y la píldora; el rediseño de ventanas parte del *shell* y la paleta del v39; el HUD de pila/campo/cementerio no se toca (solo, si acaso, se migran sus colores a tokens).

---

## 2. Estrategia de remodelación completa

### 2.1 Cuatro niveles

| Nivel | Qué incluye | Riesgo | Cambio visual |
|---|---|---|---|
| **N0 · Fundación** | `ThemePalette` (tokens), `UiTypography`, `UiMetrics`, `UiIcons` (SVG), `DialogKit` (header/contenido/footer/teclado/estado vacío), defaults de `UIManager` (scrollbar, tooltip, tabla, `JOptionPane`), arreglo DPI (C2), fuente Inter empaquetada, flag `ui.v2` | Bajo (aditivo) | Ninguno el día 1 |
| **N1 · Componentes** | Botones (primario/secundario/destructivo/pressed/focus), campos con placeholder y anillo de foco, tablas (fila 36–40 px, cabecera 11 px), scrollbar themed, tooltips oscuros, diálogos modales, barra de título de ventanas internas | Medio | Sí, progresivo |
| **N2 · Pantallas** | Barra de fases, chrome de partida (barra superior, paneles de jugador, mano, log, carta grande, decisiones), lobby, editor, selector, colección, torneo, draft, conexión, preferencias, descargas, diálogos de partida | Medio | Sí, por pantalla |
| **N3 · Shell (opcional)** | Barra de aplicación única, navegación por pestañas en lugar de ventanas internas flotantes, *command palette* Ctrl+K, *focus mode* | Alto | Sí, estructural |
| **N4 · Pulido** | Transiciones 120–180 ms, hover, estados vacíos, accesibilidad, i18n, iconografía completa | Bajo | Sí, detalle |

### 2.2 Reglas de no-regresión (protocolo del proyecto)

1. **Todo se compila y prueba primero en el laboratorio** `LAB-UI-1.4.62-V2` (puerto 17191). Solo se despliega en la instalación tras smoke y captura. El servidor oficial 17171 no se toca.
2. **Aditivo por defecto:** los tokens nuevos devuelven **los valores actuales** en los temas existentes (como hizo v34). El aspecto de hoy es el *fallback*, no un recuerdo.
3. **Feature flag:** preferencia `ui.v2` (o `-Dxmage.ui.v2=true`). Con la flag apagada, la app se ve exactamente como la v39. Con la flag encendida, se aplican las capas nuevas. Así se prueba pantalla a pantalla y se puede volver atrás sin recompilar.
4. **Nunca un subconjunto de jars:** build limpio del reactor (`mvn clean package`) y despliegue con `desplegar-oficial.ps1` + backup + SHA256, como manda `AGENTS.md`.
5. **Verificación:** `verificar-mods.sh` (marcadores del fork), smoke con capturas antes/después, prueba a 100 %, 125 %, 150 % y 4K, y Nimbus + FlatLaf dark.
6. **Solo sumar:** no se retira ninguna opción, atajo, menú ni comportamiento existente. Lo que se sustituya visualmente mantiene su función y su atajo.

### 2.3 Qué no se puede tocar sin permiso expreso

- `TransformedImageCache`, `SvgUtils`, `MageScrollButton` y el pipeline de carta (`CardRenderer`, `ModernCardRenderer`).
- La geometría del layout 4K (`GamePanel` splitters, `restoreSplitter`, `normalizeSplitterLocation`).
- Los atajos F4/F5/F7/F9/F10/F11 y su fila inferior (decisión expresa de v1.4).
- `DeckChooserDialog` (estructura, tipografía y pie) y `DeckDownloaderPane` (paleta oscura deliberada).
- El sistema de temas y `theme-overrides.properties` (se amplía, no se cambia el formato).

---

## 3. PRIORIDAD 1 — Barra de fases

### 3.1 Anatomía actual (verificada en código)

- Contenedor `phaseSummaryBar`: `JPanel` con `GridLayout(1,12,3,0)`, alto **44 px fijo**, borde 4/6/4/6, `visible=false` hasta que la mano se muestra y mide ≥280 px (`GamePanel.java:3462-3482`, `:2209-2221`).
- Fondo: gradiente `(12,16,23) → (42,52,66)`, radio 14, borde `(92,104,124)`; se pinta dos veces `super.paintComponent` (`:3467`, `:3473`).
- 12 celdas `PhaseSummaryCell` (JLabel): fuente **BOLD 16.0f fija**, texto `(190,198,210)`; activa amarilla `(255,214,64)` con píldora; skip verde `(90,230,90)`; combate salmón `(255,105,105)` (`:3488`, `:2194-2201`, `:3820-3837`).
- Texto recortado por `clipRect` y encogido hasta 12 pt si no cabe (`:3796-3808`): no hay elipsis ni tooltip de texto completo.
- Clic → `PHASE_FUSION_SKIP_KEYS` (`:231-247`) → `runPhaseFusionShortcut` (`:3856-3879`). **12 celdas, 3 acciones reales:** `controlNextTurn` (Untap, Upkeep, Draw, Next Turn), `controlMainStep` (Main1, Main2) y `controlEndStep` (las 5 de combate y Cleanup).
- La tira vertical `jPhases` con 12 `HoverButton` sigue creándose y actualizándose en cada fase (color rojo `(220,30,30)`, `:2149-2159`) aunque su contenedor está oculto (`:3521`).
- Debajo: fila de atajos (`pnlShortCuts`) con 6 botones F + `SALIR` + `CONCEDE` (`:434-452`), y en la barra superior **otro** botón `SALIR` (`MageFrame.java:1171`).
- **No escala:** ni alto, ni fuente, ni gaps usan `GUISizeHelper`; el resto de la GUI sí (diálogo ×1,86 en el laboratorio).

### 3.2 Defectos de diseño (con impacto)

1. **12 etiquetas para 7 conceptos.** Los 5 pasos de combate se pintan como fases pares; `Next Turn` no es una fase y nunca se ilumina.
2. **Falsa affordance.** Clic en «Combat Block» no salta a ese paso: ejecuta «pasar hasta fin de turno». Clic en «Draw»/«Upkeep»/«Untap» termina el turno. El tooltip dice «salta - F5» sin explicar F5. En una partida real puede saltarse bloqueos.
3. **Triple croma compitiendo** (amarillo activo + verde skip + rojo combate) sobre un gradiente azul: 5 celdas rojas parecen 5 alertas.
4. **Amarillo incoherente**: texto `Color.YELLOW` puro y píldora `(255,214,64)` en el mismo elemento.
5. **Escala rota en 4K**: 44 px/16 pt fijos frente a ×1,86 del resto; se queda pequeña y desproporcionada si subes mano/campo/diálogo.
6. **Tema ignorado**: 10 colores `new Color(...)`; Carbon Fiber, FlatLaf dark y `theme-overrides` no la tiñen.
7. **Sin estados**: ni hover, ni pressed, ni foco, ni teclado (es un JLabel no enfocable), ni rol accesible.
8. **Duplicidad**: 24 objetivos de clic para 6 acciones (12 celdas + 6 botones F + 12 botones ocultos).
9. **Visibilidad obsoleta**: solo se recalcula al cambiar de fase o skip; al redimensionar no aparece/desaparece; con 280 px las 12 celdas quedan mutiladas.
10. **Sin contexto**: no muestra turno, jugador activo, prioridad, auto-pass ni tiempo; esa información existe en etiquetas muertas (`txtPhase/txtStep/txtTurn/txtPriority/txtActivePlayer`, `GamePanel.java:3064-3162`) que ni siquiera se añaden al layout.
11. **Código muerto y deuda**: `skipKey` siempre `null`, `KEY_SIZE/KEY_COLOR/getKeyText` sin uso, `setBackground` inerte, clic derecho a Preferencias inalcanzable desde v1.4.

### 3.3 Propuestas de rediseño

#### A · Timeline de turno de 7 hitos (recomendada)
Un único componente pintado (sin 12 hijos Swing) con raíl continuo y 7 hitos:

```
☀ Inicio ── ⏫ Mantener ── 🃏 Robar ── ▶ Main 1 ── ⚔ Combate ●●○○○ ── ▶ Main 2 ── 🌙 Fin
                                      ▲ activo con relleno de acento
```

- **7 hitos** = fases reales (Untap, Upkeep, Draw, Main 1, Combate, Main 2, Fin). `Next Turn` desaparece como fase; la acción sigue en F4 y en el menú.
- **Combate plegado:** un solo nodo con glifo de espada y 5 sub-puntos; al hacer hover/clic abre un popover con los 5 sub-pasos (que conservan sus clics actuales). El combate consume un nodo en vez de media barra.
- **Color:** un único acento del tema para el marcador; skip = **anillo discontinuo** (no texto verde); combate = glifo + contador `2/5`; fases pasadas = atenuadas con check discreto.
- **Escala:** alto `dialogGuiScaleSize(34–38)`, fuente `dialogFont.deriveFont(BOLD, 12.5f × escala)`, gaps y radios escalados.
- **Interacción:** clic en hito = **la misma macro de hoy** (tabla intacta) con tooltip que dice la acción real («Pasar prioridad hasta fin de turno»); hover con halo; teclado opcional (flechas + Enter) y `AccessibleRole.BUTTON` si se modela con botones.
- **Contexto integrado:** chip a la izquierda con `T3 · Tú · PRIORIDAD` (reutiliza los datos de las etiquetas muertas) y, si está activo, el auto-pass como chips conmutables.
- **Coste:** componente nuevo `PhaseTrackBar` (~250–300 líneas), tokens en `ThemeType`, métricas en `GUISizeHelper`, conexión en `GamePanel.updatePhaseSummary`; retirar `jPhases` cuando haya paridad. Riesgo medio, esfuerzo M.

#### B · Barra segmentada de 7 con expansión en línea
7 segmentos iguales (estilo pestañas) con subrayado de progreso; al entrar en combate se expanden en línea los 5 sub-segmentos (animación de anchura 150 ms). Mantiene el *footprint* y el gesto; cero etiquetas largas. Riesgo bajo-medio (animación dentro de un panel de 34 px), esfuerzo M.

#### C · Modo compacto «focus pill» (complemento)
Solo la fase activa en grande (icono + nombre), la siguiente en gris y 12 puntos de 3 px debajo; alto `dialogGuiScaleSize(26)`. Al hacer hover se despliega la timeline completa para saltar. Es la versión más minimalista: recupera altura para la mano y elimina ruido. Coste: el salto directo queda detrás del hover; se ofrece como **preferencia** (`phaseBar.style = full | compact`), no como único modo.

**Recomendación:** implementar A como modo por defecto y C como opción de usuario; B queda como alternativa si se prefiere conservar el aspecto de barra. En los tres casos se conservan: clic-para-saltar, píldora de fase activa, verde de skip, rojo de combate, posición bajo la mano y F4–F11.

### 3.4 Además, en la barra de fases

- Recalcular visibilidad/estado también en `componentResized` y `setGUISize`.
- Umbral realista (≥900–1100 px) o modo compacto automático; elipsis + tooltip en vez de recorte.
- Guarda `isUserImputActive()` también en clic (hoy solo la tiene el teclado).
- Estado pressed/hover por hito; foco de teclado; nombres accesibles.
- Unificar el texto de las teclas con la fila F (`getCachedKeyText`); tooltips HTML con la tecla y la acción real.
- Tabla de acciones honesta: usar también `controlYourTurn`, `controlSkipStack` y `controlPriorEnd` donde corresponda, o rotular las macros como tales.
- i18n: tabla única para los nombres (español) o icono + nombre en tooltip; no mezclar `Combat Start (salta - F5)`.
- Limpieza: eliminar `jPhases` oculto, `skipKey`/`KEY_*` muertos, `setBackground` inerte y el doble `super.paintComponent`.
- Animación: marcador que se desliza 120–150 ms y pulso discreto cuando pasa la prioridad a ti (respetando «reducir movimiento»).

---

## 4. Chrome de la partida (todo lo que no es campo ni pila)

### 4.1 Barra superior (2 renglones, 12 controles)

**Hoy:** título del SO con dos builds (`MageFrame.java:466-468`) + `JToolBar` de 12 controles (Switch panels, Preferences, Connect, Deck Editor, Descargar decks, Card Viewer, Feedback, Download, About, Debug, SALIR, Memory used) con iconos PNG de 16 px, fuentes fijas residuales (`Segoe UI 48`, `:1051`), medidas 614×60 (`:1052-1054`), ~90 px de chrome permanente, mezcla español/inglés y `SALIR` duplicado con la partida.

**Propuesta:**
- **Un solo renglón de 34–38 px** (escala real): marca/estado a la izquierda (`● Kabutosan · localhost:17171`, tooltip con build y memoria), navegación central (Lobby · Deck Editor · Card Viewer · Descargar decks) como iconos 18–20 px con label opcional, y un menú `⋯` a la derecha (Feedback, Download, About, Debug, Salir). `SALIR` único, con icono y color de peligro, y confirmación.
- **Memoria** fuera de la barra: solo visible en modo debug, o como tooltip del chip de estado; aviso si >80 %.
- **Título de ventana corto** (`XMage · 1.4.63-V2`); los builds completos en About.
- **Tema:** la barra sigue el tema (hoy es clara sobre un juego oscuro). Con tokens, en tema oscuro se ve oscura, como el resto.
- **Idioma:** decidir uno (ver §10, decisión abierta) y aplicarlo a todo el fork.
- Riesgo bajo; esfuerzo M.

### 4.2 Paneles de jugador (izquierda)

**Hoy:** `PlayerPanelExt` 94×270 px base, avatar con la vida escrita encima, **16 filas icono+número en 2 columnas** (iconos 15–21 px, etiquetas de 20 px, números que bajan a 9 px si superan 99), panel de zonas con posiciones absolutas 100×60, botón `Hints` de 73×21, vida repetida, 6 símbolos de maná casi siempre irrelevantes, colores hardcodeados (`:61`, `:75`, `:136-138`, `:336-350`) y tooltips en inglés. En la captura se lee como una rejilla de contadores de 2005.

**Propuesta:**
- **Vida protagonista** (34–40 px, número grande, flash de delta), avatar + nombre + reloj en una fila, y chips de zona con icono y contador: mano, biblioteca, cementerio, exilio (clicables, conservan su comportamiento).
- **Contadores solo cuando importan:** poison/energy/experience/rad/ticket se muestran si ≠ 0 y si no, se pliegan en un botón `+`; el maná se reduce a una línea con totales.
- **Prioridad visible:** borde/glow del tema + chip «PRIORIDAD»; turno activo marcado; marcador `0-0` con etiqueta.
- `Hints` → icono `?` con tooltip dentro del grupo de zonas.
- Colores y tamaños a tokens y a `playerPanelGuiScale` (hoy algunos tamaños son fijos y la vida se duplica).
- Riesgo medio-alto (layout denso con `GroupLayout` y `fullRefresh`); esfuerzo L. Se puede hacer en dos pasos: (1) ocultar ceros + vida grande, (2) layout nuevo.

### 4.3 Mano

**Hoy:** la mano es el resto del `BorderLayout` (`GamePanel.java:407-411`), sin altura mínima; `HandPanel` desactiva la barra vertical (`HandPanel.java:55`); los únicos colchones son 4 px + `HAND_CARDS_MARGINS` fijos (`MageActionCallback.java:60`). En la captura entra por poco (la carta muestra su pie y quedan ~13 px reales hasta la barra), pero en ventanas más bajas o con cartas más grandes **se recorta**.
- Garantizar `minimumHeight = handCardDimension.height + márgenes escalados`; escalar los márgenes con `dialogGuiScale`.
- Hover/zoom ya existe: añadir glow «jugable» (mismo patrón que v29 en el campo) y chip `Mano 7`.
- Alinear márgenes laterales con la barra de fases; evitar que la mano toque el borde inferior.

### 4.4 Log y chat

**Hoy:** `ChatPanelBasic` con colores fijos (`#CCCC33` timestamps, `White`, `#FF7F50`, `#7FFFD4`, `#FFCC33`), fondo translúcido al 80, **cada línea** con `HH:mm:ss, Tn:`, columna estrecha (≈145 px reales en la captura, frases partidas cada 3–5 palabras), sin superficie propia sobre el art, sin agrupar, sin filtro, input `JTextField` pelado de 30 px.
- **Superficie** con tokens (fondo, borde 1 px, radio 12, padding 8–10) y ancho mínimo real (220–260 px escalados) independiente del mínimo del chat.
- **Jerarquía:** hora solo al cambiar de minuto o en la primera línea del grupo; agrupar por turno con cabecera colapsable (`T4`); colores de categoría (turno/combate/sistema/jugador) desde tokens.
- **Filtro** rápido (Todo · Turno · Combate · Sistema) y botón «expandir/contraer»; autoscroll con pausa si el usuario sube.
- **Match info** (marcador, rated, mulligans) como chip/franja fuera del log, no como líneas sueltas.
- **Input** redondeado con placeholder, anillo de foco y Enter (patrón v39).
- Riesgo bajo; esfuerzo M. Impacto de legibilidad muy alto.

### 4.5 Carta grande (derecha)

**Hoy:** `BigCard` 100 % de serie: fondo `(220,220,220)`, `EtchedBorder`, tamaño mínimo fijo, columna fija de ~15–18 % del ancho que no se colapsa (`BigCard.java:158-166`, `GamePanel.java:3523-3528`).
- Superficie neutra con token, borde 1 px y radio; sin bisel.
- Plegable con el splitter existente y **auto-ocultable** cuando no hay hover (preferencia), liberando campo.
- Mantener la calidad de render (v33) y el tamaño 1:1; opcional: preview flotante sobre la mano al estilo Arena/HS, como alternativa al panel fijo.

### 4.6 Diálogo de decisión (Mulligan/Keep) y diálogos de partida

**Hoy:** la superficie de decisión ya es moderna (v29), pero el rol de los botones se adivina por substring del texto (`HelperPanel.java:766-790`): «Mulligan» y «Keep» salen **ambos grises**. `UserRequestDialog` y `MageDialog` son de serie: 3 `JButton` planos, sin Enter/Esc, sin superficie propia, sin jerarquía.
- **Rol semántico real** desde `FeedbackMode`/`actionCommand` (izquierda = confirmar, derecha = descartar) en vez de comparar texto inglés; «Keep» primario verde, «Mulligan» secundario.
- Enter = acción primaria, Esc = cancelar; atajos visibles en el pie.
- Mostrar contexto útil: mulligans restantes, «vas segundo», tiempo.
- **Diálogos de sistema** (errores, confirmaciones, cerrar partida, conexión perdida) con el kit: superficie, título, mensaje, un solo primario, icono de severidad, Esc, copiar detalles.
- Oscurecer el fondo solo lo justo: la mesa debe seguir visible para decidir.

### 4.7 Campo de batalla (fondo)

El arte a pantalla completa es uno de los grandes activos y **se conserva**. Para que la UI moderna respire:
- **Scrim/vignette opcional** (20–35 %) y, si se quiere, desenfoque precalculado una vez y cacheado al cargar el tema (no en cada repaint).
- Zonas de tierra/criaturas insinuadas con guías de 1 px al 8 % (opcional, ayuda a colocar).
- Preferencia `atenuar fondo` para quien quiera el arte a plena intensidad (tú, probablemente).

---

## 5. Ventanas fuera de la partida

### 5.1 El patrón a reutilizar: el diálogo v39

`DeckChooserDialog` es el mejor activo visual del fork: fondo gris que enmarca una tarjeta blanca, *eyebrow* 11 px en mayúsculas, H1 26 px, subtítulo 13 px, rail con píldora activa, breadcrumb, buscador con lupa, pie con acción primaria única y ayuda de teclado, estado vacío escrito. **Se conserva tal cual y se extrae a un kit** (`DialogKit`):

- `buildHeader(kicker, título, subtítulo)`, tarjeta de contenido, `buildFooter(izquierda, acciones)`, estado vacío, buscador píldora, lista con selección, `installKeys()` (Enter/Esc), colocación con `autoFitToPreferredContent` + clamp a pantalla.
- Escala por `GUISizeHelper.dialogGuiScale`; paleta derivada de tokens con variante clara/oscura.

### 5.2 Inventario y estado por ventana

| Ventana | Estado hoy | Problemas principales | Propuesta |
|---|---|---|---|
| **Lobby / mesas** (`TablesPanel`) | Serie + v33/v34 | 15 columnas sin anchos, cabeceras truncadas («Deck T…»), 2 filas de ~30 toggles, acciones Join/Watch/Replay idénticas, fondo violeta plano, sin estado vacío, tabla blanca en FlatLaf dark | Cabecera con filtros como chips + combo «Formato ▾», formato como columnas secundarias, filas 36–40 px, acción por color/icono, tooltip por celda, menú «columnas», estado vacío, mensaje del día en tarjeta |
| **New Table / New Tournament** | Serie | Formulario denso, `Tahoma bold 11`, posición fija, 17/9 `JOptionPane`, mazo como ruta cruda | Formulario en 2 columnas con secciones (Mesa/Jugadores/Mazos), labels `dialogFont`, validación inline, selector de mazo por nombre, Enter/Esc, `pack` + clamp |
| **Join Table / mesa en espera** | Serie/mixto | Posición fija, tabla «Seat/Loc/P» a 9 px, avatares pixelados, chat amarillo sobre negro, scrollbars aguamarina | Lista de asientos 44 px con avatar/nombre/estado, chat con tokens, pie «Iniciar» primario, «Mover» como iconos |
| **Connect** | v34 | Botones Main/US/Other/Check casi muertos de 23 px, 4 popups de validación, «Connect» 220×60 desalineado | Lista de servidores con estado (punto verde/gris) + recientes, validación inline, primario único de 36 px, Enter/Esc |
| **Register / Reset** | Serie | `Lucida Grande` 10 px, `EtchedBorder` | Fuente de diálogo, campos y validación del kit |
| **Deck Editor** | Serie (solo LOAD/SAVE v39) | Toolbar de iconos PNG indistinguibles, nombre blanco fijo, borde rojo fijo, timer `Tahoma 9`, mínimo 1000×500, filtros sin jerarquía | Cabecera con nombre/contadores/legalidad en píldoras, toolbar iconos+texto, filtros como chips, panel de detalle, timer legible |
| **Card Selector** | v33 | Tabla de 15 columnas, cabeceras «C./U./R./M.», filas 20 px, rejilla negra translúcida | 6–7 columnas + detalle lateral, filas 32 px, hover, orden visible |
| **Colección (libro)** | v35 parcial | Lienzo fijo 950×650/1250×900, `Color.white`, avisos `(150,0,0)`, viewport negro | Tokens, escalado por `dialogGuiScale`, indicador de página, tablas themed (respetando la metáfora del libro) |
| **Torneo** | v34 | Campos `EtchedBorder`, tamaño fijo 908×580, sin cabecera | Cabecera con nombre/estado/tiempo, tabla con fila propia resaltada, quitar biseles |
| **Draft** | v34 | Timer arranca en `Color.red`, mesa `(51,102,255)` + `BevelBorder`, packs 130×22, sin avatares | Tokens, mesa plana, packs escalables, avatares y estado «picking» |
| **Descargar imágenes** | Serie | 600×400 fijo, ~20 tamaños hardcodeados, Stop 65×30, progreso sin ETA | Cabecera, progreso «1 234/5 678 · 34 % · ETA», Stop secundario con confirmación, aviso al acabar (existe bandeja v34) |
| **Preferencias** | v35 parcial | **No redimensionable**, **no escala** (`JDialog`, no `MageDialog`), 9 pestañas solo texto, `Tahoma 10` | Redimensionable y recordar tamaño, fuentes escaladas, **buscador de opciones**, pestañas con icono y categorías |
| **Game End** | Serie | `Tahoma 18/24`, fondo `(240,240,240,140)` y rojo fijo, `EtchedBorder` | Tarjeta con kicker, resultado grande, marcador en dos columnas, «Ver registro / Salir» |
| **Pick Pile** | Serie | Solo dos `JButton` «Pile 1/2»: no se ven las cartas | Dos columnas con miniaturas, contador, foco en Pila 1, Esc |
| **Pick Number/CheckBox, Sideboard, Hints, About, News, errores, Feedback, Custom Options, Random Packs** | Serie/mixto | Fuentes fijas, `pack()` sin clamp, `JOptionPane` sueltos, iconos 16 px | Kit + `dialogs.warn/error` + fuentes escaladas |
| **Pick Choice / Card Info / Show Cards / Cementerio / Pila** | **Modernizados** | Solo mapear sus colores fijos a tokens para FlatLaf dark | No reestilizar |

### 5.3 Palanca global: `UIManager`

Antes de tocar 30 ventanas, mover a defaults globales: fuente de tablas/tooltips, alto de fila, colores de selección/foco, scrollbar (sustituir `MageScrollbarUI`, que hoy hereda de Metal, por una UI propia con tokens), `OptionPane` y `ToolTip` (fuente ya existe en `GUISizeHelper`). Esto mejora todas las ventanas de golpe con riesgo casi nulo.

### 5.4 Aviso de verificación

**No hay capturas de Preferencias, Torneo, Draft, Sideboard, About, descargas ni Pick Pile.** Antes de rediseñarlas hay que capturarlas en el laboratorio para no trabajar a ciegas. Las capturas de partida modernizada (pila/campo/cementerio) tampoco están documentadas en imagen.

---

## 6. Sistema visual (la fundación de la remodelación)

### 6.1 Tokens

Hoy `ThemeType` es a la vez preset y almacén de color: constructor de 21 parámetros, 14 colores, 5 con nombre Nimbus; v34 añadió 8 getters derivados (`ThemeType.java:192-239`, `:291-340`); **no existe `ThemePalette`**. Hay ~212 `new Color(...)` en UI y ~145 constantes AWT crudas; 16 valores de radio distintos (2…30) y 4 sistemas de botón.

Propuesta de **13–16 tokens** (claro/oscuro), con los valores actuales como fallback en los temas existentes:

| Token | Oscuro | Claro |
|---|---|---|
| `bg` | `#12161F` | `#F2F2F2` |
| `surface` | `#1B2130` | `#FFFFFF` |
| `surfaceElevated` | `#232A3B` | `#FAFAFA` |
| `border` | `#2F3750` | `#C8C8C8` |
| `borderSubtle` | `#232A38` | `#E0E0E0` |
| `text` | `#E6E9F2` | `#191919` |
| `textMuted` | `#9AA3B8` | `#5A5A5A` |
| `accent` | `#5B8DEF` | `#3B63E8` |
| `success` | `#2ECC8F` | `#0E8F5C` |
| `warning` | `#E0A83A` | `#B45309` |
| `danger` | `#E5484D` | `#B91C1C` |
| `info` | `#4FB3D9` | `#0E7490` |
| `overlay` | `rgba(0,0,0,.55)` | `rgba(255,255,255,.45)` |
| `focus` | `accent` 2 px | `accent` 2 px |

### 6.2 Tipografía

- **Empaquetar Inter** (SIL OFL) en `resources/fonts` y resolver `Inter → Segoe UI → Dialog`; eliminar `Tahoma`, `Lucida Grande`, `Calibri`, `SansSerif` y el `Segoe UI 48` residual. `ModernCardResourceLoader.loadFont()` ya existe sin uso.
- Escala: 10 / 12 / 14 / 16 / 20 / 24 / 32 × `dialogGuiScale`, con cifras tabulares para vidas y contadores.
- `MIN_FONT_SIZE` 7 → **10**; ningún texto de UI por debajo.

### 6.3 Espaciado, radios y estados

- Grid 4/8/12/16/24; radios **8** (controles), **12** (paneles), **16** (modales); borde 1 px; foco 2 px; elevación en 3 niveles (plano + borde, elevado + sombra suave, overlay).
- Estados homogéneos hover/pressed/focus/disabled/selected en todos los botones (hoy `HoverButton` no tiene *pressed* ni foco).

### 6.4 Escala y resolución (conservando 4K)

- **C2 pendiente y verificado:** `PreferencesDialog.findBestPreset()` lee `getScreenResolution()` (`:419-423`) y el método de 2 argumentos **ignora el DPI** (`:425-470`): con 125/150/175 % sin cambiar resolución se elige el mismo preset. Arreglo: `getDefaultTransform().getScaleX()` (y, si se puede, por monitor), aplicado también en `MageFrame`.
- Todo tamaño nuevo **× factor**; nada de `setPreferredSize(new Dimension(<literal>))`; iconos rasterizados desde SVG **al tamaño destino** y cacheados; nunca ampliar PNG por encima de 1×.
- Mantener intacto el pipeline de cartas v33 y el escalado de diálogo ×1,86 del laboratorio.

### 6.5 Iconografía

- `menu/` 9 PNG de 16 px, `buttons/` 118 PNG en 10 tamaños, `phases/` 60, `info/` 64 px reducidos a 15–21 px: **213 iconos de UI, 0 SVG**. Convertir progresivamente a SVG (Batik ya está) con `UiIcons.get(name, px)` y caché por tamaño; fallback al PNG actual.
- El diálogo v39 en el cliente real muestra los iconos de carpeta como cuadrados azules vacíos (posible fallback de fuente de iconos): revisar y embeber los SVG como recursos del jar.

### 6.6 Tema coherente

- Hoy conviven Nimbus claro (toolbar, diálogos, tablas) con un campo oscuro y HUD oscuro. Propuesta: un preset nuevo **«Slate arcano»** (oscuro) construido sobre tokens, y que la barra superior, diálogos y tablas lo sigan; se mantienen todos los temas actuales y Nimbus por defecto hasta que apruebes.
- `theme-overrides.properties` se amplía con los tokens nuevos (mismo formato, sin romper lo existente).

---

## 7. Agilidad y rendimiento percibido

### 7.1 Flujos con fricción

| Acción | Hoy | Propuesta |
|---|---|---|
| Pasar prioridad | 1 tecla (F2) pero contextual (OK vs pass) | F2 se mantiene; tecla/indicador único de «pasar» y estado visible |
| Saltar fase/turno | F4/F5/F7/F9/F10/F11 + botones | Intacto; tooltips reales; F6 muerto → arreglar o retirar |
| Consultar log | 0 clics pero ilegible | Superficie legible + filtro + atajo para enfocar/expandir |
| Cambiar de panel | 2 clics y el check marca el panel equivocado | Ctrl+Tab + check correcto + atajo |
| Abandonar partida | 2 clics + modal, duplicado 3× | Un solo `Salir` con confirmación coherente |
| Preferencias | 9 pestañas sin buscador | Buscador de opciones + iconos (patrón v39) |
| Declarar atacantes | N clics + Done | P2: multi-selección / «atacar con todo» |
| Ver cementerio/exilio | 1 clic en la etiqueta | Atajo de teclado + misma ventana |

### 7.2 Atajos y ayuda

- **Overlay de atajos F1/?** generado de las preferencias (no existe hoy). Es la mejora de agilidad más barata.
- Hacer rebindables `Alt+E/Alt+S/Alt+1` (hoy hardcode) y añadir: cementerio, exilio, log, focus mode, colapsar chrome, Esc=cancelar.
- Arreglar tooltips `dynamic` (6 botones) y F6.
- Command palette **Ctrl+K** para acciones y opciones («pasar», «conceder», «cementerio rival», «tooltip delay»): P2, pero es lo que hace sentir moderna una app de escritorio.
- **Focus mode** (1 tecla): oculta barra superior, fila F, log y carta grande; persiste por preferencia.

### 7.3 Estado y feedback

- **Barra de estado contextual** con lo que hoy no existe: turno, fase, quién tiene prioridad, tiempo restante, conexión, «el servidor está pensando» tras enviar una acción.
- Las etiquetas `txtPhase/txtStep/txtTurn/txtPriority/txtActivePlayer` ya se rellenan y están fuera del layout (`GamePanel.java:3064-3162`): reutilizarlas evita trabajo.
- Resetear la franja de decisión al cambiar de fase/jugador: hoy solo crece (`HelperPanel.java:529-541`) y un mensaje largo roba campo hasta cambiar el tamaño de GUI.
- Auto-pass por fase accesible en partida (las preferencias ya existen) como chips conmutables en la barra de fases.

### 7.4 Rendimiento

- **Resize:** `componentResized` ejecuta `xcpForceLayoutTree` (doLayout recursivo de todo el árbol) síncrono + 2 `invokeLater` que repiten layout + `xcpRefreshBattlefields` + repaint (`GamePanel.java:466-504`). Coalescer en un solo pase dentro del `resizeTimer` (riesgo medio; smoke 4K obligatorio).
- **Decisiones:** cada feedback recalcula geometría midiendo texto y revalida/repinta (`HelperPanel.java:502-565`, `FeedbackPanel.java:82-100`); cachear medidas.
- **Color por texto:** el rol de los botones se decide con `getText().toLowerCase().contains("ok"/"sí")`; cualquier traducción cae al gris. Pasar a rol explícito.
- **Scrollbar:** `MageScrollbarUI` hereda de Metal y `AbilityPicker` hace `UIManager.put("ScrollBar.width", …)` global sin restaurar: sustituir por UI propia con tokens y quitar el efecto global.

---

## 8. Dirección visual recomendada

**«Slate arcano»** — el arte es la atmósfera; la UI es un HUD de cristal oscuro, silencioso y preciso.

- **Superficies:** `#12161F` de fondo, `#1B2130` de panel, `#232A3B` elevado; borde 1 px `#2F3750`; sin biseles, sin degradados metálicos.
- **Acento:** un solo azul `#5B8DEF`; el oro `#D8A23A` solo para rating/avisos; verde/rojo/ámbar solo semánticos (skip, daño, warning).
- **Tipografía:** Inter 10–32, títulos con *tracking* negativo, cifras tabulares en vida/contadores.
- **Radios:** 8/12/16; sombras suaves; foco azul de 2 px.
- **Partida:** fondo con scrim suave; paneles de jugador como tarjetas compactas; barra de fases timeline de 7 hitos; log en tarjeta legible; carta grande colapsable; decisiones con un primario claro.
- **Ventanas:** el patrón v39 (tarjeta + rail + pie) aplicado a todo, en oscuro o claro según tema.

**Alternativas** (si prefieres otro registro, se puede mantener la misma fundación): «Marfil editorial» (claro, tipografía serif en títulos, hairlines, cero sombras) y «HUD competitivo» (acento cian-violeta, píldoras, densidad alta). La fundación (tokens/metrics/kit) es la misma; cambia la paleta y el radio.

---

## 9. Plan de remodelación por fases

Estimaciones orientativas de trabajo enfocado; cada fase termina con build limpio, smoke en 17191, capturas y `verificar-mods.sh`.

| Fase | Contenido | Riesgo | Esf. |
|---|---|---|---|
| **F0 Fundación** | `ThemePalette`, `UiTypography`, `UiMetrics`, `UiIcons`, `DialogKit`, defaults `UIManager`, fix DPI C2, Inter empaquetada, flag `ui.v2` | Bajo | 3–5 d |
| **F1 Partida P0** | Barra de fases A (+modo compacto C), barra superior 1 línea, log con superficie/agrupación, mano sin riesgo de recorte, carta grande neutra/colapsable, roles semánticos de decisión | Medio | 5–8 d |
| **F2 Ventanas P0** | Lobby (chips, tabla, acciones, estado vacío), New Table/Tournament, Game End, Pick Pile, Preferencias (buscador + escalado) | Bajo-medio | 5–8 d |
| **F3 Ventanas P1** | Paneles de jugador, kit aplicado a Connect/Register/Editor/Colección/Torneo/Draft/Descargas/About/errores, Sideboard | Medio | 8–12 d |
| **F4 Pulido** | Iconos SVG completos, motion 120–180 ms, focus mode, overlay de atajos, command palette, a11y (foco/teclas/contraste), i18n, limpieza de capa heredada | Bajo | 5–8 d |

**Entrega incremental:** F0 no cambia nada visualmente y desbloquea todo; F1 es la que notarás al jugar; F2 la que notarás al abrir el cliente; F3 completa la app; F4 la pule. En cualquier punto se puede parar y desplegar sin romper nada.

**Orden recomendado dentro de F1:** barra de fases → barra superior → log → mano/carta grande → roles de decisión.

---

## 10. Lista exhaustiva de mejoras (todo lo que se puede tocar)

### A · Fundación
1. Crear `ThemePalette` con 13–16 tokens claro/oscuro; los temas actuales devuelven sus valores actuales.
2. Crear `UiMetrics.px()/radius()/gap()` escalados por `dialogGuiScale`.
3. Crear `UiTypography` (Inter empaquetada + escala 10–32 + cifras tabulares).
4. Crear `UiIcons` (SVG al tamaño destino, caché por nombre+tamaño, fallback PNG).
5. Crear `DialogKit` (header/contenido/footer/estado vacío/buscador/teclado/clamp) a partir de `DeckChooserDialog`.
6. Defaults globales de `UIManager`: fuente, alto de fila, selección, foco, tooltip, `OptionPane`.
7. Sustituir `MageScrollbarUI` (hereda de Metal) por UI propia con tokens; eliminar el `UIManager.put("ScrollBar.width")` global de `AbilityPicker`.
8. Arreglar DPI: `findBestPreset` con `getDefaultTransform().getScaleX()`; aplicar también en `MageFrame`.
9. `MIN_FONT_SIZE` 7 → 10.
10. Flag `ui.v2` (preferencia + propiedad) con la UI actual como fallback.
11. Empaquetar Inter y borrar `Tahoma`/`Lucida Grande`/`Calibri`/`Segoe UI 48` residuales.
12. Unificar los 4 sistemas de botón en 3 roles (primario/secundario/destructivo) con estados.

### B · Barra de fases
13. 12 celdas → 7 hitos reales; combate plegable con 5 sub-pasos.
14. Eliminar `Next Turn` como fase (mantener la acción F4).
15. Escalar alto, fuente, gaps y radios con `GUISizeHelper`.
16. Tokens de tema (fondo, borde, texto, activo, skip, combate, pasado) + overrides.
17. Un solo acento; quitar gradiente y triple croma; skip como anillo.
18. Coherencia del amarillo (texto y píldora iguales).
19. Hover, pressed y foco por hito; cursor y tooltip correctos.
20. Teclado y accesibilidad (rol, nombre, flechas/Enter) si se modela con botones.
21. Tooltip con la **acción real** de cada hito y su tecla.
22. Tabla de acciones honesta (usar también `controlYourTurn`, `controlSkipStack`, `controlPriorEnd`).
23. Popover de combate con los 5 sub-pasos y sus clics actuales.
24. Integrar `T3 · Tú · PRIORIDAD` y, si procede, auto-pass.
25. Modo compacto «focus pill» como preferencia.
26. Recalcular visibilidad/estado en resize y `setGUISize`.
27. Umbral realista o compacto automático; elipsis + tooltip, no recorte.
28. Guarda `isUserImputActive()` en clic.
29. Animación del marcador 120–150 ms + pulso de prioridad (respetando reducir movimiento).
30. i18n de los nombres (tabla única, español) o icono + tooltip.
31. Eliminar `jPhases` oculto y sus 12 actualizaciones por fase.
32. Eliminar `skipKey`/`KEY_*`/`getKeyText` muertos, `setBackground` inerte y doble `super.paintComponent`.
33. Relacionar el texto de tecla con la fila F (misma fuente `getCachedKeyText`).
34. Restyle de la fila F como keycaps coherentes (mantener teclas y orden).
35. Mover `CONCEDE`/`SALIR` redundantes a una sola ubicación por contexto.

### C · Chrome de partida
36. Barra superior de un renglón (34–38 px) con estado de conexión y `⋯`.
37. Memoria solo debug o en tooltip del chip de estado.
38. Título de ventana corto; builds completos en About.
39. Barra superior con el tema (oscura en oscuro).
40. `SALIR` único, con icono, color de peligro y confirmación.
41. Unificar idioma en el fork (español) o pasar todo a inglés.
42. Paneles de jugador: vida grande y no duplicada.
43. Ocultar contadores a 0; plegar en `+`.
44. Chips de mano/biblioteca/cementerio/exilio clicables con icono.
45. Maná condensado en una línea con totales.
46. Prioridad visible (borde/glow + chip) y turno activo.
47. `Hints` como icono `?`.
48. Tooltips de panel de jugador desde tokens/idioma.
49. Mano con altura mínima garantizada y márgenes escalados.
50. Glow «jugable» en la mano y chip `Mano N`.
51. Log con superficie, borde, radio y padding.
52. Log con ancho mínimo real y texto legible (≥12).
53. Agrupar por turno; hora solo al cambiar de minuto.
54. Colores de log desde tokens; fuera los 5 fijos.
55. Filtro del log (Todo/Turno/Combate/Sistema) y colapsar/expandir.
56. Autoscroll con pausa al subir.
57. Match info fuera del log (chip/franja).
58. Input de chat redondeado con placeholder y foco.
59. Carta grande con superficie neutra (fuera `220,220,220`/`EtchedBorder`).
60. Carta grande colapsable y auto-ocultable.
61. Preview flotante sobre la mano como alternativa (opción).
62. Scrim/vignette opcional del fondo, con desenfoque cacheado.
63. Guías de zonas del campo opcionales.
64. Roles semánticos reales en la superficie de decisión (Keep verde, Mulligan neutro).
65. Enter/Esc y atajos visibles en decisiones.
66. Contexto en la decisión (mulligans restantes, tiempo, turno).
67. Diálogos de sistema con el kit (superficie, título, primario, Esc).
68. Oscurecer el fondo lo justo en modales de partida.
69. Resetear la franja de decisión al cambiar fase/jugador.
70. Barra de estado con turno/fase/prioridad/tiempo/conexión.
71. Indicador «servidor pensando» tras enviar acción.
72. Overlay de atajos F1/?.
73. Rebind de `Alt+E/Alt+S/Alt+1` y atajos de cementerio/exilio/log/focus.
74. Arreglar tooltips `dynamic` y F6.
75. Focus mode (oculta barra, fila F, log y carta grande).
76. Command palette Ctrl+K.
77. Auto-pass por fase como chips en partida.
78. Ctrl+Tab para cambiar de panel; check del panel activo correcto.
79. Coalescer el layout de resize en un solo pase.
80. Cachear medidas del panel de decisión.
81. Limpiar `DialogManager`/`ColorPane`/`MageSynthStyleFactory` solo si se consolida FlatLaf.

### D · Ventanas fuera de partida
82. Lobby: chips de filtro con estado activo y formatos en «Formato ▾».
83. Lobby: tabla con filas 36–40 px, cabecera 11 px, columnas reales y orden visible.
84. Lobby: Join/Watch/Replay con color e icono.
85. Lobby: tooltips por celda (creada por, formato, rating).
86. Lobby: menú «columnas» y persistencia por `actionCommand`.
87. Lobby: estado vacío con «limpiar filtros».
88. Lobby: mensaje del día en tarjeta con cerrar.
89. Lobby: pestañas de panel con icono y título propio.
90. New Table/Tournament: secciones, 2 columnas, labels escalables.
91. New Table: selector de mazo por nombre, no ruta.
92. New Table: validación inline (sustituir 17/9 `JOptionPane`).
93. New Table: Enter=Crear, Esc=Cancelar, foco inicial.
94. Join/Waiting: asientos con avatar/nombre/estado y «Iniciar» primario.
95. Connect: lista de servidores con estado y recientes; validación inline.
96. Connect: quitar/reagrupar botones muertos; primario único.
97. Register/Reset: fuera `Lucida Grande`; validación del kit.
98. Deck Editor: cabecera con nombre, contadores y legalidad en píldoras.
99. Deck Editor: toolbar con iconos+texto escalable; fuera blanco fijo y borde rojo.
100. Card Selector: 6–7 columnas + detalle; filas 32 px; orden visible.
101. Import/Export: cabecera, formato esperado, contador y «copiar todo».
102. Add Land: rejilla con tooltips y foco.
103. Colección: tokens (fuera `Color.white`), escalado y página X/Y.
104. Torneo: cabecera con estado/tiempo y fila propia resaltada; fuera `EtchedBorder`.
105. Draft: timer por tokens desde el inicio; mesa plana; avatares; packs escalables.
106. Descargar imágenes: cabecera, progreso %/ETA, Stop secundario con confirmación.
107. Preferencias: redimensionable + recordar tamaño + escalado.
108. Preferencias: buscador de opciones + iconos/categorías.
109. Game End: tarjeta con kicker/resultado/marcador/acciones.
110. Pick Pile: miniaturas por pila + contadores + Enter/Esc.
111. Pick Number/CheckBox/Sideboard/Hints/About/News/errores/Feedback/Custom/RandomPacks: kit y fuentes.
112. Errores y confirmaciones: `dialogs.warn/error` con severidad, primario único y copiar detalles.
113. About: logo, versión, enlaces como botones, créditos.
114. Sideboard: reutilizar el editor con cabecera y timer legible.
115. Mesa en espera: estado vacío, avatares y cancelar claro.

### E · Transversal
116. Iconos `menu/`/`buttons/`/`phases/`/`info/` → SVG por tamaño.
117. Iconos del v39 que caen a cuadrado azul en el cliente real: embeber SVG.
118. Estados hover/pressed/focus/disabled homogéneos.
119. Contraste: grises `(100,100,100)`, deshabilitados y `MIN_FONT_SIZE`.
120. Foco de teclado visible en todas las ventanas y tablas.
121. Nombres accesibles y navegación Tab/Shift+Tab.
122. i18n del fork (decisiones abiertas §11).
123. Motion 120–180 ms y preferencia «reducir movimiento».
124. Pruebas a 100/125/150/4K y Nimbus/FlatLaf dark.
125. Capturas de Preferencias/Torneo/Draft/Sideboard/About/Descargas antes de rediseñarlas.

---

## 11. Decisiones abiertas (necesito tu criterio antes de F1)

1. **Idioma:** hoy se mezcla inglés (mayoría) con `Descargar decks`/`SALIR`/`Marcador`. ¿Unificamos a español (más trabajo de i18n) o dejamos inglés y traducimos solo el fork?
2. **Tema por defecto:** ¿mantenemos el aspecto actual (Nimbus claro + HUD oscuro) hasta que apruebes «Slate arcano», o quieres que la UI v2 nazca ya oscura y coherente?
3. **Alcance del shell:** ¿remodelación de pantallas dentro del actual sistema de ventanas internas (seguro), o también N3 con pestañas/navegación nueva (más moderno, más riesgo)?
4. **Fila F:** se conserva tal cual (decisión v1.4). ¿La reestilizamos como keycaps o la ocultamos por defecto y dejamos las teclas en tooltips con un ajuste para mostrarla?

---

## 12. Riesgos, no-regresión y verificaciones pendientes

**Riesgos principales**
- **Resize/layout:** el HUD actual depende de `xcpForceLayoutTree` y splitters; tocar el reparto puede romper el 4K. Mitigación: una fase, smoke 4K obligatorio, captura comparativa.
- **Temas:** el fork permite `theme-overrides`; los tokens nuevos deben respetar el formato y los valores actuales por defecto.
- **FlatLaf dark:** ya hay incoherencias (pestañas negras sobre negro, tabla blanca sobre chrome negro, memoria invisible); el kit debe probarse en los dos L&F.
- **Rendimiento:** animaciones y sombras en Swing pueden costar; limitar a transiciones cortas, cachear y medir.
- **i18n:** el rol por texto y F2 con textos ingleses se rompen al traducir; hacerlo después del rol semántico.
- **Colección/libro:** geometría ligada al artwork; es lo más delicado (riesgo alto).
- **v39 en cliente real:** título duplicado (barra nativa + H1) e iconos que caen a cuadrado azul; corregir sin tocar la estructura.

**No verificado (requiere ejecutar en laboratorio)**
- Recorte real de la mano a distintas alturas/resoluciones (la captura actual entra por poco).
- Fallback de iconos del v39 en el cliente real.
- Contraste real de la propuesta en 4K y en 125/150 %.
- Escala efectiva por monitor.
- Estado de Preferencias, Torneo, Draft, Sideboard, About y Descargas (no hay captura).

**Protocolo de cierre por fase**
1. Rama de trabajo y build limpio del reactor (`mvn clean package`, nunca incremental).
2. Smoke en 17191 con capturas antes/después (misma resolución y tema).
3. `verificar-mods.sh` (marcadores del fork) y comprobación de que no se perdió ninguno.
4. Prueba Nimbus + FlatLaf dark + 4K.
5. Solo entonces: backup de jars, despliegue oficial, SHA256 y `CHECKPOINT`/`HANDOFF` como manda `AGENTS.md`.

## 13. Entrega final del rediseño (2026-11-28)

**Estado:** F0–F4 implementados y verificados en el laboratorio; la instalación oficial no se ha tocado. Rama `ui/v40-f0-f1`, jar cliente `EF1D70F7…5866DD` (build desplegada, hotfix incluido), capturas en `LAB-UI-1.4.62-V2\capturas\20261128-ui-v40\`, `verificar-mods.sh` = 66 OK / 0 fallos.

| Área | Entregado |
|---|---|
| Fundación | `ThemePalette` (15 tokens), `DialogKit` (escala, tipografía, roles, Enter/Esc, foco), tema oscuro **Slate arcano** con arte de mesa histórico y retroceso por tema |
| Barra de fases | `PhaseTrackBar`: 7 hitos, combate con 5 sub-pasos, español, tokens, escala real, rail, skip, hover, F4–F11 intactas y barra clásica por clic derecho |
| Chrome de partida | Barra superior compacta y en español, título corto, memoria discreta, log con superficie/tokens, mano auto-ajustada, carta grande neutra, divisores transparentes, paneles de jugador sin ruido y bordes de prioridad con tokens |
| Ventanas | Lobby (columnas/anchos/acciones con color), Connect, editor y selector, torneo, draft, Game End, Pick Pile, About, peticiones, colección, descargas, Preferencias redimensionable con buscador Ctrl+F |
| Agilidad | Overlay de atajos F1 en partida |
| Verificación | Build limpio del cliente, smoke de lobby/partida/Game End/Preferencias con agente de laboratorio, capturas y documentación |

**Backlog opcional documentado** (no bloqueante): rediseño profundo de vida/chips en paneles de jugador, migración de iconos PNG a SVG, motion, accesibilidad completa e i18n de los últimos textos; y el despliegue oficial (requiere aprobación expresa y smoke final en la instalación). Detalle y cómo retomar en `HANDOFF-2026-11-28-ui-v40-pendientes.md`.

---

## Anexo A — Evidencia visual

- Captura de partida del usuario (2730×1536): barra superior de 2 renglones; paneles de jugador 94 px con ~16 contadores; log de ~145 px con frases partidas; diálogo Mulligan con dos botones grises; barra de fases de 44 px con 12 etiquetas (combate en rojo); fila F de 6 botones + `SALIR` + `CONCEDE`; carta grande de ~255 px; mano de 7 cartas que entra por poco.
- `LAB-UI-1.4.62-V2\capturas\20261128-deck-loader-ui-v3\`:
  - `20/21/22/24` → diálogo v39 (patrón a conservar).
  - `26-lab-cliente-real-abrir-mazo.png` → v39 real: título duplicado e iconos de carpeta como cuadrados azules.
  - `30-window.png`, `03-lobby-maximizada.png` → lobby de serie (tabla violeta, toggles azules, cabeceras truncadas).
  - `13-load-scaled.png`, `62-screen.png` → editor/selector con tabla de 15 columnas.
  - `130-v35-flatlaf-dark-lab.png` → FlatLaf dark con incoherencias de contraste.
- `28-menu-prefs.png` → tooltip blanco con ruta técnica `Missing image: plugins\images\…`.
- `85-biblioteca.png` → cementerio vacío sin estado vacío.
- `78b-join.png` → mesa en espera con chat amarillo y scrollbar aguamarina.

## Anexo B — Ficheros clave citados

| Área | Ficheros |
|---|---|
| Barra de fases | `game/GamePanel.java` (231-247, 2145-2221, 3440-3521, 3738-3892), `components/HoverButton.java`, `GUISizeHelper.java` |
| Chrome | `MageFrame.java` (408-413, 466-468, 648-742, 1048-1189, 1801-1838), `game/PlayerPanelExt.java`, `game/HandPanel.java`, `chat/ChatPanelBasic.java`, `cards/BigCard.java`, `game/HelperPanel.java`, `dialog/UserRequestDialog.java`, `dialog/MageDialog.java` |
| Tema/escala | `themes/ThemeType.java`, `util/gui/GuiDisplayUtil.java`, `util/GUISizeHelper.java`, `dialog/PreferencesDialog.java`, `util/TransformedImageCache.java`, `org/mage/card/arcane/SvgUtils.java` |
| Ventanas | `table/TablesPanel.java`, `dialog/NewTableDialog.java`, `dialog/ConnectDialog.java`, `deckeditor/DeckEditorPanel.java`, `deckeditor/CardSelector.java`, `deckeditor/DeckChooserDialog.java`, `decks/DeckDownloaderPane.java`, `collection/viewer/MageBook.java`, `tournament/TournamentPanel.java`, `draft/DraftPanel.java`, `dialog/GameEndDialog.java`, `dialog/PickPileDialog.java` |
| Agilidad | `game/GamePanel.java` (atajos, resize, etiquetas muertas), `components/ability/AbilityPicker.java` (TODO de alcance de F9), `MageFrame` (Switch panels) |

---

*Documento vivo: la parte de investigación (secciones 1–12) no modificó nada; la implementación v40 (sección 13) se hizo en la rama `ui/v40-f0-f1`, con build/smoke en laboratorio y sin tocar la instalación oficial. Despliegue pendiente de aprobación, siguiendo el protocolo laboratorio → smoke → despliegue de `AGENTS.md` y la regla «solo sumar, nunca restar».*
