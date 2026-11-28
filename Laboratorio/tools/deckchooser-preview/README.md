# deckchooser-preview — preview offscreen del diálogo de mazos

Herramienta de desarrollo (no forma parte del cliente) para renderizar
`mage.client.deckeditor.DeckChooserDialog` a PNG **sin abrir el cliente XMage**.
Sirve para iterar el diseño de la ventana Abrir/Guardar mazo de forma rápida y reproducible.

## Compilar

```powershell
$src = 'J:\MTG\Laboratorio\XMage-1.4.62V1-src'
& 'C:\Program Files\BellSoft\LibericaJDK-17\bin\javac.exe' --release 8 `
    -cp "$src\Mage.Client\target\classes" `
    -d "J:\MTG\Laboratorio\tools\deckchooser-preview\classes" `
    "J:\MTG\Laboratorio\tools\deckchooser-preview\DeckChooserPreview.java"
```

## Ejecutar

```powershell
$java = 'J:\MTG\Instalacion-XMage\java\jre1.8.0_201\bin\java.exe'
$cp   = 'J:\MTG\Laboratorio\tools\deckchooser-preview\classes;J:\MTG\Laboratorio\XMage-1.4.62V1-src\Mage.Client\target\classes'
& $java -cp $cp mage.client.deckeditor.DeckChooserPreview open `
    'J:\MTG\Laboratorio\LAB-UI-1.4.62-V2\cliente\sample-decks\Descargados\Modern\2026-11-28' `
    'J:\MTG\Laboratorio\tools\deckchooser-preview\out.png' select
```

Argumentos: `[open|save] [carpeta] [salida.png] [select] [search=texto] [scale=1.86]`.

- `select`: selecciona la primera fila para ver el estado activo del botón primario.
- `search=texto`: rellena el buscador (búsqueda global dentro de Descargados).
- `scale=1.86`: simula la escala real del cliente (`GUISizeHelper.dialogGuiScale`).

## Prueba funcional sin ratón/teclado

`DeckChooserBehaviorTest.java` abre el diálogo real, pulsa sus componentes desde el EDT y valida
5 escenarios (abrir, guardar con `.dck`, nombre vacío, cancelar y búsqueda global). Se compila y
ejecuta igual que el preview:

```powershell
& 'C:\Program Files\BellSoft\LibericaJDK-17\bin\javac.exe' --release 8 `
    -cp "$src\Mage.Client\target\classes" -d "$classes" DeckChooserBehaviorTest.java
& $java -cp "$classes;$src\Mage.Client\target\classes" mage.client.deckeditor.DeckChooserBehaviorTest
```

Resultado esperado: `RESULT: OK (5 escenarios)`.

## Nota

El `.java` está en el paquete `mage.client.deckeditor` porque necesita acceso al diálogo
(package-private). El cliente real no depende de esta herramienta.
