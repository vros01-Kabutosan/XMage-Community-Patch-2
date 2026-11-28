package mage.client.game;

import mage.client.dialog.MageDialog;
import mage.client.dialog.PreferencesDialog;
import mage.client.themes.ThemePalette;
import mage.client.util.GUISizeHelper;
import mage.client.util.gui.DialogKit;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;

/**
 * v40: overlay de atajos de teclado (F1). Lee el texto real de las teclas
 * reasignables y muestra una chuleta rapida sin salir de la partida.
 */
public class HotkeysOverlay extends MageDialog {

    public HotkeysOverlay() {
        setTitle("Atajos de teclado");
        setModal(false);
        setResizable(false);

        ThemePalette palette = ThemePalette.of(PreferencesDialog.getCurrentTheme());
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(palette.surface);
        content.setBorder(BorderFactory.createEmptyBorder(
                DialogKit.px(14), DialogKit.px(18), DialogKit.px(14), DialogKit.px(18)));

        JLabel title = new JLabel("Atajos de teclado");
        title.setFont(GUISizeHelper.dialogFont.deriveFont(Font.BOLD, Math.max(16f, 18f * GUISizeHelper.dialogGuiScale)));
        title.setForeground(palette.text);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(title);
        content.add(Box.createVerticalStrut(DialogKit.px(10)));

        addRow(content, "F1", "Mostrar esta ayuda");
        addRow(content, "F2", "Confirmar / pasar prioridad");
        addRow(content, "F3", "Cancelar todos los saltos");
        addRow(content, key("controlNextTurn"), "Pasar hasta tu proximo turno");
        addRow(content, key("controlEndStep"), "Pasar hasta el final del turno");
        addRow(content, key("controlMainStep"), "Pasar hasta la proxima fase principal");
        addRow(content, key("controlYourTurn"), "Pasar hasta tu proximo turno");
        addRow(content, key("controlSkipStack"), "Resolver la pila");
        addRow(content, key("controlPriorEnd"), "Saltar hasta el paso previo a tu turno");
        addRow(content, key("controlCancelSkip"), "Cancelar saltos");
        addRow(content, "F8", "Grabar macro");
        addRow(content, "F12", "Ir al chat");
        addRow(content, "Alt+E", "Agrandar carta");
        addRow(content, "Alt+1", "Usar la primera habilidad de mana");
        addRow(content, "Shift+clic", "Mantener prioridad");
        addRow(content, "Clic derecho", "Barra de fases clasica / moderna");

        JButton close = new JButton("Cerrar");
        DialogKit.styleButton(close, DialogKit.Role.PRIMARY);
        close.setAlignmentX(Component.LEFT_ALIGNMENT);
        close.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                hideOverlay();
            }
        });
        content.add(Box.createVerticalStrut(DialogKit.px(12)));
        content.add(close);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(content, BorderLayout.CENTER);
        pack();

        registerKeyboardAction(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                hideOverlay();
            }
        }, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        registerKeyboardAction(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                hideOverlay();
            }
        }, KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private void addRow(JPanel content, String key, String action) {
        ThemePalette palette = ThemePalette.of(PreferencesDialog.getCurrentTheme());
        JPanel row = new JPanel(new BorderLayout(DialogKit.px(12), 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, (int) (24 * GUISizeHelper.dialogGuiScale)));
        JLabel keyLabel = new JLabel(key);
        keyLabel.setFont(GUISizeHelper.dialogFont.deriveFont(Font.BOLD));
        keyLabel.setForeground(palette.accent);
        keyLabel.setPreferredSize(new Dimension(DialogKit.px(90), DialogKit.px(20)));
        JLabel actionLabel = new JLabel(action);
        actionLabel.setFont(GUISizeHelper.dialogFont);
        actionLabel.setForeground(palette.text);
        row.add(keyLabel, BorderLayout.WEST);
        row.add(actionLabel, BorderLayout.CENTER);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(row);
        content.add(Box.createVerticalStrut(DialogKit.px(2)));
    }

    private static String key(String actionName) {
        try {
            String text = PreferencesDialog.getCachedKeyText(actionName);
            return text == null || text.isEmpty() ? "?" : text;
        } catch (Throwable ignore) {
            return "?";
        }
    }

    public void showOverlay() {
        if (!this.isVisible()) {
            this.setVisible(true);
        }
        this.toFront();
    }

    public void hideOverlay() {
        this.setVisible(false);
    }
}
