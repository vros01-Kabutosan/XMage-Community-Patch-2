# Laboratorio XMage — UI 1.4.63 (actualizado 2026-11-09)

> **Norma permanente para cualquier worker/IA:** todo cambio se prueba primero en este
> laboratorio (puerto 17191) y solo se despliega en `J:\MTG\Instalacion-XMage` cuando el
> smoke pasa. Reglas completas en `J:\MTG\AGENTS.md`. No hace falta repetirlas en cada prompt.

Este directorio contiene TODO lo necesario para reproducir, probar y desplegar el fork
modificado de XMage 1.4.63V1 de Kabutosan. La instalación oficial vive aparte, en
`J:\MTG\Instalacion-XMage`.

## Estructura

| Ruta | Qué es |
|---|---|
| `XMage-1.4.62V1-src/` | Fuente completa del fork (git, rama `upgrade/official-1.4.63V1`). Aquí se compila. |
| `LAB-UI-1.4.62-V2/` | Laboratorio ejecutable aislado: `cliente/` + `servidor/` (puerto 17191), scripts, logs y `capturas/` con la evidencia de los smokes. |
| `parches/` | Parches consolidados de los mods (`2026-10-31-layout-4k-fix-v19.patch`, `2026-10-31-migracion-1.4.63V1.patch`, etc.). |
| `Proyecto-XMage/` | Legado 1.4.61 retirado del disco el 2026-11-01 y archivado en `_archivo/20261101/` (la carpeta quedó vacía). Su baja del árbol git se registró el 2026-11-09; la historia lo conserva. |
| `_archivo/20261025/` | Material antiguo retirado del flujo activo (logs viejos, labs anteriores, restos de recuperación) y limpieza autorizada del 2026-10-25. Detalle exacto en `_archivo/20261025/INVENTARIO-LIMPIEZA-2026-10-25.md`. |
| `_archivo/20261101/` | Reorganización del 2026-11-01 (script `reorganizar-2026-11-01.ps1`): legado `Proyecto-XMage/`, config del repo raíz, caches de herramientas y worktrees huérfanos. No se versiona. |

## Handoff entre workers (2026-11-14)

Cualquier tarea que quede a medias deja un `HANDOFF-<fecha>-<slug>.md` en este directorio con el
**punto exacto** de continuación (fichero:línea, comando, SHA256, PID, puerto), para que el siguiente
worker / harness / modelo (Perch, Hermes, DSH, CommandCode, …) lo retome sin rehacer trabajo ni
re-descubrir el contexto. Plantilla: `HANDOFF-TEMPLATE.md`. Cada handoff incluye un **prompt listo**
para pegar en cualquier harness.

## Mods activos (todos aditivos)

Fuente: `XMage-1.4.62V1-src`. Parches en `parches/`.

1. `Mage.Client/src/main/java/mage/client/game/FeedbackPanel.java`
   - Ancho preferido del panel de chat = `PREFERRED_WIDTH` (1024) en vez de `Short.MAX_VALUE`.
   - Evita que el chat se aplaste al restaurar el divisor.
2. `Mage.Client/src/main/java/mage/client/game/GamePanel.java`
   - `setGUISize()` usa `FeedbackPanel.PREFERRED_WIDTH` para feedback y shortcuts.
   - `restoreSplitter()` espera a que el splitter tenga ancho real antes de restaurar.
   - `normalizeSplitterLocation()` descarta divisores guardados degenerados y garantiza un ancho mínimo de chat indestructible (380 px en 4K).
   - En `applySplitterLocation`: no resetear el tamaño mínimo de `splitChatAndLogs`.
   - Altura de campos de batalla flexibilizada al 50% de la altura visible, sin forzar mínimo estático.
   - La barra de fases queda debajo de la mano (hand height correcto).
   - v1.4: la barra de fases muestra solo nombres (44 px) y los atajos F4/F5/F7/F9/F10/F11 vuelven a la fila inferior.
   - v1.5: texto de fase centrado con `FontMetrics` y píldora de resaltado.
3. `Mage.Client/src/main/java/org/mage/plugins/card/CardPluginImpl.java`
   - v19: Gutters dinámicos calculados con `MageLayer.getAnimationOuterSpace(cardWidth, cardHeight)` para evitar que las cartas del campo se coloquen en coordenadas negativas o se corten en el borde superior.
4. `Mage.Client/src/main/java/mage/client/plugins/adapters/MageActionCallback.java`
   - v19: Margen inferior ampliado en `HAND_CARDS_MARGINS` (10 px) para proteger la caja de fuerza/resistencia en la mano.
5. `Mage.Client/src/main/java/org/mage/card/arcane/MageLayer.java`
   - v19: `getAnimationOuterSpace` hecho `public static` para cálculo de layout compartido.
6. `Mage.Client/src/main/java/mage/client/MageFrame.java`
   - v19: Soporte de propiedad `-Dxmage.prefs.node` para aislamiento de preferencias en el laboratorio.
7. `Mage.Client/src/main/java/mage/client/game/HelperPanel.java`
   - `getRequiredHeight()` limitado a 1/3 de la pantalla (mínimo 120 px).
8. `Mage.Client/src/main/java/mage/client/dialog/GraveyardCardsDialog.java`
   - Diálogo de cementerio interactivo por jugador.
9. `Mage.Client/src/main/java/mage/client/deckeditor/DeckDownloaderPane.java`
   - Moderno dashboard minimalista para descarga y actualización de decks con parsing en tiempo real.
10. `Mage.Server/src/main/java/mage/server/MageServerImpl.java`
    - `markGameTypesLoadFinished()`: corta la espera de 180 s cuando no hay plugins de game types.
11. `Mage/src/main/java/mage/cards/repository/DatabaseUtils.java` (v2.2)
    - `checkAndFixStaleH2Lock()`: autocuración y borrado automático de ficheros `.lock.db` huérfanos o con procesos zombis caídos, enlazando H2 `AUTO_SERVER` a `127.0.0.1`.
    - `MageFrame.doClientShutdownAndExit()`: cierre limpio garantizado con `Platform.exit()` y `System.exit(0)`.
