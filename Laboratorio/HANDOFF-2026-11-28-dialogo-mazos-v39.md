# HANDOFF 2026-11-28 — diálogo Abrir/Guardar mazo (v39 / DeckChooserDialog)

**Tarea:** modernizar la ventana LOAD/SAVE del Deck Editor (bonita, minimalista, intuitiva) sin
romper que LOAD abra en `Descargados` ni el resto del flujo de mazos.
**Estado:** LISTO-PARA-DESPLEGUE (código + build + lab OK; smoke funcional parcial; falta smoke
limpio con mazo válido, prueba SAVE en vivo y despliegue oficial).
**Worker anterior:** DSH (continuación del trabajo de EvoX, que lo dejó a medias por cuota).
**Fecha:** 2026-11-28 18:05 (Europe/Madrid).

## Contexto mínimo

Kabutosan pidió seguir mejorando la ventana «Abrir mazo» del editor de decks. La v1/v2 dejada por
EvoX solo añadía un accesorio lateral al `JFileChooser` de Metal y seguía viéndose anticuada. En
esta v39 se sustituye la interface por un navegador propio (`DeckChooserDialog`) manteniendo el
`JFileChooser` como motor (filtros, `currentDirectory`, confirmación de sobrescritura).

## Hecho y verificado (con evidencia)

- `DeckChooserDialog.java` nuevo (1.589 líneas) y `DeckEditorPanel.java` integrado (LOAD y SAVE).
- Build `mage-client-1.4.63.jar` OK.
  - Ruta: `J:\MTG\Laboratorio\XMage-1.4.62V1-src\Mage.Client\target\mage-client-1.4.63.jar`
  - SHA256: `6690718A0B9D893824E0E436BDF853DDB9E73EB81D602F1C554316E486F49E80`
  - Log: `Laboratorio\build-deck-loader-ui-v6.log` (BUILD=0).
- Tests baseline (mismo árbol, antes del retoque final): `test-client-deck-loader-ui.log`,
  71 tests / 3 fallos preexistentes de `DownloadPicturesServiceTest` (GUI refresh), no relacionados.
- Lab montado con el jar final: `LAB-UI-1.4.62-V2\cliente\lib\mage-client-1.4.63.jar` con el mismo SHA256.
  Servidor y cliente **parados** ahora mismo.
- Smoke real parcial (cliente 1.4.63-V2 build 16:55, 17191):
  - El diálogo abre en **Mazos descargados**: captura `capturas\20261128-deck-loader-ui-v3\26-lab-cliente-real-abrir-mazo.png`.
  - Búsqueda «atraxa» global OK (25 resultados con carpeta de origen).
  - Seleccionar + «Abrir mazo» devuelve el fichero al editor (el diálogo se cierra y el editor
    procesa el mazo). El `.dck` probado tenía errores de import de su propio contenido
    (`capturas\...\mazo-invalido-detectado-en-smoke.dck`), así que no sirve como smoke limpio.
- Previews offscreen (herramienta `Laboratorio\tools\deckchooser-preview\DeckChooserPreview.java`):
  `capturas\20261128-deck-loader-ui-v3\20-preview-abrir-archivos.png` … `25-preview-descargados.png`,
  incluida la escala real del cliente ×1,86 (`21-preview-abrir-escala-cliente.png`).

## Punto exacto de continuación

