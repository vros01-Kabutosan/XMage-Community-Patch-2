# HANDOFF 2026-11-28 — diálogo Abrir/Guardar mazo (v39 / DeckChooserDialog)

**Tarea:** modernizar la ventana LOAD/SAVE del Deck Editor (bonita, minimalista, intuitiva) sin
romper que LOAD abra en `Descargados` ni el resto del flujo de mazos.
**Estado:** **DESPLEGADO** en la instalación oficial (solo cliente) el 2026-11-28 18:24.
**Worker anterior:** DSH (continuación del trabajo de EvoX, que lo dejó a medias por cuota).
**Fecha:** 2026-11-28 18:30 (Europe/Madrid).

## Contexto mínimo

Kabutosan pidió seguir mejorando la ventana «Abrir mazo» del editor de decks. La v1/v2 dejada por
EvoX solo añadía un accesorio lateral al `JFileChooser` de Metal y seguía viéndose anticuada. En
esta v39 se sustituye la interface por un navegador propio (`DeckChooserDialog`) manteniendo el
`JFileChooser` como motor (filtros, `currentDirectory`, confirmación de sobrescritura).

## Hecho y verificado (con evidencia)

- Código en la rama `upgrade/official-1.4.63V2`, commit `f7f95fc35b` (pusheado a
  `vros01-Kabutosan/XMage-Community-Patch-2`), 2 ficheros:
  `DeckChooserDialog.java` (nuevo) y `DeckEditorPanel.java` (integración LOAD/SAVE).
- **Build limpio** del reactor (`mvn -B -DskipTests clean package`, BUILD SUCCESS):
  - `mage-client-1.4.63.jar` SHA256 `53975E6CD4DA3E55888ADF3EB96EB1D20E0B7907F70905EFEE144BEF05383C32`
  - Log: `Laboratorio\build-v39-clean-final.log`.
  - Comprobado que el jar limpio no arrastra clases obsoletas (sin `GlyphIcon.class`).
- **Test funcional programático** del diálogo real
  (`Laboratorio\tools\deckchooser-preview\DeckChooserBehaviorTest.java`): 5 escenarios OK
  (abrir con APPROVE y fichero correcto, guardar añadiendo `.dck` en la carpeta actual, nombre
  vacío bloqueado, cancelar, búsqueda global). No depende de ratón/teclado.
