package mage.client.deckeditor;

import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JList;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.filechooser.FileFilter;

/**
 * Offscreen preview for DeckChooserDialog: renders the dialog to a PNG so the layout can be
 * reviewed without launching the whole client. Not part of the shipped client.
 *
 * Usage: DeckChooserPreview [open|save] [folder] [out.png] [select]
 */
public final class DeckChooserPreview {

    public static void main(final String[] args) throws Exception {
        final boolean save = args.length > 0 && "save".equalsIgnoreCase(args[0]);
        final String folderArg = args.length > 1 ? args[1]
                : "J:/MTG/Laboratorio/LAB-UI-1.4.62-V2/cliente/sample-decks/Descargados/Modern";
        final File folder = new File(folderArg).isDirectory()
                ? new File(folderArg)
                : new File(folderArg).getParentFile();
        final File out = new File(args.length > 2 ? args[2] : "J:/MTG/Laboratorio/preview.png");
        final boolean select = args.length > 3 && "select".equalsIgnoreCase(args[3]);
        final String search = args.length > 4 && args[4].startsWith("search=") ? args[4].substring("search=".length()) : "";
        final float uiScale = args.length > 5 && args[5].startsWith("scale=")
                ? Float.parseFloat(args[5].substring("scale=".length())) : 0f;

        final JDialog[] holder = new JDialog[1];
        SwingUtilities.invokeAndWait(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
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
            chooser.setCurrentDirectory(folder);
            if (uiScale > 0f) {
                mage.client.util.GUISizeHelper.dialogGuiScale = uiScale;
                mage.client.util.GUISizeHelper.dialogFont =
                        new java.awt.Font("Arial", java.awt.Font.PLAIN, Math.round(14f * uiScale));
            }
            DeckChooserDialog dialog = new DeckChooserDialog(null, chooser, save,
                    downloadedRoot(folder), folder.getParentFile());
            holder[0] = dialog.getDialog();
            if (save) {
                chooser.setSelectedFile(new File(folder, "Mi mazo nuevo"));
            }
            holder[0].pack();
            holder[0].validate();
            if (!search.isEmpty()) {
                JTextField field = find(holder[0].getContentPane(), JTextField.class);
                if (field != null) {
                    field.setText(search);
                }
            }
        });

        // Let the chooser's directory model finish loading on the EDT.
        for (int i = 0; i < 40; i++) {
            Thread.sleep(30);
            SwingUtilities.invokeAndWait(() -> {
            });
        }

        SwingUtilities.invokeAndWait(() -> {
            JDialog dialog = holder[0];
            dialog.validate();
            if (select) {
                JList<?> list = find(dialog.getContentPane(), JList.class);
                if (list != null && list.getModel().getSize() > 0) {
                    list.setSelectedIndex(0);
                }
            }
            dialog.validate();
            Container content = dialog.getContentPane();
            BufferedImage image = new BufferedImage(content.getWidth(), content.getHeight(), BufferedImage.TYPE_INT_RGB);
            Graphics2D g = image.createGraphics();
            content.printAll(g);
            g.dispose();
            try {
                ImageIO.write(image, "png", out);
                System.out.println("preview: " + out.getAbsolutePath() + " (" + image.getWidth() + "x" + image.getHeight() + ")");
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
            dialog.dispose();
        });
        System.exit(0);
    }

    private static <T extends Component> T find(Component root, Class<T> type) {
        if (type.isInstance(root)) {
            return type.cast(root);
        }
        if (root instanceof Container) {
            for (Component child : ((Container) root).getComponents()) {
                T found = find(child, type);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static File downloadedRoot(File folder) {
        File cursor = folder;
        while (cursor != null) {
            if ("Descargados".equals(cursor.getName())) {
                return cursor;
            }
            cursor = cursor.getParentFile();
        }
        return folder.getParentFile() == null ? folder : folder.getParentFile();
    }
}
