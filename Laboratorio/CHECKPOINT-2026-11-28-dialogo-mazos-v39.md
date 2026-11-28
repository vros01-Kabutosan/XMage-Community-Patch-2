# CHECKPOINT 2026-11-28 — Diálogo **Abrir/Guardar mazo** moderno (v39)

Estado: **código completo, build limpio OK, smoke de laboratorio OK, test funcional del diálogo OK
y DESPLEGADO en la instalación oficial (solo cliente, 2026-11-28 18:24)**.

## Motivación

Kabutosan pidió continuar el trabajo del diálogo LOAD del Deck Editor que dejó a medias otro
worker: «necesito que se vea moderna, bonita, minimalista y muy intuitiva», **sin romper** que
LOAD abra siempre en `sample-decks\Descargados`.

La versión anterior (v1/v2) solo añadía un accesorio lateral al `JFileChooser` de Metal, que
seguía mostrando la interfaz anticuada por dentro (toolbar, combo «Buscar en», lista diminuta).

## Solución (v39)

Se sustituye la **interface** del `JFileChooser` por un navegador de mazos propio, pero el
`JFileChooser` sigue siendo el motor: conserva `currentDirectory`, los filtros `.dck`/`.dck_info`
y la confirmación de sobrescritura de `SAVE_DIALOG`. Solo cambian las vistas.

Ficheros:

| Fichero | Cambio |
|---|---|
| `Mage.Client/src/main/java/mage/client/deckeditor/DeckChooserDialog.java` | **nuevo**, 1.589 líneas. Diálogo modal con cabecera, rail de ubicaciones, migas de pan, lista de mazos con iconos vectoriales, búsqueda global, filtro de extensión y pie con una única acción primaria. |
| `Mage.Client/src/main/java/mage/client/deckeditor/DeckEditorPanel.java` | LOAD y SAVE usan el nuevo diálogo; se elimina el accesorio de la v2. La regla Descargados y el resto de la lógica quedan intactos. |

Características:

- **Cabecera**: kicker «BIBLIOTECA DE MAZOS», título y subtítulo contextual (LOAD/SAVE).
- **Rail izquierdo**: Descargados + Modern/Pioneer/Standard (solo si existen), Mis mazos,
  Última carpeta y Este equipo, con hover y marcador de ubicación activa.
- **Migas de pan** relativas a Descargados/Inicio, con colapso `...` y botones Atrás/Subir/Actualizar.
- **Lista**: filas de 38 px con iconos de carpeta/mazo dibujados a mano, selección tipo píldora,
  hover, nombre con elisión central y metadatos (tamaño + fecha) o carpeta de origen en búsqueda.
- **Búsqueda global**: a partir de 2 letras busca recursivamente en todo `Descargados` (hasta 800
  resultados) y muestra `Modern / 2026-08-19` como contexto; con 0-1 letras filtra solo la carpeta actual.
- **Filtro**: desplegable plano con «Mazos .dck» / «Mazos .dck_info» (los filtros reales del chooser).
- **Pie**: acción primaria grande + Cancelar fantasma + pistas de teclado.
- **Teclado**: Enter abre/guarda, Esc cancela, Backspace sube un nivel, flechas navegan la lista.
- **Escalado de tema**: usa `GUISizeHelper.dialogGuiScale` y `GUISizeHelper.dialogFont`, así que
  respeta el tamaño de fuente de diálogo de las preferencias (en el laboratorio: 26 → escala ×1,86).
  Paleta derivada de `UIManager` (claro/oscuro); el diálogo se centra y se recorta a la pantalla.
- **Carpeta vacía**: estado vacío con explicación y atajo a Mazos descargados.
- **Scrollbar** plana y fina pintada a mano.

Comportamiento preservado (revisado en código y probado):

- LOAD fija `currentDirectory` a `AiDeckLibrary.downloadedDeckRoot()` antes de abrir; si no existe
  usa `LAST_DECK_FOLDER`.