- **Tests baseline** del módulo: 71 tests, 3 fallos preexistentes de `DownloadPicturesServiceTest`.
- **Smoke de laboratorio** (17191): abre en «Mazos descargados», rail activo, búsqueda global
  funcional y «Abrir mazo» entrega el fichero al editor. Capturas en
  `LAB-UI-1.4.62-V2\capturas\20261128-deck-loader-ui-v3\` (`20-…26-`).
- **Despliegue oficial**: backup `backup-jars-1.4.63-20261128-181857_v39-dialogo\cliente\`, 5 jars
  copiados a `mage-client\lib` y verificados idénticos al build. El cliente oficial arrancó con la
  v39 (título `1.4.63-V2`); el servidor 17171 estaba parado y no se tocó.
  Log: `capturas\20261128-deck-loader-ui-v3\deploy-oficial-v39.log`.
- **Lab** re-montado con el jar limpio (mismo SHA256 que el instalado). Servidor/cliente parados.

## Punto exacto de continuación

No hay trabajo pendiente bloqueante. Si se quiere una comprobación final en vivo con el servidor
arriba:

1. Arrancar el servidor oficial como siempre (`Instalacion-XMage\xmage\mage-server\startServer.bat`).
2. Abrir el cliente oficial (`mage-client\startClient-1.4.63.bat`).
3. Deck Editor → LOAD: comprobar que arranca en «Mazos descargados», buscar un mazo y abrirlo;
   después SAVE para ver la confirmación de sobrescritura.

Si hiciera falta reconstruir y redesplegar:

```powershell
cd J:\MTG\Laboratorio\XMage-1.4.62V1-src
mvn -B -DskipTests clean package          # build limpio (obligatorio antes de desplegar)
# backup + copia de los 5 jars de cliente:
$inst='J:\MTG\Instalacion-XMage\xmage'; $stamp=Get-Date -Format 'yyyyMMdd-HHmmss'
$bak="$inst\backup-jars-1.4.63-${stamp}_v39-dialogo\cliente"; New-Item -ItemType Directory -Force $bak | Out-Null
Copy-Item "$inst\mage-client\lib\mage-*.jar" $bak -Force
$src='J:\MTG\Laboratorio\XMage-1.4.62V1-src'
Copy-Item "$src\Mage.Client\target\mage-client-1.4.63.jar","$src\Mage\target\mage-1.4.63.jar","$src\Mage.Common\target\mage-common-1.4.63.jar","$src\Mage.Sets\target\mage-sets-1.4.63.jar","$src\Mage.Server.Plugins\Mage.Deck.Constructed\target\mage-deck-constructed-1.4.63.jar" "$inst\mage-client\lib\" -Force
```

## Riesgos / prohibido

- **No tocar el servidor oficial 17171 ni su base de datos**; este cambio es solo de cliente.
- No desplegar un subset de jars rehechos del core: el cliente se despliega con los 5 jars juntos.
- El diálogo usa `GUISizeHelper.dialogGuiScale`/`dialogFont`; se reescala al abrirse (no en caliente).
- `DeckChooserDialog` es package-private y solo lo usa `DeckEditorPanel`.

## Rollback

- Instalación: copiar de vuelta `backup-jars-1.4.63-20261128-181857_v39-dialogo\cliente\*` a
  `Instalacion-XMage\xmage\mage-client\lib\`.
- Código: `git revert f7f95fc35b` en `upgrade/official-1.4.63V2`.

## Artefactos

- Parche: `Laboratorio\parches\2026-11-28-dialogo-mazos-v39.patch`
- Jar: `Laboratorio\XMage-1.4.62V1-src\Mage.Client\target\mage-client-1.4.63.jar`
  SHA256: `53975E6CD4DA3E55888ADF3EB96EB1D20E0B7907F70905EFEE144BEF05383C32`
- Fuente: `Mage.Client\src\main\java\mage\client\deckeditor\DeckChooserDialog.java` y
  `DeckEditorPanel.java` (rama `upgrade/official-1.4.63V2`).
- Evidencia: `LAB-UI-1.4.62-V2\capturas\20261128-deck-loader-ui-v3\` (previews, captura real del
  diálogo, `deploy-oficial-v39.log`).
- Herramientas: `Laboratorio\tools\deckchooser-preview\` (`DeckChooserPreview.java` para renderizar
  el diálogo a PNG y `DeckChooserBehaviorTest.java` para probar la lógica sin ratón/teclado).

## Prompt listo para el siguiente worker

> La v39 del diálogo Abrir/Guardar mazo del Deck Editor XMage ya está implementada, probada y
> desplegada en la instalación oficial (cliente), commit `f7f95fc35b` en
> `upgrade/official-1.4.63V2`, backup en `Instalacion-XMage\xmage\backup-jars-1.4.63-20261128-181857_v39-dialogo\cliente\`.
> Lee `Laboratorio\HANDOFF-2026-11-28-dialogo-mazos-v39.md` y
> `CHECKPOINT-2026-11-28-dialogo-mazos-v39.md`. Si aparece cualquier problema, el rollback es
> restaurar ese backup; si hay que reconstruir, hacer `mvn clean package` y redesplegar los 5 jars
> de cliente juntos. La regla de oro sigue siendo que LOAD empieza en Descargados. No hace falta
> rehacer el diseño.

## Actualización v39b (2026-11-28 18:52) — DESPLEGADA

- Commit de código v39b: **`118b163f48`** en `upgrade/official-1.4.63V2` (pusheado).
- Cambios: sin tooltip amarillo en la lista, cabecera/pie centrados, buscador redondeado y
  scrollbar más visible (sin cambios de lógica; `DeckChooserBehaviorTest` 5/5 OK).
- Build limpio (`build-v39b-clean.log`): `mage-client` SHA256 `6ED6D74E...1BD4`.
- Backup oficial: `backup-jars-1.4.63-20261128-185039_v39b-dialogo\cliente\`; 5 jars verificados
  idénticos al build; servidor 17171 intacto; cliente oficial relanzado y conectado.
- Pendiente opcional: repetir el smoke de clic real en el laboratorio (en esta sesión no se pudo
  completar por solapamiento de ventanas con el cliente oficial en uso) y, si se quiere, el LOAD
  en vivo dentro de la instalación oficial.
## Actualización v39c (2026-11-28 19:02) — DESPLEGADA

- Commit de código v39c: **`49a82f446c`** en `upgrade/official-1.4.63V2` (pusheado).
- Cambios: rail de ubicaciones y selector de filtro centrados con sus letras; sin cambios de lógica.
- Build limpio (`build-v39c-clean.log`): `mage-client` SHA256 `3A3893CE...8A15`.
- Backup oficial: `backup-jars-1.4.63-20261128-190129_v39c-dialogo\cliente\`; 5 jars verificados
  idénticos; servidor 17171 intacto; cliente oficial relanzado y conectado como Kabutosan.