1. Smoke limpio en laboratorio (servidor/cliente parados):

   ```powershell
   & 'C:\Program Files\Git\bin\bash.exe' J:\MTG\Laboratorio\LAB-UI-1.4.62-V2\montar-lab.sh
   # lanzar con consola nueva (evita el Ctrl+C de WMI):
   Start-Process powershell.exe -ArgumentList '-NoProfile','-ExecutionPolicy','Bypass','-File','J:\MTG\Laboratorio\LAB-UI-1.4.62-V2\tools\lanzar-lab-detached.ps1' -WindowStyle Hidden
   ```

   - Abrir Deck Editor → LOAD; comprobar que arranca en «Mazos descargados».
   - Cargar un mazo **válido** (p.ej. uno de `LAB-UI-1.4.62-V2\cliente\sample-decks\` que no esté
     en Descargados, o un `.dck` de `Descargados\Standard` cuyo BulkTest pasó) y confirmar que no
     salen errores de importación y que el editor muestra el mazo.
   - Probar SAVE: nombre del mazo + guardar en una carpeta temporal; comprobar que el `.dck`
     resultante se puede volver a cargar. Confirmación de sobrescritura al repetir.
2. Si el smoke pasa, desplegar **solo cliente** en la instalación oficial (el script
   `desplegar-oficial.ps1` NO cubre `mage-client\lib`):

   ```powershell
   # 1) backup
   $inst='J:\MTG\Instalacion-XMage\xmage'; $stamp=Get-Date -Format 'yyyyMMdd-HHmmss'
   $bak="$inst\backup-jars-1.4.63-${stamp}_v39-dialogo\cliente"; New-Item -ItemType Directory -Force $bak | Out-Null
   Copy-Item "$inst\mage-client\lib\mage-*.jar" $bak -Force
   # 2) copiar los 5 jars del build (cliente + core/common/sets/deck-constructed)
   $src='J:\MTG\Laboratorio\XMage-1.4.62V1-src'
   Copy-Item "$src\Mage.Client\target\mage-client-1.4.63.jar","$src\Mage\target\mage-1.4.63.jar","$src\Mage.Common\target\mage-common-1.4.63.jar","$src\Mage.Sets\target\mage-sets-1.4.63.jar","$src\Mage.Server.Plugins\Mage.Deck.Constructed\target\mage-deck-constructed-1.4.63.jar" "$inst\mage-client\lib\" -Force
   ```

   Antes de copiar, cerrar **solo** el cliente oficial (nunca el servidor 17171 ni su BD).
3. Actualizar `LEEME.md` (apartado de mods, ya hay borrador de la entrada 31) y `CHECKPOINT`,
   regenerar el parche (ver Artefactos) y hacer commit/push en la rama del fork.

## Pendiente (por este orden)

- [ ] Smoke limpio LOAD con mazo válido → se da por bueno si no hay diálogo de errores de import y
      el editor muestra las cartas del mazo.
- [ ] Smoke SAVE real (crear `.dck` nuevo + sobrescribir) → se da por bueno si el fichero se puede
      recargar y la confirmación de sobrescritura aparece.
- [ ] Despliegue oficial de los 5 jars de cliente con backup → verificar que el cliente oficial
      arranca y abre el diálogo nuevo.
- [ ] Empujar commits y parche a GitHub (`vros01-Kabutosan/XMage-Community-Patch-2`).

## Riesgos / prohibido

- **No tocar el servidor oficial 17171 ni su base de datos**; el cambio es solo de cliente.
- No desplegar un subset de jars rehechos del core: el cliente se despliega con los 5 jars juntos.
- El diálogo usa `GUISizeHelper.dialogGuiScale`/`dialogFont`; si se cambia la fuente de diálogo en
  preferencias, el diálogo se reescala al abrirse (no en caliente).
- `DeckChooserDialog` es package-private y solo lo usa `DeckEditorPanel`.

## Rollback

- Código: `git revert` del commit v39 en `upgrade/official-1.4.63V2` (2 ficheros).
- Instalación: restaurar los jars de `backup-jars-1.4.63-<fecha>_v39-dialogo\cliente\` (aún no
  existe: no desplegado).

## Artefactos

- Parche: `Laboratorio\parches\2026-11-28-dialogo-mazos-v39.patch`
- Jar: `Laboratorio\XMage-1.4.62V1-src\Mage.Client\target\mage-client-1.4.63.jar`
  SHA256: `6690718A0B9D893824E0E436BDF853DDB9E73EB81D602F1C554316E486F49E80`
- Fuente: `Mage.Client\src\main\java\mage\client\deckeditor\DeckChooserDialog.java`
  y `DeckEditorPanel.java` (rama `upgrade/official-1.4.63V2`).
- Evidencia: `LAB-UI-1.4.62-V2\capturas\20261128-deck-loader-ui-v3\`
  (`20-…25-` previews, `26-lab-cliente-real-abrir-mazo.png`), logs `build-deck-loader-ui-v6.log`,
  `montar-lab-deck-loader-ui-v6.log`, `cliente-lab.log`.
- Herramienta de preview: `Laboratorio\tools\deckchooser-preview\DeckChooserPreview.java`
  (compila con `javac --release 8` contra `Mage.Client\target\classes`; renderiza el diálogo a PNG
  sin abrir el cliente).

## Prompt listo para el siguiente worker

> Continúa el trabajo del diálogo Abrir/Guardar mazo del Deck Editor XMage (v39, fichero nuevo
> `J:\MTG\Laboratorio\XMage-1.4.62V1-src\Mage.Client\src\main\java\mage\client\deckeditor\DeckChooserDialog.java`
> y `DeckEditorPanel.java` en la rama `upgrade/official-1.4.63V2`). Ya está implementado, compilado
> y con smoke parcial de laboratorio: el diálogo abre en Mazos descargados, la búsqueda global y el
> botón Abrir devuelven el fichero al editor. Lee `Laboratorio\HANDOFF-2026-11-28-dialogo-mazos-v39.md`
> y `CHECKPOINT-2026-11-28-dialogo-mazos-v39.md`. Te toca: (1) smoke limpio con un mazo válido y
> prueba SAVE real en el laboratorio 17191, (2) si pasa, desplegar SOLO los 5 jars de cliente en
> `J:\MTG\Instalacion-XMage\xmage\mage-client\lib` con backup previo (nunca tocar el servidor 17171),
> (3) actualizar LEEME/CHECKPOINT, regenerar `parches\2026-11-28-dialogo-mazos-v39.patch` y hacer
> commit/push. No rehagas el diseño ni el build: respeta la regla de oro (LOAD siempre empieza en
> Descargados) y no despliegues subsets de jars del core.
