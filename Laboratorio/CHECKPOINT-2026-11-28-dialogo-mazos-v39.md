# CHECKPOINT 2026-11-28 — Diálogo **Abrir/Guardar mazo** moderno (v39)

Estado: **código completo, build OK y smoke de laboratorio parcialmente superado**.
**Despliegue oficial pendiente** (no se ha tocado `Instalacion-XMage`).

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

Comportamiento preservado (revisado en código):

- LOAD fija `currentDirectory` a `AiDeckLibrary.downloadedDeckRoot()` antes de abrir; si no existe
  usa `LAST_DECK_FOLDER`.
- `.dck` / `.dck_info` se filtran igual; SAVE mantiene `approveSelection()` con confirmación de
  sobrescritura y el nombre automático del mazo.
- Se mantiene `processAndShowImportErrors`, `ensureDeckName`, `refreshDeck`, la escritura de
  `LAST_DECK_FOLDER` y `setSelectedFile(null)` tras cargar.

## Verificación

- **Build**: `mvn -B -q -DskipTests -pl Mage.Client package` → BUILD SUCCESS.
  `mage-client-1.4.63.jar` SHA256 `6690718A0B9D893824E0E436BDF853DDB9E73EB81D602F1C554316E486F49E80`.
- **Tests**: baseline del 2026-11-28 16:48 (`test-client-deck-loader-ui.log`): 71 tests, 3 fallos
  preexistentes de `DownloadPicturesServiceTest` (refresh de GUI), ajenos a este cambio; no se tocó
  ninguna clase de ese test. No se reejecutó la suite tras el último retoque (solo UI).
- **Previews offscreen** (herramienta nueva `Laboratorio/tools/deckchooser-preview/`):
  - `capturas/20261128-deck-loader-ui-v3/20-preview-abrir-archivos.png`
  - `capturas/20261128-deck-loader-ui-v3/21-preview-abrir-escala-cliente.png` (escala real ×1,86)
  - `capturas/20261128-deck-loader-ui-v3/22-preview-busqueda-global.png`
  - `capturas/20261128-deck-loader-ui-v3/23-preview-guardar.png`
  - `capturas/20261128-deck-loader-ui-v3/24-preview-carpeta-vacia.png`
  - `25-preview-descargados.png`
- **Smoke real en laboratorio** (17191, cliente 1.4.63-V2 build 16:55):
  - El diálogo abre con título «Abrir mazo» **directamente en Mazos descargados** y el rail lo marca
    como activo: `capturas/.../26-lab-cliente-real-abrir-mazo.png`.
  - La búsqueda «atraxa» devuelve 25 resultados de todo el árbol con su carpeta de origen.
  - Seleccionar un resultado y pulsar «Abrir mazo» devuelve el mazo al editor (el diálogo se cierra
    y el editor procesa el fichero). El `.dck` concreto elegido devolvió errores de importación de
    su propio contenido (se conserva en `capturas/.../mazo-invalido-detectado-en-smoke.dck`), así que
    **queda pendiente un smoke limpio con un mazo válido y el flujo SAVE real**.
- **Lab**: `LAB-UI-1.4.62-V2` montado con el jar final (mismo SHA256). Servidor/cliente parados.

## Despliegue oficial

**No realizado**. Procedimiento listo en `HANDOFF-2026-11-28-dialogo-mazos-v39.md`:
copiar a `Instalacion-XMage\xmage\mage-client\lib` los 5 jars del cliente desde el build
(`mage`, `mage-client`, `mage-common`, `mage-sets`, `mage-deck-constructed`) con backup en
`backup-jars-1.4.63-<fecha>_v39-dialogo\cliente\`; el script `desplegar-oficial.ps1` **no cubre
el cliente**. Cerrar solo el cliente oficial antes de copiar.

## Rollback

- Código: revertir el commit de la rama `upgrade/official-1.4.63V2` (2 ficheros).
- Instalación: restaurar los jars del backup citado (aún no existe: no desplegado).