12. `Mage.Common/src/main/java/mage/utils/MageVersion.java` y `MageVersionException.java` (v2.3)
    - Declaración explícita de `serialVersionUID` canónico para compatibilidad binaria absoluta cliente-servidor por RMI/Bisocket (`-5872491576857560039L` y `9200806506119372910L`).
13. `Mage.Client/src/main/java/org/mage/plugins/card/CardPluginImpl.java` (v24 + v25 + v26)
    - Auto-fit del campo de batalla: permite bajar del tamaño mínimo configurado (hasta la mitad, nunca menos de 60 px) antes de activar el scroll vertical. Objetivo: no pedir desplazamiento hasta que el campo esté realmente lleno.
    - v25: tierras y permanentes ya no comparten fila ni se rellenan huecos entre ellos.
    - v26: el orden de filas vuelve a ir espejado (jugador local: criaturas arriba y tierras debajo; rival: tierras arriba y criaturas debajo), el auto-fit compara contra la altura real del layout final y busca el tamaño en pasos de 2 px, así las cartas salen al máximo que cabe sin scrollbar.
    - Traza de diagnóstico opcional con `-Dxmage.debug.bflayout=true`.
14. `Mage.Client/src/main/java/mage/client/game/BattlefieldPanel.java` (v24)
    - `sortLayout()` no hace layout mientras el panel no tenga altura (un layout a altura 0 forzaba el tamaño mínimo y activaba el scrollbar).
15. `Mage.Client/src/main/java/mage/client/game/GamePanel.java` (v25)
    - El ancho mínimo de la columna de chat/logs baja de 380 px a ~160 px (arrastre y one-touch), manteniendo la protección contra divisores guardados degenerados al restaurar.
16. `Mage.Client/src/main/java/mage/client/chat/ChatPanelBasic.java` y `mage/client/components/ColorPane.java` (v27)
    - El log de partida se actualiza siempre en el EDT y la pintura HTML tolera el fallo `BoxView.getOffset` del JDK repintando en vez de abortar con el diálogo "CLIENT - unhandled error in GUI".
17. `Mage.Client/src/main/java/mage/client/cards/Cards.java` y `mage/client/game/GamePanel.java` (v28)
    - Modernización integral de la Pila Flotante (*The Stack*):
      - Fondo Obsidian/Slate con doble borde metálico y sombra suave de elevación.
      - Cabecera interactiva con título dorado `PILA DE RESOLUCIÓN (N)`, botón de colapso rápido `[-]`/`[+]` y grip de redimensionamiento visible.
      - Badges visuales LIFO: `#1 PRÓXIMO` (esmeralda brillante) en la carta que va a resolver y `#2`, `#3`... en capas inferiores.
      - Supresión de iconos de permanentes confusos (como `ABILITY_REACH`) en habilidades disparadas de la pila.
      - HUD con información clara de orden, controlador, tipo (`⚡ Habilidad Disparada / Hechizo`) y objetivo dinámico (`🎯 Objetivo: <Nombre>`).
      - Sombras 3D entre cartas apiladas verticalmente para mayor sensación de profundidad.
18. `Mage.Client/src/main/java/org/mage/card/arcane/CardPanelRenderModeImage.java`, `mage/client/util/gui/Arrow.java` y `mage/client/game/HelperPanel.java` (v29)
    - Modernización del Campo de Batalla (*Battlefield*):
      - Halos de resplandor suave (*Soft Bloom*) en cartas jugables (cian eléctrico), seleccionadas (esmeralda), objetivos (ámbar) y combate (carmesí).
      - P/T dinámico con colorimetría semántica (aumentos en verde, reducciones en rojo) y resistencia teñida en rojo-daño ante daño de combate acumulado.
      - Mareo de invocación no obstructivo: ilustración 100% visible, niebla mística basal y badge de vórtice dorado en esquina superior con tooltip.
      - Contadores nítidos antialiased centrados con sombra y texto blanco.
      - Flechas cinemáticas de combate/selección con gradiente longitudinal, sombra suave y reborde luminoso.
      - Botones de acción del HelperPanel con jerarquía cromática (verde para OK/Done, rojo para Cancel/No, ámbar para Special).
19. Mage.Client/src/main/java/mage/client/dialog/GraveyardCardsDialog.java, mage/client/cards/CardArea.java y mage/client/dialog/ShowCardsDialog.java (v30)
    - Unificación y modernización de la vista del Cementerio (*Graveyard*) y Búsqueda de Biblioteca (*Library Search*):
      - Visualización vertical en cascada / columnas idéntica a la vista de búsqueda de biblioteca (loadCardsNarrow / loadCardsMany), eliminando la fila horizontal plana y el espacio vacío inferior cuando hay menos de 10 cartas.
      - Ajuste adaptativo y proporcional de la ventana según el número de columnas (	itleMinW = 280), evitando marcos gigantes innecesarios.
      - Tema oscuro Obsidian (#161A23 / 
ew Color(22, 26, 35)) aplicado al fondo de la ventana, CardArea, JScrollPane y su Viewport, eliminando el fondo gris claro desfasado y unificando el estilo con la mesa de juego.

20. `Mage.Common/src/main/java/mage/db/**` (v31, 2026-11-09)
    - Restauración del paquete fuente `mage.db` (EntityManager + EntityManagerTest + model/Feedback + model/Log) verbatim del delta oficial upstream (`79aec614fc2`). El upgrade 1.4.63 lo dejó fuera y la regla global `**/db` del `.gitignore` lo tenía ignorado, con lo que `Mage.Server` no compilaba desde source (`package mage.db does not exist` en FeedbackServiceImpl) y los jars desplegados dependían de clases recicladas de builds viejos. Aditivo: negación en `.gitignore` + 4 ficheros upstream, sin tocar código existente. Sin él, el feedback del servidor daría ClassNotFoundException en runtime.

