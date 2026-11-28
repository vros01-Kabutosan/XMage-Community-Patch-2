package mage.client.deckeditor;

import java.awt.Component;
import java.awt.Container;
import java.io.File;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.AbstractButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JList;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.filechooser.FileFilter;

/**
 * Prueba funcional del diálogo real (misma clase que usa el cliente) sin depender de entrada
 * de teclado/ratón: abre el diálogo modal, pulsa sus componentes desde el EDT y comprueba el
 * valor devuelto y el fichero seleccionado. No forma parte del cliente.
 *
 * Uso: java mage.client.deckeditor.DeckChooserBehaviorTest
 */
public final class DeckChooserBehaviorTest {

    private static int failures;

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        });

        File root = new File(System.getProperty("java.io.tmpdir"), "deckchooser-behavior-" + System.currentTimeMillis());
        File decks = new File(root, "Descargados");
        File saveDir = new File(root, "guardar");
        decks.mkdirs();
        saveDir.mkdirs();
        writeDeck(new File(decks, "a_first.dck"));
        writeDeck(new File(decks, "b_second.dck"));

        // 1) OPEN: seleccionar el primer mazo y pulsar "Abrir mazo".
        {
            JFileChooser chooser = chooser(decks);
            DeckChooserDialog dialog = new DeckChooserDialog(null, chooser, false, decks, null);
            schedule(dialog.getDialog(), () -> {
                JList<?> list = find(dialog.getDialog().getContentPane(), JList.class);
                check("open: lista visible", list != null && list.getModel().getSize() == 2);
                list.setSelectedIndex(0);
                click(dialog.getDialog(), "Abrir mazo");
            });
            int result = dialog.show();
            check("open: resultado APPROVE", result == JFileChooser.APPROVE_OPTION);
            check("open: fichero seleccionado", chooser.getSelectedFile() != null
                    && chooser.getSelectedFile().getName().equals("a_first.dck"));
        }

        // 2) SAVE: escribir nombre y pulsar "Guardar mazo"; debe anadir .dck.
        {
            JFileChooser chooser = chooser(saveDir);
            DeckChooserDialog dialog = new DeckChooserDialog(null, chooser, true, decks, null);
            schedule(dialog.getDialog(), () -> {
                JTextField name = null;
                for (JTextField field : findAll(dialog.getDialog().getContentPane(), JTextField.class)) {
                    if (field.isShowing()) {
                        name = field;
                    }
                }
                check("save: campo de nombre", name != null);
                if (name != null) {
                    name.setText("PRUEBA V39");
                }
                click(dialog.getDialog(), "Guardar mazo");
            });
            int result = dialog.show();
            check("save: resultado APPROVE", result == JFileChooser.APPROVE_OPTION);
            check("save: fichero .dck", chooser.getSelectedFile() != null
                    && chooser.getSelectedFile().getName().equals("PRUEBA V39.dck"));
            check("save: carpeta de guardado", chooser.getSelectedFile() != null
                    && chooser.getSelectedFile().getParentFile().getAbsolutePath().equals(saveDir.getAbsolutePath()));
        }

        // 3) SAVE sin nombre: el boton debe quedarse abierto y avisar (no devolver APPROVE).
        {
            JFileChooser chooser = chooser(saveDir);
            DeckChooserDialog dialog = new DeckChooserDialog(null, chooser, true, decks, null);
            schedule(dialog.getDialog(), () -> {
                for (JTextField field : findAll(dialog.getDialog().getContentPane(), JTextField.class)) {
                    if (field.isShowing()) {
                        field.setText("");
                    }
                }
                click(dialog.getDialog(), "Guardar mazo");
                // tras el aviso de nombre vacio, cancelar para cerrar
                click(dialog.getDialog(), "Cancelar");
            });
            int result = dialog.show();
            check("save vacio: resultado CANCEL", result == JFileChooser.CANCEL_OPTION);
        }

        // 4) OPEN cancelado.
        {
            JFileChooser chooser = chooser(decks);
            DeckChooserDialog dialog = new DeckChooserDialog(null, chooser, false, decks, null);
            schedule(dialog.getDialog(), () -> click(dialog.getDialog(), "Cancelar"));
            int result = dialog.show();
            check("open cancel: resultado CANCEL", result == JFileChooser.CANCEL_OPTION);
        }

        // 5) OPEN + busqueda global: la lista debe reducirse a los mazos que coinciden.
        {
            JFileChooser chooser = chooser(decks);
            DeckChooserDialog dialog = new DeckChooserDialog(null, chooser, false, decks, null);
            schedule(dialog.getDialog(), () -> {
                JTextField search = null;
                for (JTextField field : findAll(dialog.getDialog().getContentPane(), JTextField.class)) {
                    if (field.getToolTipText() != null && field.getToolTipText().contains("Filtrar")) {
                        search = field;
                    }
                }
                check("busqueda: campo", search != null);
                search.setText("second");
                JList<?> list = find(dialog.getDialog().getContentPane(), JList.class);
                check("busqueda: 1 resultado", list != null && list.getModel().getSize() == 1);
                click(dialog.getDialog(), "Cancelar");
            });
            dialog.show();
        }

        System.out.println(failures == 0 ? "RESULT: OK (5 escenarios)" : "RESULT: FALLOS=" + failures);
        deleteRecursively(root);
        System.exit(failures == 0 ? 0 : 1);
    }

    private static JFileChooser chooser(File dir) {
        JFileChooser chooser = new JFileChooser();
        chooser.setAcceptAllFileFilterUsed(false);
        chooser.addChoosableFileFilter(new FileFilter() {
            @Override
            public boolean accept(File f) {
                return f.isDirectory() || f.getName().toLowerCase().endsWith(".dck");
            }

            @Override
            public String getDescription() {
                return "XMage's deck files (*.dck)";
            }
        });
        chooser.addChoosableFileFilter(new FileFilter() {
            @Override
            public boolean accept(File f) {
                return f.isDirectory() || f.getName().toLowerCase().endsWith(".dck_info");
            }

            @Override
            public String getDescription() {
                return "XMage's deck files with info (*.dck_info)";
            }
        });
        chooser.setCurrentDirectory(dir);
        return chooser;
    }

    private static void writeDeck(File file) {
        try (FileWriter writer = new FileWriter(file)) {
            writer.write("1 [M10:1] Forest\n");
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    private static void schedule(JDialog dialog, Runnable action) {
        Timer timer = new Timer(700, e -> {
            try {
                action.run();
            } catch (RuntimeException ex) {
                ex.printStackTrace();
                failures++;
                dialog.dispose();
            }
        });
        timer.setRepeats(false);
        timer.start();
    }

    private static void click(JDialog dialog, String text) {
        for (AbstractButton button : findAll(dialog.getContentPane(), AbstractButton.class)) {
            if (text.equals(button.getText())) {
                button.doClick();
                return;
            }
        }
        check("boton '" + text + "'", false);
    }

    private static <T extends Component> T find(Component root, Class<T> type) {
        List<T> all = findAll(root, type);
        return all.isEmpty() ? null : all.get(0);
    }

    private static <T extends Component> List<T> findAll(Component root, Class<T> type) {
        List<T> found = new ArrayList<>();
        collect(root, type, found);
        return found;
    }

    private static <T extends Component> void collect(Component component, Class<T> type, List<T> found) {
        if (type.isInstance(component)) {
            found.add(type.cast(component));
        }
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                collect(child, type, found);
            }
        }
    }

    private static void check(String name, boolean ok) {
        System.out.println((ok ? "OK   " : "FAIL ") + name);
        if (!ok) {
            failures++;
        }
    }

    private static void deleteRecursively(File file) {
        File[] children = file.listFiles();
        if (children != null) {
            for (File child : children) {
                deleteRecursively(child);
            }
        }
        file.delete();
    }
}