- `.dck` / `.dck_info` se filtran igual; SAVE mantiene `approveSelection()` con confirmación de
  sobrescritura y el nombre automático del mazo.
- Se mantiene `processAndShowImportErrors`, `ensureDeckName`, `refreshDeck`, la escritura de
  `LAST_DECK_FOLDER` y `setSelectedFile(null)` tras cargar.

## Verificación

- **Build LIMPIO** del reactor: `mvn -B -DskipTests clean package` → BUILD SUCCESS
  (`Laboratorio\build-v39-clean-final.log`, 2026-11-28 18:22).
  `mage-client-1.4.63.jar` SHA256 `53975E6CD4DA3E55888ADF3EB96EB1D20E0B7907F70905EFEE144BEF05383C32`.
  El jar limpio **no** contiene clases obsoletas de builds incrementales (se comprobó que
  `DeckChooserDialog$GlyphIcon.class` ya no está).
- **Test funcional programático del diálogo real** (`tools\deckchooser-preview\DeckChooserBehaviorTest.java`,
  sin depender de ratón/teclado): 5 escenarios OK → abrir devuelve APPROVE con el `.dck` elegido;
  guardar añade `.dck` en la carpeta actual y devuelve APPROVE; nombre vacío no cierra y avisa;
  cancelar devuelve CANCEL; la búsqueda global reduce la lista al mazo que coincide.
- **Tests baseline** del módulo: 71 tests, 3 fallos preexistentes de `DownloadPicturesServiceTest`
  (GUI refresh), ajenos a este cambio.
