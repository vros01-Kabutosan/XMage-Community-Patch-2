# HANDOFF 2026-11-29 — UI v41 pendientes (mareo/avatar/paneles)

**Punto exacto de continuación:** rama `ui/v40-f0-f1` de
`J:\MTG\Laboratorio\XMage-1.4.62V1-src`, últimos commits v41. Laboratorio montado
con `J:\MTG\Laboratorio\lanzar-lab-v41-smoke.ps1` y capturas con
`J:\MTG\Laboratorio\capturar-lab-v41.ps1` (ambos nuevos, reutilizables).

## Pendiente 1 — libraryLabel muestra "..."

Síntoma: en la fila mano|biblioteca del panel de jugador, el valor de biblioteca
se renderiza como "..." (capturas v41-lab-*). Las demás filas muestran números.
Hipótesis: `setTextForLabel(...)` en `PlayerPanelExt.java` (líneas ~235-262) o el
ancho de celda de `libraryLabel` (hoy `sizeMod(20)` en el bloque STRUCTURE)
elisionan el texto; comparar con `handLabel` (idéntico ancho y sí muestra número).
Probar: subir celda de `libraryLabel` a `sizeMod(24)` o inspeccionar el texto que
recibe con un breakpoint/log en `setTextForLabel`.

## Pendiente 2 — smoke-agent no pasa del mulligan

`smoke-agent.jar=create,hotkeys` crea la mesa vs IA y abre F1, pero el diálogo de
mulligan queda abierto (capturas a +100 s y +145 s). Sin partida avanzada no hay
evidencia visual del badge de mareo centrado. Opciones: añadir modo al agent que
pulse "Keep", o capturar manualmente una partida en el lab y verificar el badge
sobre una criatura recién jugada.

## Prompt listo para el siguiente worker

> Continúa la UI v41 de XMage en J:\MTG\Laboratorio\XMage-1.4.62V1-src (rama
> ui/v40-f0-f1). Lee CHECKPOINT-2026-11-29-ui-v41.md y este HANDOFF. Arregla el
> "..." de libraryLabel en PlayerPanelExt (STRUCTURE/setTextForLabel), compila con
> `C:/Users/vros0/apache-maven-3.9.6/bin/mvn.cmd -B -q -DskipTests -pl Mage.Client package`,
> copia el jar a LAB-UI-1.4.62-V2/cliente/lib/, relanza con
> `lanzar-lab-v41-smoke.ps1`, captura con `capturar-lab-v41.ps1` y verifica que la
> biblioteca muestre su número y que el badge de mareo aparezca centrado y
> translúcido sobre una criatura con mareo. Después despliega en oficial SOLO con
> aprobación de Kabutosan (backup previo en Instalacion-XMage\xmage\backup-jars-*).
