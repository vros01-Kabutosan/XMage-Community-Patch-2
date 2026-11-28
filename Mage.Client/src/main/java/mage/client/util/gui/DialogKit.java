package mage.client.util.gui;

import mage.client.dialog.PreferencesDialog;
import mage.client.themes.ThemePalette;
import mage.client.util.GUISizeHelper;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JRootPane;
import javax.swing.KeyStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;

/**
 * v40: pequenas utilidades para que los dialogos nuevos/retocados compartan el mismo
 * lenguaje visual (superficie, tipografia, jerarquia de botones y teclado) sin
 * reescribir cada ventana ni tocar los dialogos que ya estan modernizados.
 */
public final class DialogKit {

    public enum Role {
        PRIMARY,
        SECONDARY,
        DANGER
    }

    public static ThemePalette palette() {
        return ThemePalette.of(PreferencesDialog.getCurrentTheme());
    }

    public static float scale() {
        float scale = GUISizeHelper.dialogGuiScale;
        return scale > 0.1f ? scale : 1f;
    }

    public static int px(int designPx) {
        return Math.max(1, Math.round(designPx * scale()));
    }

    public static Font font(float designSize, int style) {
        Font base = GUISizeHelper.dialogFont;
        if (base == null) {
            base = new Font("SansSerif", Font.PLAIN, 14);
        }
        return base.deriveFont(style, Math.max(10f, designSize * scale()));
    }

    /** Aplica fondo y texto del tema a un contenedor o dialogo. */
    public static void applySurface(JComponent component, boolean elevated) {
        ThemePalette palette = palette();
        component.setBackground(elevated ? palette.surfaceElevated : palette.surface);
        component.setForeground(palette.text);
    }

    public static Role roleOf(String text) {
        if (text == null) {
            return Role.SECONDARY;
        }
        String value = text.toLowerCase(java.util.Locale.ENGLISH);
        if (value.contains("si") || value.contains("sí") || value.contains("yes")
                || value.contains("ok") || value.contains("keep") || value.contains("aceptar")
                || value.contains("continuar") || value.contains("start")) {
            return Role.PRIMARY;
        }
        if (value.contains("salir") || value.contains("concede") || value.contains("abandonar")
                || value.contains("delete") || value.contains("borrar")) {
            return Role.DANGER;
        }
        return Role.SECONDARY;
    }

    public static void styleButton(JButton button, Role role) {
        ThemePalette palette = palette();
        button.setFont(font(13f, role == Role.PRIMARY ? Font.BOLD : Font.PLAIN));
        // v40: foco de teclado visible (accesibilidad) sin romper el estilo plano
        button.setFocusPainted(true);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        switch (role) {
            case PRIMARY:
                button.setBackground(palette.accent);
                button.setForeground(Color.WHITE);
                break;
            case DANGER:
                button.setBackground(palette.danger);
                button.setForeground(Color.WHITE);
                break;
            default:
                button.setBackground(palette.surfaceElevated);
                button.setForeground(palette.text);
                break;
        }
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(role == Role.SECONDARY ? palette.border : palette.borderSubtle),
                BorderFactory.createEmptyBorder(px(4), px(12), px(4), px(12))));
    }

    public static void styleByText(JButton button) {
        styleButton(button, roleOf(button.getText()));
    }

    /**
     * Enter = boton primario, Esc = boton secundario/cancelar. Si no hay primario,
     * Enter usa el primero disponible.
     */
    public static void installKeys(JRootPane rootPane, final JButton primary, final JButton secondary) {
        if (rootPane == null) {
            return;
        }
        if (primary != null) {
            rootPane.setDefaultButton(primary);
        }
        if (secondary != null) {
            ActionListener escape = new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    secondary.doClick();
                }
            };
            rootPane.registerKeyboardAction(escape, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                    JComponent.WHEN_IN_FOCUSED_WINDOW);
        }
    }

    private DialogKit() {
    }
}