- **Previews offscreen** en `capturas\20261128-deck-loader-ui-v3\`: `20-…25-` (incluida la escala real
  ×1,86), generadas con `Laboratorio\tools\deckchooser-preview\DeckChooserPreview.java`.
- **Smoke real en laboratorio** (17191): el diálogo abre en «Mazos descargados» con el rail activo,
  la búsqueda global devuelve resultados con su carpeta y «Abrir mazo» entrega el fichero al editor
  (captura `26-lab-cliente-real-abrir-mazo.png`). El `.dck` concreto elegido arrastraba errores de
  import de su propio contenido; el flujo SAVE se validó con el test funcional anterior.
- **Instalación oficial**: cliente arrancado con el jar v39 (título `1.4.63-V2`), sin errores de
  carga de clases. El servidor 17171 estaba parado, así que no se pudo probar el LOAD dentro de la
  instalación en vivo en esta sesión.

## Despliegue oficial (cliente)

- 2026-11-28 18:24, **sin servidor 17171 escuchando y sin cliente oficial abierto**.
- Backup: `Instalacion-XMage\xmage\backup-jars-1.4.63-20261128-181857_v39-dialogo\cliente\` (5 jars).
- Copiados 5 jars desde el build limpio a `Instalacion-XMage\xmage\mage-client\lib`:
  `mage-client`, `mage`, `mage-common`, `mage-sets`, `mage-deck-constructed`.
- Verificado que los 5 instalados son **idénticos** a los del build (SHA256).
- El servidor oficial (`mage-server`) **no se tocó**; no era necesario (cambio solo de cliente).
- Log del despliegue: `LAB-UI-1.4.62-V2\capturas\20261128-deck-loader-ui-v3\deploy-oficial-v39.log`.

## Pendiente

- Nada bloqueante. Opcional cuando el servidor 17171 esté arriba: abrir Deck Editor → LOAD en la
  instalación oficial y comprobar en vivo el diálogo y un SAVE (el resto ya está probado).

## Rollback

- Instalación: copiar de vuelta el contenido de
  `Instalacion-XMage\xmage\backup-jars-1.4.63-20261128-181857_v39-dialogo\cliente\` a
  `Instalacion-XMage\xmage\mage-client\lib\`.
- Código: revertir el commit `f7f95fc35b` de la rama `upgrade/official-1.4.63V2` (2 ficheros).

## Refinamiento v39b (2026-11-28 18:50, DESPLEGADO)

Tras probar la v39 en la instalación oficial, Kabutosan pidió: quitar el texto amarillo que
aparecía al pasar por encima de un mazo, centrar las letras y afinar la ventana.

Cambios (mismo fichero `DeckChooserDialog.java`, commit `118b163f48`):

- **Eliminado el tooltip nativo del listado**: devolvía la ruta absoluta del `.dck` y XMage lo
  pintaba con su tooltip amarillo. Ya no hay tooltip al pasar sobre un mazo.
- **Cabecera centrada**: kicker, título y subtítulo centrados; el ancho HTML del subtítulo se
  calcula escalado con `GUISizeHelper` para que no parta mal con fuentes grandes.
- **Pie reestructurado**: bloque de filtro/estado a la izquierda, ayuda de teclado centrada y
  botones a la derecha, todo verticalmente centrado.
- **Buscador redondeado** con anillo de foco (campo transparente y marco pintado por el contenedor).
- **Barra de scroll más visible** (pulgar más oscuro).
- Sin cambios de comportamiento: mismos filtros, regla Descargados, SAVE y búsqueda global.

Verificación:

- Previews offscreen a escala real ×1,86 en `capturas\20261128-deck-loader-ui-v3\` (v39b).
- `DeckChooserBehaviorTest`: 5/5 escenarios OK sobre el código v39b.
- Build limpio del reactor (`build-v39b-clean.log`, BUILD SUCCESS);
  `mage-client-1.4.63.jar` SHA256 `6ED6D74EB21FBE8BEE2ABFFD362222E03103541CE570C977C120B83F48FD1BD4`.
- Lab montado con ese jar. El smoke de clic real de esta iteración no se pudo completar porque la
  ventana del laboratorio quedaba minimizada/solapada con el cliente oficial que Kabutosan estaba
  usando; se validó con previews a escala real + test funcional (la integración real ya se validó
  en v39).
- Para desplegar se cerró únicamente el cliente oficial (el servidor 17171 siguió arriba y sin
  tocar) y se relanzó después; el cliente conecta como Kabutosan a 17171.

Despliegue v39b:

- Backup: `Instalacion-XMage\xmage\backup-jars-1.4.63-20261128-185039_v39b-dialogo\cliente\` (5 jars).
- Copiados los 5 jars del build limpio a `mage-client\lib` y verificados **idénticos** al build.
- Log: `capturas\20261128-deck-loader-ui-v3\deploy-oficial-v39.log`.
## Ajuste v39c (2026-11-28 19:01, DESPLEGADO): selector centrado con sus letras

Kabutosan pidió que el resaltado gris del selector de ubicaciones (y el selector de filtro) quedara
centrado con sus letras.

Cambios (commit `49a82f446c`):

- Rail de ubicaciones: ítems centrados horizontalmente, etiquetas de sección centradas y píldora
  activa simétrica; se retira la barra azul asimétrica de la izquierda (el estado activo se ve por
  la píldora accent-soft y la negrita).
- Selector de filtro «Mazos .dck»: texto centrado con el chevron a la derecha.
- Sin cambios de lógica ni comportamiento.

Verificación:

- Preview offscreen a escala real ×1,86 (`preview-centered.png`).
- `DeckChooserBehaviorTest`: 5/5 OK.
- Build limpio (`build-v39c-clean.log`, BUILD SUCCESS); `mage-client` SHA256
  `3A3893CE026609A39164B04232205E5DFFBB195B26A55D9A8B92CFB590348A15`.
- Lab montado con ese jar.

Despliegue v39c:

- Backup: `Instalacion-XMage\xmage\backup-jars-1.4.63-20261128-190129_v39c-dialogo\cliente\` (5 jars).
- 5 jars del build limpio copiados a `mage-client\lib` y verificados idénticos.
- Servidor 17171 intacto; cliente oficial relanzado y conectado como Kabutosan.