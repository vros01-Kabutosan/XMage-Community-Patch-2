# HANDOFF 2026-11-29 — UI v41 (mareo/avatar/paneles): verificado y DESPLEGADO

**Punto exacto de continuación:** rama `ui/v40-f0-f1` de
`J:\MTG\Laboratorio\XMage-1.4.62V1-src`, commits `dad4583043` (v41),
`6243b0aa89` (hotfix fuente/celdas) y `b44ad42320` (fix X del mareo), los tres
pusheados al fork. Doc en rama `docs-v2-20261121` de `J:\MTG`.
Laboratorio: `J:\MTG\Laboratorio\lanzar-lab-v41-smoke.ps1` (modos `create,hotkeys,play`),
capturas `capturar-lab-v41.ps1`, recortes `crop-sonda.ps1`, paradas `matar-lab.ps1`.
Maven: `C:/Users/vros0/apache-maven-3.9.6/bin/mvn.cmd` (no está en PATH).

## Pendiente 1 — libraryLabel mostraba "..." : RESUELTO

Causa raíz: doble escalado de fuente en `PlayerPanelExt` (`fontValuesZero/NonZero`
derivaban de un font ya escalado por `sizeMod()`). Fix en `6243b0aa89`:
`defaultFont.deriveFont(...)` sin re-escalar + celdas fijas `sizeMod(24)`.
Evidencia: `v41-lab-025027.png` / `v41-lab-030633.png` (biblioteca 53/60 visible).

## Pendiente 2 — smoke-agent modo play y evidencia de mareo: RESUELTO

`SmokeAgent.java` (LAB-UI-1.4.62-V2/tools/smoke-agent/, **gitignored, no commiteable**;
compilar SIEMPRE `javac -encoding UTF-8 --release 8 -d classes SmokeAgent.java` y
empaquetar `jar cfm smoke-agent.jar MANIFEST.MF -C classes .`; si el jar está
bloqueado, `matar-lab.ps1` antes). Estado final del agente:

- Mazos deterministas: `forceDecks` usa `NewPlayerPanel.setDeckFile` (p1 = Affinity
  2004) y `TablePlayerPanel.setPlayerDeck` (IA = Cali-Nightmare 1998, whose
  Recurring Nightmare reanima criaturas cada turno → ventanas de mareo repetidas).
- Mulligan: botón `Keep` dentro de GamePane (no en diálogo) → `doClick`.
- Starting player: el query GAME_TARGET de "Select a starting player" se contesta
  por reflexión con `SessionHandler.sendPlayerUUID(gameId, playerId)` (la UI no lo
  mostraba); guardado por `lastTargetMessageId`.
- Descartes/selecciones: filtros de cartas con `contains("CardPanel")` (las clases
  concretas son `CardPanelRenderModeMTGO/Image`, no terminan en "CardPanel");
  clic sintético en carta choosable de la mano + confirmación de botones
  ok/done/confirm visibles.
- Mesa: reintento de `btnOK` cada ~10 s si `NewTableDialog` sigue abierto.
- Overlay de atajos: F1 lo ABRE (toggle); ahora se oculta por nombre
  (`mage.client.game.HotkeysOverlay.setVisible(false)`), no con F1.
- **Evidencia de mareo**: `logBattlefield` lee `hasSickness()`/`isCreature()` de cada
  carta; al detectar criatura con mareo exporta (EDT, `invokeAndWait`) la imagen
  renderizada vía `renderCard` privado por reflexión (fallback `paint`) a
  `~/.qoder/tmp/J--MTG/crops/card-sick-<nombre>-<HHmmss>.png` + pantalla completa
  con `java.awt.Robot` (`pantalla-sick-<HHmmss>.png`), y una carta sana de
  comparación. Máx. 2 dumps con mareo + 1 sana por ejecución.

Hallazgo y fix de código: el `drawPolygon` de `CardRenderer.drawOverlays` con
puntos `{x1,x2,x1,x2}/{y1,y1,y2,y2}` dibuja un **reloj de arena** (barras
horizontales), no una X. Fix `b44ad42320`: dos `Line2D.Double` por capa.
Evidencia commiteable en `parches/evidencia-20261129-v41-mareo/`:
01 pre-fix (reloj de arena), 02 sana, 03 post-fix (X centrada translúcida sobre
la ilustración, texto legible), 04 pantalla de partida.

Nota: las capturas de pantalla completa pueden salir con otras ventanas del
escritorio encima (p. ej. la app de chat); el dump de carta es la evidencia
limpia porque renderiza el componente fuera de pantalla.

## Pendiente 3 — despliegue oficial: RESUELTO 2026-11-29

Aprobación expresa de Kabutosan recibida. Despliegue solo de cliente con
`desplegar-cliente-v41.ps1`: backup del jar anterior en
`Instalacion-XMage\xmage\backup-jars-1.4.63-20261129-161618_v41\cliente\`,
copia de `mage-client-1.4.63.jar` (commit `b44ad42320`) a
`mage-client\lib\`, SHA256 `1CCDB3B44AF552E300AED02EA38F1B301A7BF3F636B3D0E497483D7513D395D1`
idéntico al jar verificado en laboratorio. Cliente oficial arrancado y captura
`capturas-v41-oficial-161649.png` (el diálogo "server offline" es esperado:
17171 estaba parado y NO se tocó, ni su DB). Rollback: copiar de vuelta el jar
del backup. El jar anterior del lab quedó en `LAB-UI-1.4.62-V2/backup-jars-v41a/`.

## Prompt listo para el siguiente worker

> La UI v41 de XMage está completa, verificada en laboratorio (17191) y
> desplegada en el cliente oficial (2026-11-29, SHA `1CCDB3B4…D395D1`, backup en
> `backup-jars-1.4.63-20261129-161618_v41`). Lee `CHECKPOINT-2026-11-29-ui-v41.md`
> y este HANDOFF para el detalle. Si aparece un regression, rollback copiando el
> jar del backup y reproduce en lab antes de tocar oficial. Al terminar un bloque
> de trabajo, `matar-lab.ps1` para dejar el laboratorio apagado.