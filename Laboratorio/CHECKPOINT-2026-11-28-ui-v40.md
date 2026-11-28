# CHECKPOINT 2026-11-28 — UI v40 F0/F1 (tokens + tema oscuro + barra de fases v2)

**Estado:** implementado en laboratorio, build OK, smoke de lobby OK. **No desplegado** en la instalación oficial.
**Rama de código:** `ui/v40-f0-f1` (creada desde `upgrade/official-1.4.63V2`).
**Regla:** solo sumar; la UI anterior queda como fallback (tema clásico + barra clásica con clic derecho).

## Qué se ha hecho

1. **Fundación de tokens** — `Mage.Client/src/main/java/mage/client/themes/ThemePalette.java` (nuevo).
   - 15 tokens semánticos (bg, surface, surfaceElevated, border, borderSubtle, text, textMuted, accent, accentSoft, success, warning, danger, info, overlay, focus).
   - `ThemePalette.of(theme)` deriva del tema activo y conserva los valores históricos en temas claros; `dark()`/`light()` para previews y UI v2.
2. **Tema oscuro «Slate arcano»** — `themes/ThemeType.java`.
   - Nueva constante `SLATE_ARCANO`: paleta oscura (fondo #12161F, superficie #1B2130, acento #5B8DEF), botones/iconos de fase del tema Carbon Fiber (ya oscuros) y **fondo de mesa histórico (dragón)** conservado mediante `battleBackgroundPathOverride`.
   - Constructor ampliado de forma aditiva: cualquier tema existente mantiene su comportamiento (22/23 args delegan en el constructor de 24 con overrides `null`).
   - Retroceso: elegir otro tema en Preferencias → GUI Theme (Default, Carbon Fiber…). Con Slate se recomienda L&F **FlatLaf dark** (el tema de color y el L&F son independientes en XMage).
3. **Barra de fases v2** — `game/PhaseTrackBar.java` (nuevo) + integración en `game/GamePanel.java`.
   - 7 hitos reales: Enderezar · Mantener · Robar · Principal 1 · Combate (5 sub-pasos plegados) · Principal 2 · Final.
   - Nombres y tooltips en español; tooltip con la acción real de la macro y su tecla (`getCachedKeyText`).
   - Tokens de tema, escala real (`GUISizeHelper.dialogGuiScale`, alto 40 × escala), rail de progreso del turno, sub-paso de combate, anillo de skip, hover, cursor.
   - **Se conserva la semántica**: cada hito ejecuta la misma macro que `PHASE_FUSION_SKIP_KEYS`; teclas F4–F11 intactas; `isUserImputActive()` respetado.
   - **Retroceso**: clic derecho sobre la barra (moderna o clásica) alterna el estilo y persiste `gamePhaseBarClassic` en preferencias. La barra clásica sigue existiendo y actualizándose.
   - Modo compacto disponible en código (`setCompact`) para una fase posterior (ajuste de usuario).
4. **Español del chrome** — `MageFrame.java` y `util/stats/UpdateMemUsageTask.java`.
   - Toolbar: Paneles, Preferencias, Editor de mazos, Colección, Comentarios, Descargar, Acerca de, SALIR, Memoria usada, CONECTAR AL SERVIDOR / AUTO-CONEXIÓN, menús de descarga.
   - Arreglo del recorte de textos dinámicos del toolbar (Paneles (n), usuario@servidor, memoria): el ancho máximo se recalcula al cambiar el texto.
5. **Herramientas de verificación** (en `LAB-UI-1.4.62-V2/tools/`):
   - `PrefsSet.java` — escribe preferencias con la API de Java (necesario: `reg add` no llega al nodo real que lee el cliente).
   - `phasebar-preview/PhaseBarPreview.java` — render offscreen de la barra en varios estados (oscuro/claro, combate, compacto) a escala real.
   - `ui-real.ps1` — acepta `XCP_HWND` para dirigir clics/capturas solo al cliente de laboratorio.

## Build y evidencia

- Build: `mvn -B -q -DskipTests -pl Mage.Client package` → **BUILD SUCCESS** (log `LAB-UI-1.4.62-V2/build-ui-v40-package4.log`).
- Jar cliente (primer corte): `3B5C8830…85151`.
- **F1-b (segundo corte)**: `HandPanel.fitToArea()` auto-ajusta las cartas al espacio real (ancho y alto; sin recorte ni scroll horizontal) y `PlayerPanelExt` oculta los contadores de veneno/energía/experiencia/rad/ticket cuando están a 0. Jar SHA256 `D52CBFF7…EC87F`.
- **F1-c/e (tercer corte)**: log de partida con superficie y colores del tema (timestamps atenuados, mensajes claros, estados ámbar, nombres por rol), carta grande con superficie neutra sin bisel, barra superior compacta (acción «...» para Comentarios/Descargar/Acerca de, memoria solo si >80 %, título corto `XMage 1.4.63-V2`). Jar SHA256 `51CF6214…E17ACB2`; capturas `16` y `17`.
- **F2 parcial (cuarto corte)**: lobby con columnas de ancho legible y estilo plano (sin líneas verticales), columnas de bajo valor ocultas por defecto (Info, Password, Created, Quit %, Min Rating) y acciones Join/Watch/Replay coloreadas por tipo; paneles/divisores del juego transparentes para que no aparezcan cajas oscuras del L&F en zonas vacías. Jar SHA256 `6500FA98…32C3DB9`; capturas `21` (lobby) y `22` (partida sin caja).
- **F1/F2 (quinto corte)**: paneles de jugador sin ruido (mana del pool y contadores ocultos hasta que tienen valor), `GameEndDialog` con superficie/tipografía del tema y textos en español, `PickPileDialog` con botones de acento y textos en español. Jar SHA256 `115E5473…2D37C8`; captura `23` (panel limpio). Game End y Pick Pile quedan pendientes de captura real (requieren fin de partida/efecto de pila).
- **DialogKit (sexto corte)**: `util/gui/DialogKit.java` con tokens, escala, tipografía, roles de botón (primario/secundario/peligro) y teclado Enter/Esc. Aplicado a `AboutDialog` (español, superficie del tema) y `UserRequestDialog` (jerarquía visual + Enter/Esc). Jar SHA256 `6B84FB47…A5402746`; smoke de partida OK (`24`). Captura real de About/peticiones pendiente.
- **F3 (séptimo corte)**: `ConnectDialog` en español (servidor/usuario/contraseña/acciones) y con jerarquía de botones; `CardSelector` del editor con texto del tema (antes blanco fijo), tabla plana y anchos legibles. Jar SHA256 `C24E6752…C81FA8`; captura `25` (Connect en español) y `26` (smoke de partida). El selector de cartas queda pendiente de captura dentro del editor.
- **F3 (octavo corte)**: editor de mazos con nombre de mazo y tipografía del tema (fuera blanco/Tahoma fijos), torneo con bordes token (fuera `EtchedBorder`) y draft con mesa/tiempo del tema (fuera azul fijo y `BevelBorder`). Jar SHA256 `C3245E33…8BBAAA`. La captura del editor con el agente no se pudo completar (el `showDeckEditor` por reflexión lanza NPE en el laboratorio); abrirlo a mano o ajustar el agente queda pendiente.
- **F4 (noveno corte)**: overlay de atajos con `F1` (`HotkeysOverlay`) con la chuleta completa, centrado y cerrable con Esc/F1; Preferencias ahora es redimensionable. Jar SHA256 `EF086CFB…132EF3`. El overlay se abrió por acción interna del agente; la captura quedó tapada por la ventana de noticias de XMage y queda pendiente de una captura limpia.
- **F4/F2 (décimo corte)**: overlay de atajos verificado en partida (captura `32`, sin duplicados, F1/F2/F3/F4…), y `GameEndDialog` con el texto ya sin recortes (fuente y bounds ajustados, título/pestañas/botón en español). Capturas `32` y `34`. El agente de laboratorio también sabe cerrar la ventana de noticias y conceder la partida para capturar el Game End. Jar SHA256 `0DA91C5E…105D8D`.
- **Verificación de mods (2026-11-28)**: `verificar-mods.sh` sobre `ui/v40-f0-f1` → 66 comprobaciones OK, 0 fallos; 149 ficheros del baseline + 12 nuevos del rediseño (PhaseTrackBar, ThemePalette, DialogKit, HotkeysOverlay, etc.). Ningún mod de v28–v39 perdido.
- **F3 (undécimo corte)**: colección con etiquetas/opciones en español y colores del tema (fuera blanco fijo), aviso del libro con token de peligro; diálogo de descargas de imágenes en español y con botones primario/secundario/peligro. Jar SHA256 `36ED9E38…42D08CE`. Capturas de colección/descargas pendientes (requieren abrir esas ventanas).
- **F2/F4 (duodécimo corte)**: Preferencias con **buscador Ctrl+F** (salta a la pestaña y enfoca el control que coincide) y bordes de prioridad de los paneles de jugador con tokens del tema (verde/rojo/ámbar). Jar SHA256 `31AE022B…198703`; Preferencias abre correctamente en el laboratorio (la captura del diálogo separado queda pendiente).
- **Iconografia (decimocuarto corte)**: iconos de la barra superior escalados con dialogGuiScale (antes 16 px fijos), render bicubico y captura `38`. Jar SHA256 `FC8A6F0E…8520AB` + este corte.
- **Pulido final (decimotercer corte)**:: foco de teclado visible en los botones de `DialogKit`, acentos correctos en fases/atajos y Game End; documento de continuidad `HANDOFF-2026-11-28-ui-v40-pendientes.md` con cómo retomar, backlog priorizado y riesgos conocidos. Jar SHA256 `FC8A6F0E…8520AB`.

## Backlog restante (no bloqueante, para próximas iteraciones)

- Preferencias: buscador de opciones (Ctrl+F) y ajuste fino de escalado de toda la ventana.
- Paneles de jugador: rediseño de vida como protagonista + chips de zonas (hoy solo se ocultó el ruido).
- Iconografía: migrar `menu/`, `buttons/`, `phases/` e `info/` a SVG por tamaño (hoy PNG de una resolución).
- Movimiento/estados: transiciones cortas y estados hover/pressed/focus homogéneos en componentes base.
- Accesibilidad: foco visible, navegación por teclado en lobby/diálogos y contraste mínimo.
- i18n exhaustiva: filtros del lobby, etiquetas del editor, preferencias y tooltips restantes.
- Capturas de editor, Pick Pile y ventanas de Preferencias.
- Despliegue oficial: **no realizado** (requiere aprobación expresa y smoke final en la instalación).
- **Smoke en partida OK**: agente `tools/smoke-agent` (solo laboratorio) abre New Table, crea mesa contra la IA y pulsa Start sin clics globales; partida iniciada y **captura real de la barra v2** en `capturas/20261128-ui-v40/12-partida-barra-v2.png` y `15-partida-espera.png` (mano ya sin recorte).
- Cliente de laboratorio actualizado (backup del jar anterior en `cliente/lib/mage-client-1.4.63.jar.pre-v40`).
- Preferencias de laboratorio: `themeSelection=Slate arcano`, `lafSelection=FlatLaf dark` (nodo `XMageLabUIv2/mage/client`).
- Smoke lobby: arranca, conecta a 17191 como KabutosanLab, sin excepciones en `cliente-lab.log`; capturas en `capturas/20261128-ui-v40/` (`05` toolbar completo, `11` lobby oscuro final).
- Preview de la barra: `C:\Users\vros0\AppData\Local\Temp\ui-v40-preview\fase2.png` (regenerable con `PhaseBarPreview`).

## Pendiente / límites verificados

- **Smoke en partida resuelto** con el agente de laboratorio (`tools/smoke-agent`): crea mesa contra IA y arranca la partida sin clics globales. Capturas `12` y `15`.
- Ajustes de chrome restantes (F1/F2 del informe): paneles de jugador (rediseño completo), log, carta grande, barra superior de un renglón, lobby/ventanas.
- La preferencia `gamePhaseBarClassic` no tiene aún casilla en Preferencias (se cambia con clic derecho); añadirla es trivial en F1.
- i18n completa: solo chrome superior y barra de fases; el resto del cliente sigue en inglés.

## Rollback

- UI clásica: Preferencias → GUI Theme = `Default` (o el tema anterior) y clic derecho en la barra de fases → barra clásica.
- Jar anterior del lab: copiar `cliente/lib/mage-client-1.4.63.jar.pre-v40` sobre `mage-client-1.4.63.jar`.
- Instalación oficial **intacta** (servidor 17171 y cliente oficial sin tocar).
- Permisos Windows: la reparación de ACL dejó backups y scripts en `Laboratorio/_acl-repair-20261128/` (comandos `ROLLBACK` impresos en el informe).

## Despliegue oficial v40 (2026-11-28)

- Cliente oficial actualizado solo con `mage-client-1.4.63.jar` SHA256 `EF1D70F7…5866DD` (hotfix de lobby incluido); servidor 17171 y sus jars intactos.
- Backup en `xmage\backup-jars-1.4.63-20261128-2355_v40\cliente\`: v39c (`3A3893CE…`) y v40 inicial (`60344EC8…`).
- Verificación post-despliegue: cliente arranca, conecta al 17171, título `XMage 1.4.63-V2`, toolbar compacta en español y lobby con columnas nuevas; se corrigió el bloque blanco del lobby en tema claro antes de cerrar. Capturas `capturas-v40-oficial-hotfix.png`.
- El tema de la instalación sigue en `Default`; para el rediseño oscuro: Preferencias → GUI Theme = Slate arcano + L&F = FlatLaf dark (retroceso por tema/L&F).
## Hotfix mano (2026-11-29)

- Bug: la mano se reducia sola por el auto-fit de v40 (realimentacion con el espacio disponible). Se elimina itToArea y sus llamadas; la mano usa siempre el tamano configurado en Preferencias.
- Verificacion: capturas `43-mano-t0` y `44-mano-t60` identicas (tema Default, 4K).
- Desplegado: cliente oficial con jar `829B8744…7BE910E`; backup `…_v40\cliente\mage-client-1.4.63.jar.v40-hotfix-lobby`; servidor 17171 intacto.
## Ajustes de partida y sideboard (2026-11-29, desplegado)

- Log colapsado al inicio + fondo oscuro opaco y texto claro; reintentos a 250/700/1400 ms y min-size 0 del split derecho.
- Fases agrupadas con separacion fija; energia siempre visible en el panel de jugador.
- Sideboard: `Mazo principal`/`Banquillo`, `Brillo`/`Mas antigua` y tabla con tokens/anchos.
- Evidencia: capturas 46–49. Jar oficial `8240FD6F…C814229`; backup `..._v40\cliente\mage-client-1.4.63.jar.v40-handfix`; servidor 17171 intacto. Commits: `1021b6bae0` (codigo).