21. `Mage.Client/src/main/java/mage/client/deckeditor/DeckEditorPanel.java` y `mage/client/util/AiDeckLibrary.java` (v32, 2026-11-13)
    - El botón **LOAD** del Deck Editor abre siempre `sample-decks\Descargados` (la carpeta de los mazos descargados por el descargador: Modern / Pioneer / Standard), en lugar de la última ruta recordada en la preferencia `lastDeckFolder`.
    - Reutiliza `AiDeckLibrary.downloadedDeckRoot()` (antes `private`, ahora `public`) para que el editor y el pool de mazos de la IA resuelvan la misma carpeta: una única fuente de verdad, sin rutas hardcodeadas.
    - Fallback conservado: si `Descargados` no existe, se vuelve al comportamiento anterior (`lastDeckFolder`). SAVE, Import/Export, el selector de mazo de la mesa y los torneos quedan **sin cambios** (mismo criterio pedido por Kabutosan: solo LOAD del editor).
    - Parche: `parches\2026-11-13-load-folder-descargados-v32.patch`. Evidencia: `LAB-UI-1.4.62-V2\capturas\126-prueba-load-descargados.log`.

22. UI de serie v33 (2026-11-13) — Fase 0 del `INFORME-MODERNIZACION-UI-2026-11-13.md` (11 ficheros, todos con el código afectado verificado contra el tag oficial `xmage_1.4.63V1`):
    - `util/TransformedImageCache.java`: resampling moderno (`Graphics2D` + halving bilinear + bicubic final) en vez de `getScaledInstance(SCALE_SMOOTH)` → nitidez de zoom en toda la app.
    - `table/TablesPanel.java`: iconos del lobby escalados por la caché nueva. `components/ability/MageScrollButton.java`: **fix bug de serie** (los iconos estáticos compartidos se mutaban por cada scrollbar de distinto tamaño) + caché por tamaño.
    - `org/mage/card/arcane/SvgUtils.java`: caché del `data:URI` del CSS invalidada en `prepareCss` → sin disco por cada rasterizado SVG.
    - `deckeditor/CardSelector.java`: búsqueda mientras se escribe (debounce 250 ms; ENTER/Clear siguen inmediatos y sin doble filtro).
    - `game/HelperPanel.java`: reactivada la burbuja + parpadeo de bandeja al pedir feedback con el cliente de fondo (venía comentada de serie) y `stopBlink()` al contestar; limpiados 2 wrappers `new Thread` sobre `invokeLater`.
    - `game/PlayerPanelExt.java` + `game/GamePanel.java`: `clearLifeCache()` llamado en `cleanUp()` (fuga de sesión `playerLives`) y stop de `resizeTimer`. `components/ext/dlg/DialogManager.java`: `ConcurrentHashMap` (DCL roto sobre `HashMap`).
    - `util/gui/countryBox/CountryItemRenderer.java`: colores de selección del L&F + caché de banderas. `chat/ChatPanelBasic.java`: hora fija `HH:mm:ss` (antes dependía del locale del SO).
    - Reescopado tras verificar (NO se tocaron): el F2 con textos traducidos (los roles los fija el cliente; sobrescribirlos sería incorrecto en diálogos de elección) y el "connect en EDT" (el log del smoke muestra que el handshake ya corre en `SwingWorker`).
    - Parche: `parches\2026-11-13-ui-serie-v33.patch`. Evidencia: `LAB-UI-1.4.62-V2\capturas\127c-v33-lobby-lab.png` + `CHECKPOINT-2026-11-13-ui-serie-v33.md`.
    - Desplegado en la instalación el 2026-11-13 (cliente `mage-client-1.4.63.jar` SHA256 `B7235FCA…86C7C`; backup en `xmage\backup-jars-1.4.63-v33-20261113\cliente\`; servidor 17171 sin tocar).

23. UI de serie v34 (2026-11-14) — Fase 1 del informe (8 ficheros, todos verificados de serie):
    - `themes/ThemeType.java`: tokens semánticos derivados (oscuro/claro) sin tocar los presets; temas claros = valores históricos exactos (cero cambio visual).
    - `table/TablesPanel.java` + `table/PlayersChatPanel.java`: asientos, viewport, tinta de filtros, overlay de usuarios y fuente del banner pasan a tokens/`dialogFont`/`chatFont`.
    - `tournament/TournamentPanel.java`: clasificación y partidas ordenables (`MageTableRowSorter`, con fix view↔model en Watch), fuentes escalables, refresco 2-3 s aleatorio.
    - `draft/DraftPanel.java`: 17 Tahoma fijos → `dialogFont`, timer escalable y por tokens de tema.
    - `dialog/ConnectDialog.java`: servidores recientes (MRU 8 en prefs `recentServers`, popup con click-derecho en el campo, guardado al conectar con éxito) + botón Connect con fuente escalable.
    - `components/KeyBindButton.java`: los conflictos de atajo se preguntan en vez de borrar en silencio.
    - `org/mage/plugins/card/images/DownloadPicturesService.java`: aviso de bandeja al terminar descargas largas.
    - Corregido en el informe tras verificar: el Stop de descargas y el progreso YA eran correctos de serie (el TODO del diálogo es código GEN muerto); B2 (mutación ImageCache) era falso positivo.
    - Parche: `parches\2026-11-14-ui-serie-v34.patch`. Evidencia: `LAB-UI-1.4.62-V2\capturas\128-v34-lobby-lab.png` + `CHECKPOINT-2026-11-14-ui-serie-v34.md`.
    - Desplegado en la instalación el 2026-11-14 (cliente `mage-client-1.4.63.jar` SHA256 `E87A1223…47EAC7`; backup en `xmage\backup-jars-1.4.63-v34-20261114\cliente\`; servidor 17171 sin tocar).

24. UI de serie v35 (2026-11-14) — Fase 2 del informe (7 ficheros, +218/−16):
    - **FlatLaf opcional** (`pom.xml` con shade + `GuiDisplayUtil` por reflexión + selector en Preferencias→GUI Theme con Nimbus de default y fallback). FlatLaf va DENTRO del jar cliente (no hay jars nuevos en instalación).
    - **Temas por fichero**: `~/.xmage/theme-overrides.properties` opcional fusionado en `refreshThemeSettings()` (recargado en cada `ThemeType.reload()`).
    - **Opt-ins por flag** sin cambio de default: `-Dxmage.battlefield.optimized=true` (optimized drawing condicional) y `-Dxmage.cache.maxEntries=N` (tope de cachés, default 3000).
    - `MageBook`: caption/info escalan con `dialogFont` (geometría del lienzo intacta a propósito: ligada a los artwork fijos).
    - Bug cazado y corregido en el propio smoke: `FlatLaf dark` se comparaba con `contains("Dark")` (mayúscula) y caía a Light.
    - Smoke doble: ruta Nimbus idéntica a v34 (captura 129) + ruta FlatLaf dark arranca, conecta y pinta oscuro (captura 130; L&F y tema de colores son independientes — para todo oscuro usar FlatLaf dark + Carbon Fiber).
    - Parche: `parches\2026-11-14-ui-serie-v35.patch`. Evidencia: capturas 129/130 + `CHECKPOINT-2026-11-14-ui-serie-v35.md`.
    - Desplegado en la instalación el 2026-11-14 (cliente `mage-client-1.4.63.jar` con FlatLaf dentro, SHA256 `B2517155…04E85`; backup en `xmage\backup-jars-1.4.63-v35-20261114\cliente\`; sin jars nuevos en la instalación; servidor 17171 sin tocar).

25. Import de .dck v36 (2026-11-14) — cartas que faltaban al cargar los mazos descargados (2 ficheros, +5/−2):
    - **Causa raíz 1**: `PlainTextDeckImporter` usaba `new Scanner(f)`, que toma el charset por defecto de la JVM (`windows-1252` en Windows) mientras los .dck son UTF-8. Cualquier nombre con acento llegaba corrupto. Corregido a `new Scanner(f, "UTF-8")`.
    - **Causa raíz 2**: `CardNameUtil` mapeaba el mojibake `Ã¶` a `"A"` en vez de `"o"`, convirtiendo `Mjölnir` en `MjAlnir` (carta inexistente). Corregido.
    - Evidencia: `BulkTest` sobre los 2811 .dck de `Descargados` → **2519 completos 60+15**; el mazo Amulet Titan pasa de `main=0 side=0` a `main=60 side=15`.
    - Las 28 cartas que siguen sin resolver **no existen en XMage** (sets `SOS` con lista `unfinished`, `FRA`, `TRK`, `HOC`, `MSH`): es cobertura de sets, no un bug de importación.
    - Parche: `parches\2026-11-14-import-dck-utf8-v36.patch`. Evidencia: `CHECKPOINT-2026-11-14-import-dck-utf8-v36.md` + `LAB-UI-1.4.62-V2\tools\importtest\`.
    - **Pendiente de despliegue** en la instalación oficial (servidor 17171 sin tocar).

26. Import de .dck v36 — **despliegue oficial** (2026-11-14):
    - Artefacto: solo `mage-client\lib\mage-1.4.63.jar` → SHA256 `2975b2af5116df09e18db3b036dbec15447882cb5faf0e43c2da191c38042d6b`.
    - Backup: `xmage\backup-jars-1.4.63-v36-20261114\cliente\mage-1.4.63.jar` (`f5d9cd7d…106eb9`, v35).
    - Servidor 17171 **intacto** (PID 25548, su core sigue siendo `f5d9cd7d…`).
    - Verificación con `tools\importtest\ImportTest` (JRE del cliente): mazo Amulet Titan → `main=60 side=15`; antes del despliegue daba `main=0 side=0` y `MjAlnir`.
    - **Resuelto (2026-11-14):** la base activa del cliente estaba vacía (135 KB); se reconstruyo sola
      al rearrancar (318 MB, 94797 cartas). Ver punto 27.
    - Parche: `parches\2026-11-14-import-dck-utf8-v36.patch`. Evidencia: `CHECKPOINT-2026-11-14-despliegue-v36.md` + `HANDOFF-2026-11-14-v36-despliegue.md`.

27. Sets v37 — 5 lecciones de SecretsOfStrixhaven (2026-11-14):
    - `SecretsOfStrixhaven.java`: la lista `unfinished` queda vacia (las 5 estaban implementadas, solo excluidas).
    - Artefacto: solo `mage-client\lib\mage-sets-1.4.63.jar` → SHA256 `342f137130d16608d5c5e1b9bbca03ef80b7197cb4dda0d07c752c48266148fb`.
    - Backup: `xmage\backup-jars-1.4.63-v37-20261114\cliente\mage-sets-1.4.63.jar` (`481114db…46b7`).
    - Servidor 17171 **intacto** (sus jars de sets/core no se tocan).
    - Verificacion: base del lab reconstruida (94797 cartas) → BulkTest 2811 `.dck`: **2648 completos 60+15** (antes 2519, +129); nombres no encontrados 28 → 24.
    - Instalacion oficial: `sos5b main=8` y Amulet Titan `main=60 side=15`.
    - Parche: `parches\2026-11-14-habilitar-sos-v37.patch`. Evidencia: `CHECKPOINT-2026-11-14-despliegue-v37.md` + `capturas\20261114-v37-sos\`.

28. v38 — se implementa `Jace's Machinations` (FRA 32) (2026-11-14):
    - Un mazo (UW Control 907434) estaba 57/15 por las 3 copias de esta carta, no implementada en el fork.
    - Nueva carta `JacesMachinations` + declaración en FRA 32/337; `ActivateAbilitiesAnyTimeYouCouldCastInstantEffect` ampliado con duración y filtro del permanente origen (aditivo); tests JUnit (activación de lealtad en turno rival + Empower Jace 8).
    - Artefactos: core `mage-1.4.63.jar` `df3ee872…fb0f` y sets `mage-sets-1.4.63.jar` `01bdcb3f…b8ef8`; backup `backup-jars-1.4.63-v38-20261114\cliente\`; servidor 17171 intacto.
    - Verificación: el mazo UW Control pasa a `main=60 side=15`; BulkTest 2667/2811 completos (antes 2648).
    - **Resuelto (2026-11-14):** base reconstruida por el cliente (94799 cartas) y verificado en la instalacion oficial: el mazo UW Control carga `main=60 side=15`.
    - Parche: `parches\2026-11-14-jaces-machinations-v38.patch`. Evidencia: `CHECKPOINT-2026-11-14-v38-jaces-machinations.md` + `capturas\20261114-v38-jaces\`.

## Disciplina de build y despliegue (2026-11-09)

Aprendido a la dura con el bug `NoSuchMethodError: Token.putOntoBattlefield` (detalle completo
en `CHECKPOINT-2026-11-09-fix-token-api.md`):

- **Para desplegar, SIEMPRE `mvn clean package`** (nunca incremental): el compilador
  incremental recicla `target/classes` viejos cuando los mtimes del delta oficial no están
  alineados y produce jars mixtos (interfaz `Token` API nueva + `CreateTokenEffect`/`Embalm`
  /`Eternalize`/`RoleType` API vieja = crash de partida al crear cualquier token). El comando
  histórico sin `clean` queda PROHIBIDO para despliegues.
- **Los jars mage se despliegan SIEMPRE juntos y del mismo build** (core, common, sets,
  server, player-ai y plugins): nunca un subset. Script oficial:
  `Laboratorio\desplegar-oficial.ps1` (exige servidor parado, crea
  `backup-jars-<version>-<fecha>_<tag>\`, copia 5 lib + 27 plugins).
- Verificación de coherencia post-build y post-despliegue: escáner de constant-pool
  `LAB-UI-1.4.62-V2/capturas/20261109-fix-token-api/scan_putob.py` (compara todas las
  referencias a `Token.putOntoBattlefield` contra los descriptores que declara el core).

## Estado git y sincronización (2026-11-09)

- El remoto `vros01-Kabutosan/XMage-Community-Patch-2` recibe dos repos locales:
  - `XMage-1.4.62V1-src/` (código): ramas `upgrade/official-1.4.62V1` y `upgrade/official-1.4.63V1`
    sincronizadas con GitHub (último commit de código = UI Mod v30).
  - `J:\MTG` (proyecto/docs, rama `main`): sincronizado el 2026-11-09. El `main` histórico del
    remoto (instantánea 2026-09-06) se conservó como ancestro del merge `-s ours`
    (`38bbb2550c7`); el árbol de `main` refleja el disco. La historia se reescribió el mismo día
    para retirar 3 ficheros H2 >100 MB de la era 1.4.61 (SHAs definitivos en el checkpoint
    2026-11-09; cadena original solo local en `backup/main-pre-rewrite-20261109`).
- Bajas registradas en `main` el 2026-11-09: el legado `Proyecto-XMage/` (~122k ficheros ya
  archivados en `_archivo/20261101/`). La historia git conserva todo; detalle en
  `CHECKPOINT-2026-11-09-sync-git.md`.
- Ignorados a partir del 2026-11-09 (no se versionan): `.kilo/` y `Laboratorio/acl-recovery-*/`.
- `Instalacion-XMage/` sigue sin versionarse (binarios pesados); su estado queda documentado en
  los checkpoints y con backups de jars en `Instalacion-XMage\xmage\backup-jars-*`.

29. Migracion upstream 1.4.63 V1 -> V2 (2026-11-21):
    - Arbol superpuesto con xmage_1.4.63V2 (c5a5215fa086) en rama nueva upgrade/official-1.4.63V2 (commit b43984215b, pusheada); la rama v38 queda intacta.
    - 9 solapes fork x upstream resueltos (MageVersion V2+serialVersionUID, PlayerImpl V2+8 guardas, Permanent/PermanentImpl V2+roomCastHalf, ComputerPlayer6 fork+hunk isInGame, MageEditorPane V2+lastBodyRule, SuperiorSpiderMan V2+fix imagen, JacesMachinations/RealityFracture adoptadas de V2).
    - Los 43 marcadores de mods verificados PRESENTE tras la migracion; build limpio BUILD SUCCESS; BD a 595 sets / 94942 cartas.
    - Smoke OK en laboratorio 17191 (capturas\20261121-v2-migracion\) y despliegue oficial verificado: backup en backup-jars-1.4.63-20261121-203017_pre-V2, servidor 17171 y cliente oficial en 1.4.63-V2 conectando sin dialogo de version.
    - Parches: 2026-11-21-migracion-1.4.63V2.patch (consolidado) y 2026-11-21-mods-fork-sobre-V2.patch (mods sobre V2). Restos upstream-deleted sin borrar documentados en CHECKPOINT-2026-11-21.

30. Verificacion independiente de la migracion V2 + 2 fixes del fork (2026-11-21, rama upgrade/official-1.4.63V2):
    - Detector nuevo `Laboratorio/verificar-mods.sh`: 1) estructural (149 ficheros diferenciados de upstream, 0 perdidos), 2) semantico (43 marcadores de mod), 3) presencia de ficheros, 5) POSICION ESTRUCTURAL de cada linea propia del fork contra la rama anterior del fork. Este ultimo detector es el que descubrio los defectos reales: una linea puede seguir "presente" y estar mal colocada.
    - Fix 1 (mod de IA): 6 guardas `Thread.currentThread().isInterrupted()` de `PlayerImpl` (`addModeOptions`, `addTargetOptions`, `addCostTargetOptions`) que el merge de V2 dejo fuera del bucle al que protegen. Verificacion: 9 ocurrencias como en v38 y delta `isInterrupted` = 0 frente a `upgrade/official-1.4.63V1`.
    - Fix 2 (codificacion): comentario 701.52a de `PermanentImpl` con las comillas tipograficas convertidas a mojibake (`ÔÇ£`) devuelto a UTF-8. Unico daño de codificacion de toda la migracion (auditado byte a byte).
    - Paridad demostrada con baseline V1 aislado (`git worktree` en `Laboratorio/_baseline-v1`, commit v38 `e418d5e4fc`): 24 clases de `org.mage.test.AI.**` con recuentos tests/fallos/errores/omitidos IDENTICOS (unico fallo `PreventRepeatedActionsTest` 1 de 4, preexistente en las dos ramas) y `RoomCardTest` 20 tests / 1 fallo identico en las dos.
    - `RoomCardTest.testCopyOnStack` NO es regresion de la migracion: es un bug que el mod Room del fork arrastra desde v38 (la copia de un hechizo Room entra como `PermanentToken` via `Spell.resolve` rama `isCopy()` y nunca recibe `roomCastHalf`). Se probo un fallback por blueprint y se REVRTIO (sube de 1 a 5 fallos). Causa raiz, evidencia y diseño del arreglo correcto: `CHECKPOINT-2026-11-21-verificacion-mods-v2.md` seccion 5 y `HANDOFF-2026-11-21-room-copia-hechizo.md`.
    - BulkTest de los 2811 `.dck` de `Descargados` sobre V2: 2699 mazos completos 60+15 (+32 sobre los 2667 de v38).
    - Suite completa `Mage.Tests` (6809 tests) NO rehecha sobre V2: `SimulationStabilityAITest` bloquea el reactor por diseño (bucle infinito en el hilo de partida) y se bloquea igual en V1 (jstack en las dos ramas). Los 12 nombres de cartas que faltan en BulkTest son de datos, no de codigo.
    - Smoke de laboratorio SUPERADO con los fixes: core `a4a7aaae910341f5` (build 2026-11-21 21:28) en cliente y servidor, conexion y login como `KabutosanLab` en el 17191, 0 excepciones y pestaña "Descargar decks" visible. Capturas en `LAB-UI-1.4.62-V2\capturas\20261121-v2-fix-verificacion\`. Commit de fuente `93d18d2aad`; parche `parches\2026-11-21-v2-fix-guardas-ia-utf8.patch`; `verificar-mods.sh` = 66 OK / 0 fallos. **Ojo al construir**: el comando documentado `-pl Mage.Client,Mage.Server` deja `Mage\target\mage-1.4.63.jar` obsoleto y `montar-lab.sh` copia ese jar, asi que para desplegar cambios del core hay que hacer `clean package` del reactor completo.
    - Leccion de entorno (cuesta 2 smokes): `lanzar-lab.ps1` arranca por WMI y esos JVM heredan la consola de la llamada Bash del harness, que envia Ctrl+C al cerrarla -> servidor y cliente del lab morian ~1 s despues de cada comando (los stderr quedaban con un literal `^C`). Para lanzar el lab desde una sesion de agente usar `LAB-UI-1.4.62-V2\tools\lanzar-lab-detached.ps1` (`Start-Process -WindowStyle Hidden`, consola nueva) y `tools\traer-ventana.ps1` para poner la ventana al frente antes de `captura.sh`.
    - Despliegue oficial de los fixes (2026-11-21 22:53, servidor 17171 parado): `desplegar-oficial.ps1 -Yes -Tag v2-fix` (5 lib + 27 plugins) y ademas 5 jars a `mage-client\lib` (`mage`, `mage-client`, `mage-common`, `mage-sets`, `mage-deck-constructed`) porque el script no cubre el cliente y venian de un build anterior. Backup en `backup-jars-1.4.63-20261121-225345_v2-fix\` con subcarpeta `cliente\`. Comprobado: 37 jars oficiales identicos a los del build, 0 distintos. Recordatorio: el script oficial **no toca `mage-client\lib`**, hay que cubrirlo a mano para no mezclar builds.

31. Dialogo **Abrir/Guardar mazo** moderno (v39, 2026-11-28, rama `upgrade/official-1.4.63V2`, **desplegado**):
    - Nuevo `Mage.Client/src/main/java/mage/client/deckeditor/DeckChooserDialog.java`: sustituye la interface del `JFileChooser` por un navegador propio (cabecera, rail de ubicaciones, migas de pan, lista con iconos vectoriales, busqueda global en Descargados, filtro .dck/.dck_info, pie con accion primaria y atajos Enter/Esc/Backspace). El `JFileChooser` sigue siendo el motor (currentDirectory, filtros y confirmacion de sobrescritura), por lo que LOAD mantiene la regla de oro: siempre empieza en `sample-decks\Descargados`.
    - Escalado real: usa `GUISizeHelper.dialogGuiScale`/`dialogFont` (en el laboratorio, fuente de dialogo 26 -> x1,86) y paleta derivada de `UIManager` (claro/oscuro); el dialogo se centra y se recorta a la pantalla.
    - `DeckEditorPanel`: LOAD y SAVE usan el dialogo; se retira el accesorio lateral de la v2. Comportamiento intacto: import de `.dck`, `ensureDeckName`, `LAST_DECK_FOLDER`, errores de import y `setSelectedFile(null)`.
    - Verificacion: build LIMPIO del reactor (`build-v39-clean-final.log`, BUILD SUCCESS) con `mage-client-1.4.63.jar` SHA256 `53975E6C...3C32`; test funcional del dialogo real `tools\deckchooser-preview\DeckChooserBehaviorTest.java` (5 escenarios OK: abrir, guardar con .dck en la carpeta correcta, nombre vacio, cancelar y busqueda global); smoke de laboratorio con capturas en `LAB-UI-1.4.62-V2\capturas\20261128-deck-loader-ui-v3\`.
    - Despliegue oficial (2026-11-28 18:24, servidor 17171 y cliente cerrados): 5 jars a `mage-client\lib` (`mage`, `mage-client`, `mage-common`, `mage-sets`, `mage-deck-constructed`) desde el build limpio; backup en `backup-jars-1.4.63-20261128-181857_v39-dialogo\cliente\`. Comprobado: los 5 instalados identicos a los del build. El cliente oficial arranca con la v39 (titulo `1.4.63-V2`), aunque el servidor 17171 estaba parado, asi que no se pudo probar el LOAD dentro de la instalacion en esta sesion (si en el laboratorio). Detalle: `CHECKPOINT-2026-11-28-dialogo-mazos-v39.md`; continuacion/rollback: `HANDOFF-2026-11-28-dialogo-mazos-v39.md`.
32. Refinamiento v39b del dialogo de mazos (2026-11-28, **desplegado**):
    - Peticion de Kabutosan tras probar la v39 en la instalacion: quitar el texto amarillo que salia al pasar por encima de un mazo, centrar las letras y afinar la ventana.
    - Eliminado el tooltip nativo del listado (mostraba la ruta absoluta del .dck con el tooltip amarillo de XMage).
    - Cabecera centrada (kicker/titulo/subtitulo, con ancho HTML escalado segun GUISizeHelper), pie reestructurado (filtro/estado a la izquierda, ayuda centrada, botones a la derecha, todo verticalmente centrado), buscador redondeado con anillo de foco y barra de scroll mas visible. Sin cambios de comportamiento.
    - Verificacion: previews offscreen a escala real x1,86, `DeckChooserBehaviorTest` 5/5 OK y build limpio (`mage-client` SHA256 `6ED6D74E...1BD4`).
    - Despliegue oficial (cliente): backup `backup-jars-1.4.63-20261128-185039_v39b-dialogo\cliente`, 5 jars verificados identicos al build, servidor 17171 intacto, cliente oficial relanzado y conectado. Commit de codigo `118b163f48`.
    - Nota: el smoke de clic real en laboratorio de esta iteracion no se pudo completar (ventana del lab minimizada/solapada con el cliente oficial en uso); la integracion real ya estaba validada en v39.
33. Ajuste v39c: selector centrado con sus letras (2026-11-28, **desplegado**):
    - Peticion de Kabutosan: el resaltado gris del selector (ubicaciones del rail) y el selector de filtro deben quedar centrados con sus letras.
    - Rail de UBICACIONES/OTROS SITIOS centrado (texto, etiquetas de seccion y pildora activa simetrica; se retira la barra azul asimetrica de la izquierda) y boton de filtro "Mazos .dck" con el texto centrado y el chevron a la derecha.
    - Sin cambios de comportamiento ni de logica. Verificado con preview a escala real x1,86, `DeckChooserBehaviorTest` 5/5 OK y build limpio (`mage-client` SHA256 `3A3893CE...8A15`).
    - Despliegue oficial (cliente): backup `backup-jars-1.4.63-20261128-190129_v39c-dialogo\cliente`, 5 jars verificados identicos al build, servidor 17171 intacto, cliente oficial relanzado y conectado como Kabutosan. Commit de codigo `49a82f446c`.

34. UI v40 — F0/F1 (2026-11-28, rama `ui/v40-f0-f1`, **solo laboratorio, sin desplegar**):
    - `themes/ThemePalette.java` (nuevo): 15 tokens semánticos de color; `of(theme)` conserva los valores históricos en temas claros.
    - `themes/ThemeType.java`: tema oscuro **Slate arcano** (fondo #12161F, superficie #1B2130, acento #5B8DEF) con botones/iconos de Carbon Fiber y **fondo de mesa histórico (dragón) conservado**; constructores ampliados de forma aditiva (compatibles con los temas existentes). Retroceso = elegir otro tema en Preferencias.
    - `game/PhaseTrackBar.java` (nuevo) + `game/GamePanel.java`: barra de fases v2 de **7 hitos** (Enderezar, Mantener, Robar, Principal 1, Combate con 5 sub-pasos, Principal 2, Final), nombres/tooltips en español, tokens de tema, escala real por `dialogGuiScale`, rail de progreso, anillo de skip, hover y sub-paso de combate. Conserva la semántica (`PHASE_FUSION_SKIP_KEYS`), las teclas F4–F11 y `isUserImputActive()`. Clic derecho alterna barra moderna/clásica y persiste `gamePhaseBarClassic`; la clásica queda intacta como fallback.
    - `MageFrame.java` + `util/stats/UpdateMemUsageTask.java`: chrome superior en español (Paneles, Preferencias, Editor de mazos, Colección, Comentarios, Descargar, Acerca de, Memoria usada, CONECTAR AL SERVIDOR) y fix del recorte de textos dinámicos del toolbar.
    - Build limpio del módulo cliente: `mage-client-1.4.63.jar` SHA256 `3B5C8830…85151`. Smoke de lobby en 17191 con tema Slate + FlatLaf dark, sin excepciones; capturas en `LAB-UI-1.4.62-V2\capturas\20261128-ui-v40\`.
    - Herramientas: `tools\PrefsSet.java`, `tools\phasebar-preview\PhaseBarPreview.java`, `ui-real.ps1` con `XCP_HWND` (solo laboratorio).
    - **Pendiente antes de desplegar**: smoke dentro de partida con captura real de la barra (no se pudo automatizar el clic en esta sesión) y el resto de F1/F2 del `INFORME-REMODELACION-UI-2026-11-28.md` (paneles de jugador, log, carta grande, barra superior de un renglón, ventanas). Detalle completo en `CHECKPOINT-2026-11-28-ui-v40.md`.

35. Despliegue oficial UI v40 (2026-11-28, **cliente desplegado; servidor 17171 intacto**):
    - Artefacto: solo `mage-client\lib\mage-client-1.4.63.jar` → SHA256 `EF1D70F708A99C7A81B5EA85EBBD7D4205E4A4D21F814F426C48D11CB65866DD` (hotfix del lobby incluido).
    - Backup: `xmage\backup-jars-1.4.63-20261128-2355_v40\cliente\mage-client-1.4.63.jar` (v39c, `3A3893CE…348A15`) y `…jar.v40-inicial` (`60344EC8…E3C766`).
    - Verificación: build limpio del módulo cliente, `verificar-mods.sh` 66 OK/0 fallos, smoke de laboratorio (lobby, partida vs IA, overlay F1, Game End, Preferencias). Tras desplegar se detectó y corrigió un bloque blanco del lobby en tema claro (`fillsViewportHeight`); cliente oficial relanzado con el jar corregido y conectado al 17171. Capturas: `Laboratorio\capturas-v40-oficial.png` y `capturas-v40-oficial-hotfix.png`.
    - El servidor oficial 17171 y sus jars no se tocaron. El cliente oficial se cerró a la fuerza para copiar el jar (el cierre limpio no terminó en 15 s) y se relanzó con la misma línea de comandos (`-Dsun.java2d.uiScale=1.5`).
    - Tema: la instalación sigue en `Default`; para ver el rediseño oscuro hay que elegir en Preferencias → GUI Theme = `Slate arcano` y L&F = `FlatLaf dark` (retroceso: volver a Default/Nimbus).
36. Hotfix mano v40 (2026-11-29, **desplegado**):
    - Bug reportado: en partida, sin tocar nada, la mano se reducia poco a poco. Causa: HandPanel.fitToArea() se reevaluaba sobre el espacio que a su vez cambiaba al encoger las cartas (realimentacion), y ademas cambiaba el tamano configurado.
    - Fix: se elimina el auto-fit (campo, metodo y llamadas en HandPanel/GamePanel); la mano vuelve a usar siempre GUISizeHelper.handCardDimension (escala configurada por el usuario). Verificado en laboratorio con capturas a 0 s y 60 s identicas (`43-mano-t0.png` / `44-mano-t60.png`).
    - Desplegado en cliente oficial: `mage-client-1.4.63.jar` SHA256 `829B874408ED355F059208E8D69298A50034BF4A7240F54C2018468027BE910E`; backup del jar anterior en `backup-jars-1.4.63-20261128-2355_v40\cliente\mage-client-1.4.63.jar.v40-hotfix-lobby`. Servidor 17171 intacto.
    - Efecto secundario conocido: el cierre forzado del cliente para copiar el jar marco la partida en curso como abandonada (aparece en el lobby); no afecta a la instalacion ni al servidor.
37. Ajustes de partida y sideboard v40 (2026-11-29, **desplegado**):
    - Mano: eliminado el auto-fit que la reducia sola; usa el tamano configurado (capturas 43/44 identicas).
    - Log: arranca **colapsado** al empezar la partida y, al expandirlo, usa fondo oscuro opaco con texto claro para leerse sobre el arte (`ChatPanelBasic`), con reintentos diferidos porque la restauracion de splitters lo reabria.
    - Fases: etiquetas medidas y agrupadas con separacion fija (antes celdas iguales a todo el ancho).
    - Panel de jugador: la energia ya se muestra siempre (antes se ocultaba al estar a 0).
    - Sideboard: cabecera `Mazo principal` / `Banquillo` en espanol, botones `Brillo`/`Mas antigua`, tabla con colores del tema y anchos legibles (`DragCardGrid`/`CardsList`).
    - Verificado en laboratorio con capturas `46` (log colapsado), `47` (sideboard), `48/49` (fases y log final). Desplegado en el cliente oficial con jar SHA256 `8240FD6F…C814229`; backup previo en `..._v40\cliente\mage-client-1.4.63.jar.v40-handfix`; servidor 17171 intacto.
38. UI v41 (2026-11-29, **desplegado en cliente oficial**, verificado con criaturas en mesa):
    - Mareo de invocacion: badge centrado en la carta, compacto y translucido; ya no cubre del 20% al 80% ni se sale por el borde (`CardPanelRenderModeImage.overlayPanel`). En modo MTGO/texto: X centrada 35%-65% con dos diagonales translucidas (`CardRenderer.drawOverlays`); el fix `b44ad42320` corrige el poligono cerrado que dibujaba un reloj de arena en vez de una X.
    - Ventana del avatar: el numero de vida pasa de tapar la cara (rect 5,18,75,40) a un badge compacto con pill translucida en la esquina superior derecha (`HoverButton.centerTextArea`); la preferencia de mostrar vida se respeta.
    - Paneles de jugador: vida protagonista centrada en negrita, columnas fijas icono+valor, filas reapareadas (mano|biblioteca, cementerio|exilio, energia|veneno, experiencia|rad, ticket, manas) y altura dinamica sin hueco muerto (`PlayerPanelExt.fitPanelHeight`). Hotfix `6243b0aa89`: valores sin doble escalado de fuente y celdas fijas (biblioteca 53/60 visible, sin "...").
    - Verificado en laboratorio (17191): capturas `v41-lab-025027/030633.png` (paneles y avatar) y evidencia de mareo en `parches/evidencia-20261129-v41-mareo/` (01 reloj de arena pre-fix, 02 carta sana, 03 X centrada post-fix, 04 pantalla de partida). El smoke-agent en modo play resuelve mulligan, fuerza mazos, contesta el starting-player y exporta la carta renderizada + pantalla al detectar mareo activo.
    - Codigo en rama `ui/v40-f0-f1` (commits `dad4583043`, `6243b0aa89`, `b44ad42320`, pusheados al fork). Desplegado en cliente oficial con aprobacion de Kabutosan: jar SHA256 `1CCDB3B44AF552E300AED02EA38F1B301A7BF3F636B3D0E497483D7513D395D1` (identico al verificado en lab), backup del jar anterior en `backup-jars-1.4.63-20261129-161618_v41\cliente\`; servidor oficial 17171 intacto. Captura de arranque oficial: `capturas-v41-oficial-161649.png`.
39. v42 (2026-11-29): panel de jugador alineado y mas grande, vida mayor, barra de fases a lo ancho y sideboard en espanol con accesibilidad. Verificado en laboratorio y **desplegado en cliente oficial** (SHA DBA3ABD1...937913B, backup backup-jars-1.4.63-20261129-165217_v42), commit b72b76d836. Ver CHECKPOINT-2026-11-29-ui-v42.md.
