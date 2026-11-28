package mage.client.deckeditor;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.Deque;
import java.util.List;
import java.util.Locale;

import mage.client.util.GUISizeHelper;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JRootPane;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.WindowConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.filechooser.FileFilter;

/**
 * Modern deck picker for the deck editor.
 * <p>
 * The dialog draws its own chrome (header, location rail, breadcrumb, deck list and a single
 * primary action) instead of showing the dated {@link JFileChooser} UI, but the chooser is
 * still the engine: it owns the current directory, the .dck/.dck_info filters and the save
 * overwrite confirmation. Opening therefore keeps the golden rule: LOAD always starts in the
 * "Descargados" folder, and the loaded file is resolved exactly as before. Only the visuals
 * are new.
 */
final class DeckChooserDialog {

    private static final Color LIGHT_ACCENT = new Color(0x3B63E8);
    private static final Color DARK_ACCENT = new Color(0x7C9BFF);

    private final JFileChooser chooser;
    private final boolean saveMode;
    private final File downloadedRoot;
    private final File lastFolder;

    private final JDialog dialog;
    private final Deque<File> history = new ArrayDeque<>();
    private final DefaultListModel<File> listModel = new DefaultListModel<>();
    private final JList<File> fileList = new JList<>(listModel);
    private final JPanel breadcrumbs = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
    private final JPanel contentCards = new JPanel(new CardLayout());
    private final JLabel statusLabel = new JLabel();
    private final JTextField searchField = new PlaceholderField("Filtrar mazos");
    private final JTextField nameField = new JTextField();
    private final JLabel emptyTitle = new JLabel();
    private final JLabel emptyHint = new JLabel();
    private final JButton emptyAction = new JButton();
    private final List<LocationButton> locationButtons = new ArrayList<>();

    private JButton backButton;
    private JButton upButton;
    private JButton refreshButton;
    private JButton approveButton;
    private JButton cancelButton;
    private FilterButton filterButton;

    private File currentDir;
    private File searchBase;
    private int hoverIndex = -1;
    private int result = JFileChooser.ERROR_OPTION;
    private boolean closing;

    private final Color panelBg;
    private final Color surface;
    private final Color railBg;
    private final Color text;
    private final Color muted;
    private final Color faint;
    private final Color accent;
    private final Color accentSoft;
    private final Color onAccent;
    private final Color separator;
    private final Color hover;
    private final Color danger;
    private final float scale;
    private final Font baseFont;

    DeckChooserDialog(Component parent, JFileChooser chooser, boolean saveMode,
                      File downloadedRoot, File lastFolder) {
        this.chooser = chooser;
        this.saveMode = saveMode;
        this.downloadedRoot = downloadedRoot;
        this.lastFolder = resolveFolder(lastFolder);

        float guiFactor = GUISizeHelper.dialogGuiScale;
        Font guiFont = GUISizeHelper.dialogFont;
        if (guiFactor <= 0.01f || guiFont == null) {
            guiFactor = 1f;
            guiFont = new Font("Dialog", Font.PLAIN, 14);
        }
        this.scale = guiFactor;
        this.baseFont = guiFont;

        this.chooser.setDialogType(saveMode ? JFileChooser.SAVE_DIALOG : JFileChooser.OPEN_DIALOG);
        this.chooser.setAcceptAllFileFilterUsed(false);
        this.chooser.setMultiSelectionEnabled(false);
        this.chooser.setControlButtonsAreShown(false);

        this.panelBg = color("Panel.background", new Color(0xF1F2F4));
        boolean dark = luminance(panelBg) < 0.45f;
        this.surface = dark ? lighten(panelBg, 0.06f) : Color.WHITE;
        this.railBg = dark ? panelBg : mix(panelBg, Color.WHITE, 0.65f);
        this.text = color("Label.foreground", dark ? new Color(0xE9EBF1) : new Color(0x20232B));
        this.muted = mix(text, railBg, dark ? 0.40f : 0.50f);
        this.faint = mix(text, railBg, dark ? 0.62f : 0.70f);
        this.accent = dark ? DARK_ACCENT : LIGHT_ACCENT;
        this.accentSoft = mix(accent, railBg, dark ? 0.80f : 0.88f);
        this.onAccent = luminance(accent) > 0.55f ? new Color(0x10131A) : Color.WHITE;
        this.separator = mix(text, panelBg, 0.85f);
        this.hover = mix(text, surface, 0.93f);
        this.danger = dark ? new Color(0xFF7A7A) : new Color(0xC0392B);

        Window owner = parent instanceof Window
                ? (Window) parent
                : (parent == null ? null : SwingUtilities.getWindowAncestor(parent));
        this.dialog = new JDialog(owner, saveMode ? "Guardar mazo" : "Abrir mazo", Dialog.ModalityType.APPLICATION_MODAL);

        this.currentDir = initialDirectory(chooser, downloadedRoot, lastFolder);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(panelBg);
        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildBody(), BorderLayout.CENTER);
        root.add(buildFooter(), BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cancel();
            }
        });

        installKeys();
        setCurrentDirectory(currentDir, false);
        if (saveMode) {
            File selected = chooser.getSelectedFile();
            nameField.setText(selected == null ? "" : selected.getName());
        }

        java.awt.Rectangle screen = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        dialog.setMinimumSize(new Dimension(Math.min(px(880), screen.width), Math.min(px(600), screen.height)));
        dialog.pack();
        dialog.setSize(Math.min(px(1040), screen.width), Math.min(px(690), screen.height));
        dialog.setLocationRelativeTo(owner);

        // The dialog can be larger than the deck editor window; keep it inside the visible area.
        int x = Math.max(screen.x, Math.min(dialog.getX(), screen.x + screen.width - dialog.getWidth()));
        int y = Math.max(screen.y, Math.min(dialog.getY(), screen.y + screen.height - dialog.getHeight()));
        dialog.setLocation(x, y);
    }

    /** Shows the dialog and returns {@link JFileChooser#APPROVE_OPTION} or {@code CANCEL_OPTION}. */
    int show() {
        result = JFileChooser.ERROR_OPTION;
        closing = false;
        SwingUtilities.invokeLater(() -> {
            if (saveMode) {
                nameField.requestFocusInWindow();
                nameField.selectAll();
            } else {
                searchField.requestFocusInWindow();
            }
        });
        dialog.setVisible(true);
        dialog.dispose();
        return result;
    }

    /** Exposed for offscreen previews and tests. */
    JDialog getDialog() {
        return dialog;
    }

    // ---------------------------------------------------------------- chrome

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(panelBg);
        header.setBorder(BorderFactory.createEmptyBorder(px(18), px(26), px(10), px(26)));

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));

        JLabel kicker = label("BIBLIOTECA DE MAZOS", Font.BOLD, 10.5f, muted);
        kicker.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel heading = label(saveMode ? "Guardar un mazo" : "Abrir un mazo", Font.BOLD, 22f, text);
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);
        String subtitleText = saveMode
                ? "Ponle nombre, elige la carpeta y se guardará como archivo .dck."
                : "Elige un mazo .dck de tu biblioteca. Siempre empieza en Mazos descargados.";
        JLabel subtitle = new JLabel(String.format(java.util.Locale.ROOT,
                "<html><div style='width:%dpx;text-align:center'>%s</div></html>",
                px(760), subtitleText));
        subtitle.setFont(font(Font.PLAIN, 12f));
        subtitle.setForeground(muted);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        titles.add(kicker);
        titles.add(Box.createVerticalStrut(px(7)));
        titles.add(heading);
        titles.add(Box.createVerticalStrut(px(6)));
        titles.add(subtitle);
        header.add(titles, BorderLayout.CENTER);
        return header;
    }

    private JPanel buildBody() {
        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.add(buildRail(), BorderLayout.WEST);
        body.add(buildMain(), BorderLayout.CENTER);
        return body;
    }

    private JPanel buildRail() {
        JPanel rail = new JPanel();
        rail.setBackground(railBg);
        rail.setLayout(new BoxLayout(rail, BoxLayout.Y_AXIS));
        rail.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, separator),
                BorderFactory.createEmptyBorder(px(14), px(14), px(14), px(14))));
        rail.setPreferredSize(new Dimension(px(224), 0));

        rail.add(section("UBICACIONES"));
        addLocation(rail, "Mazos descargados", "Carpeta Descargados de la biblioteca XMage", downloadedRoot);
        for (String format : new String[]{"Modern", "Pioneer", "Standard"}) {
            File folder = downloadedRoot == null ? null : new File(downloadedRoot, format);
            if (folder != null && folder.isDirectory()) {
                addLocation(rail, format, "Mazos de " + format + " descargados", folder);
            }
        }

        File userDecks = new File(System.getProperty("user.home", "."), "mage" + File.separator + "decks");
        File recent = sameFolder(lastFolder, downloadedRoot) ? null : lastFolder;
        boolean hasOtherSites = userDecks.isDirectory() || (recent != null && recent.isDirectory());
        File[] roots = File.listRoots();
        if (hasOtherSites || (roots != null && roots.length > 0)) {
            rail.add(Box.createVerticalStrut(px(16)));
            rail.add(section("OTROS SITIOS"));
        }
        if (userDecks.isDirectory()) {
            addLocation(rail, "Mis mazos", "Tus mazos guardados (" + userDecks.getAbsolutePath() + ")", userDecks);
        }
        if (recent != null && recent.isDirectory()) {
            addLocation(rail, "Última carpeta", recent.getAbsolutePath(), recent);
        }
        if (roots != null && roots.length > 0) {
            addLocation(rail, "Este equipo", "Explorar todas las unidades", roots[0]);
        }

        rail.add(Box.createVerticalGlue());
        return rail;
    }

    private JPanel buildMain() {
        JPanel main = new JPanel(new BorderLayout());
        main.setOpaque(false);
        main.setBorder(BorderFactory.createEmptyBorder(0, px(22), 0, px(22)));

        JPanel column = new JPanel(new BorderLayout());
        column.setOpaque(false);
        column.add(buildToolbar(), BorderLayout.NORTH);
        column.add(buildListCard(), BorderLayout.CENTER);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(BorderFactory.createEmptyBorder(0, 0, px(18), 0));
        wrapper.add(column, BorderLayout.CENTER);
        main.add(wrapper, BorderLayout.CENTER);
        return main;
    }

    private JPanel buildToolbar() {
        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setOpaque(false);
        toolbar.setBorder(BorderFactory.createEmptyBorder(0, 0, px(10), 0));

        JPanel nav = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        nav.setOpaque(false);
        backButton = iconButton(Glyph.BACK, "Atrás");
        backButton.addActionListener(e -> goBack());
        upButton = iconButton(Glyph.UP, "Subir un nivel");
        upButton.addActionListener(e -> goUp());
        refreshButton = iconButton(Glyph.REFRESH, "Actualizar la carpeta");
        refreshButton.addActionListener(e -> setCurrentDirectory(currentDir, false));
        nav.add(backButton);
        nav.add(upButton);
        nav.add(refreshButton);
        nav.add(Box.createHorizontalStrut(px(6)));
        toolbar.add(nav, BorderLayout.WEST);

        breadcrumbs.setOpaque(false);
        toolbar.add(breadcrumbs, BorderLayout.CENTER);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refreshFiles();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refreshFiles();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refreshFiles();
            }
        });
        JPanel searchShell = buildSearchShell();
        searchShell.setVisible(!saveMode);
        toolbar.add(searchShell, BorderLayout.EAST);
        return toolbar;
    }

    /** Rounded search box: the text field is transparent and the shell paints the pill. */
    private JPanel buildSearchShell() {
        final JPanel shell = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(surface);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), px(9), px(9));
                g2.setColor(searchField.isFocusOwner() ? accent : separator);
                g2.drawRoundRect(0, 0, getWidth() - px(1), getHeight() - px(1), px(9), px(9));
                g2.dispose();
            }
        };
        shell.setOpaque(false);
        shell.setPreferredSize(new Dimension(px(240), px(32)));
        shell.setMaximumSize(new Dimension(px(240), px(32)));
        shell.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                searchField.requestFocusInWindow();
            }
        });

        searchField.setOpaque(false);
        searchField.setFont(font(Font.PLAIN, 12f));
        searchField.setForeground(text);
        searchField.setCaretColor(accent);
        searchField.setToolTipText("Filtrar los mazos por nombre");
        searchField.setBorder(BorderFactory.createEmptyBorder(px(4), px(30), px(4), px(10)));
        searchField.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                shell.repaint();
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                shell.repaint();
            }
        });
        shell.add(searchField, BorderLayout.CENTER);
        return shell;
    }

    private JPanel buildListCard() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(surface);
        card.setBorder(BorderFactory.createLineBorder(separator, px(1)));

        fileList.setBackground(surface);
        fileList.setForeground(text);
        fileList.setFont(font(Font.PLAIN, 12.5f));
        fileList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        fileList.setFixedCellHeight(px(38));
        fileList.setCellRenderer(new RowRenderer());
        fileList.setBorder(BorderFactory.createEmptyBorder(px(6), px(6), px(6), px(6)));
        fileList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateApproveState();
            }
        });
        fileList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    int index = fileList.locationToIndex(e.getPoint());
                    if (index >= 0 && index < listModel.size()) {
                        openItem(listModel.getElementAt(index));
                    }
                }
            }
        });
        fileList.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int index = fileList.locationToIndex(e.getPoint());
                if (index >= 0 && !fileList.getCellBounds(index, index).contains(e.getPoint())) {
                    index = -1;
                }
                if (index != hoverIndex) {
                    int old = hoverIndex;
                    hoverIndex = index;
                    repaintRow(old);
                    repaintRow(index);
                }
            }
        });
        fileList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                int old = hoverIndex;
                hoverIndex = -1;
                repaintRow(old);
            }
        });

        JScrollPane scroll = new JScrollPane(fileList);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setBackground(surface);
        scroll.getViewport().setBackground(surface);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        JScrollBar vertical = scroll.getVerticalScrollBar();
        vertical.setBackground(surface);
        vertical.setPreferredSize(new Dimension(px(10), 0));
        vertical.setUI(new FlatScrollBarUI());

        contentCards.setOpaque(false);
        contentCards.add(scroll, "list");
        contentCards.add(buildEmptyState(), "empty");
        card.add(contentCards, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildEmptyState() {
        JPanel empty = new JPanel();
        empty.setBackground(surface);
        empty.setLayout(new BoxLayout(empty, BoxLayout.Y_AXIS));
        empty.setBorder(BorderFactory.createEmptyBorder(px(90), px(30), px(30), px(30)));

        emptyTitle.setFont(font(Font.BOLD, 14f));
        emptyTitle.setForeground(text);
        emptyTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        emptyHint.setFont(font(Font.PLAIN, 12f));
        emptyHint.setForeground(muted);
        emptyHint.setAlignmentX(Component.CENTER_ALIGNMENT);

        emptyAction.setFont(font(Font.PLAIN, 12f));
        emptyAction.setForeground(accent);
        emptyAction.setBorder(BorderFactory.createEmptyBorder(px(10), px(14), px(10), px(14)));
        emptyAction.setContentAreaFilled(false);
        emptyAction.setFocusPainted(false);
        emptyAction.setOpaque(false);
        emptyAction.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        emptyAction.setAlignmentX(Component.CENTER_ALIGNMENT);
        emptyAction.addActionListener(e -> {
            if (downloadedRoot != null && downloadedRoot.isDirectory()) {
                navigate(downloadedRoot);
            }
        });

        empty.add(emptyTitle);
        empty.add(Box.createVerticalStrut(px(6)));
        empty.add(emptyHint);
        empty.add(Box.createVerticalStrut(px(10)));
        empty.add(emptyAction);
        empty.add(Box.createVerticalGlue());
        return empty;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout(px(18), 0));
        footer.setBackground(panelBg);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, separator),
                BorderFactory.createEmptyBorder(px(14), px(26), px(16), px(26))));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.X_AXIS));
        if (saveMode) {
            JLabel caption = label("Nombre del mazo", Font.PLAIN, 11f, muted);
            nameField.setPreferredSize(new Dimension(px(300), px(32)));
            nameField.setMaximumSize(new Dimension(px(340), px(32)));
            nameField.setFont(font(Font.PLAIN, 12.5f));
            nameField.setForeground(text);
            nameField.setBackground(surface);
            nameField.setCaretColor(accent);
            nameField.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(separator, 1),
                    BorderFactory.createEmptyBorder(px(4), px(10), px(4), px(10))));
            JLabel extension = label(".dck", Font.PLAIN, 11.5f, muted);
            left.add(caption);
            left.add(Box.createHorizontalStrut(px(10)));
            left.add(nameField);
            left.add(Box.createHorizontalStrut(px(8)));
            left.add(extension);
            left.add(Box.createHorizontalStrut(px(16)));
            left.add(statusLabel);
        } else {
            if (chooser.getChoosableFileFilters().length > 0) {
                JLabel caption = label("Mostrar", Font.PLAIN, 11f, muted);
                filterButton = new FilterButton();
                left.add(caption);
                left.add(Box.createHorizontalStrut(px(8)));
                left.add(filterButton);
                left.add(Box.createHorizontalStrut(px(16)));
            }
            left.add(statusLabel);
        }
        statusLabel.setFont(font(Font.PLAIN, 11f));
        statusLabel.setForeground(muted);
        footer.add(left, BorderLayout.WEST);

        JLabel hint = label(saveMode ? "Enter para guardar  ·  Esc para cancelar"
                : "doble clic o Enter para abrir  ·  Esc para cerrar", Font.PLAIN, 11f, faint);
        hint.setHorizontalAlignment(SwingConstants.CENTER);
        footer.add(hint, BorderLayout.CENTER);

        JPanel actions = new JPanel();
        actions.setOpaque(false);
        actions.setLayout(new BoxLayout(actions, BoxLayout.X_AXIS));
        cancelButton = ghostButton("Cancelar", "Cerrar sin abrir nada");
        cancelButton.addActionListener(e -> cancel());
        approveButton = new PrimaryButton(saveMode ? "Guardar mazo" : "Abrir mazo", accent, onAccent);
        approveButton.addActionListener(e -> approve());
        actions.add(cancelButton);
        actions.add(Box.createHorizontalStrut(px(10)));
        actions.add(approveButton);
        footer.add(actions, BorderLayout.EAST);
        return footer;
    }

    private void installKeys() {
        JRootPane root = dialog.getRootPane();
        root.setDefaultButton(approveButton);
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "deckChooserCancel");
        root.getActionMap().put("deckChooserCancel", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cancel();
            }
        });
        fileList.getInputMap(JComponent.WHEN_FOCUSED)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "deckChooserApprove");
        fileList.getActionMap().put("deckChooserApprove", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                approve();
            }
        });
        fileList.getInputMap(JComponent.WHEN_FOCUSED)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_BACK_SPACE, 0), "deckChooserUp");
        fileList.getActionMap().put("deckChooserUp", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                goUp();
            }
        });
    }

    // ---------------------------------------------------------------- navigation

    private void navigate(File dir) {
        if (dir == null || !dir.isDirectory()) {
            return;
        }
        if (currentDir != null && !sameFolder(currentDir, dir)) {
            history.push(currentDir);
        }
        setCurrentDirectory(dir, true);
    }

    private void goBack() {
        if (history.isEmpty()) {
            return;
        }
        setCurrentDirectory(history.pop(), true);
    }

    private void goUp() {
        File parent = currentDir == null ? null : currentDir.getParentFile();
        if (parent != null && parent.isDirectory()) {
            navigate(parent);
        }
    }

    private void setCurrentDirectory(File dir, boolean resetSearch) {
        File target = dir;
        if (target == null || !target.isDirectory()) {
            target = fallbackDirectory();
        }
        if (target == null) {
            return;
        }
        currentDir = target;
        chooser.setCurrentDirectory(target);
        if (resetSearch) {
            searchField.setText("");
        }
        refreshFiles();
        updateBreadcrumbs();
        updateLocationState();
        updateNavButtons();
    }

    private File fallbackDirectory() {
        if (downloadedRoot != null && downloadedRoot.isDirectory()) {
            return downloadedRoot;
        }
        File home = new File(System.getProperty("user.home", "."));
        return home.isDirectory() ? home : null;
    }

    private void refreshFiles() {
        listModel.clear();
        String query = searchField.getText() == null ? "" : searchField.getText().trim();
        String lower = query.toLowerCase(Locale.ROOT);
        FileFilter activeFilter = chooser.getFileFilter();
        List<File> visible = new ArrayList<>();

        // With two or more letters the search becomes a library-wide lookup inside
        // Descargados, which is a lot faster than clicking through date folders.
        boolean recursive = !saveMode && lower.length() >= 2
                && downloadedRoot != null && isUnder(currentDir, downloadedRoot);
        if (recursive) {
            searchBase = downloadedRoot;
            collectMatches(downloadedRoot, lower, activeFilter, visible, 0);
        } else {
            searchBase = null;
            File[] entries = currentDir == null ? null : currentDir.listFiles();
            if (entries != null) {
                for (File entry : entries) {
                    if (entry.isHidden()) {
                        continue;
                    }
                    if (entry.isDirectory()) {
                        visible.add(entry);
                    } else if (isDeckFile(entry) && accepts(activeFilter, entry)) {
                        if (lower.isEmpty() || entry.getName().toLowerCase(Locale.ROOT).contains(lower)) {
                            visible.add(entry);
                        }
                    }
                }
            }
        }
        visible.sort(new Comparator<File>() {
            @Override
            public int compare(File a, File b) {
                if (a.isDirectory() != b.isDirectory()) {
                    return a.isDirectory() ? -1 : 1;
                }
                return a.getName().compareToIgnoreCase(b.getName());
            }
        });

        for (File file : visible) {
            listModel.addElement(file);
        }
        hoverIndex = -1;

        CardLayout cards = (CardLayout) contentCards.getLayout();
        if (listModel.isEmpty()) {
            cards.show(contentCards, "empty");
            boolean canGoHome = downloadedRoot != null && downloadedRoot.isDirectory() && !sameFolder(currentDir, downloadedRoot);
            emptyTitle.setText(lower.isEmpty() ? "No hay mazos en esta carpeta" : "Sin resultados para \"" + query + "\"");
            emptyHint.setText(saveMode
                    ? "Elige otra carpeta en la barra lateral o guarda aqui."
                    : lower.isEmpty()
                    ? "Prueba con otra carpeta de la barra lateral."
                    : "Prueba con otro nombre o borra el filtro.");
            emptyAction.setVisible(canGoHome && lower.isEmpty());
            emptyAction.setText("Ir a Mazos descargados");
        } else {
            cards.show(contentCards, "list");
        }
        updateStatus(visible, lower);
        updateApproveState();
    }

    private void collectMatches(File dir, String query, FileFilter filter, List<File> out, int depth) {
        if (dir == null || depth > 9 || out.size() >= 800) {
            return;
        }
        File[] entries = dir.listFiles();
        if (entries == null) {
            return;
        }
        for (File entry : entries) {
            if (entry.isHidden()) {
                continue;
            }
            if (entry.isDirectory()) {
                collectMatches(entry, query, filter, out, depth + 1);
            } else if (isDeckFile(entry) && accepts(filter, entry)
                    && entry.getName().toLowerCase(Locale.ROOT).contains(query)) {
                out.add(entry);
            }
            if (out.size() >= 800) {
                return;
            }
        }
    }

    private static boolean isDeckFile(File file) {
        String name = file.getName().toLowerCase(Locale.ROOT);
        return name.endsWith(".dck") || name.endsWith(".dck_info");
    }

    private static boolean accepts(FileFilter filter, File file) {
        return filter == null || filter.accept(file);
    }

    private void openItem(File item) {
        if (item.isDirectory()) {
            navigate(item);
        } else if (saveMode) {
            nameField.setText(item.getName());
        } else {
            choose(item);
        }
    }

    private void choose(File file) {
        chooser.setSelectedFile(file);
        chooser.approveSelection();
        finish(JFileChooser.APPROVE_OPTION);
    }

    private void approve() {
        if (saveMode) {
            String name = nameField.getText() == null ? "" : nameField.getText().trim();
            if (name.isEmpty()) {
                statusLabel.setForeground(danger);
                statusLabel.setText("Escribe un nombre para el mazo");
                nameField.requestFocusInWindow();
                return;
            }
            String lower = name.toLowerCase(Locale.ROOT);
            if (!lower.endsWith(".dck") && !lower.endsWith(".dck_info")) {
                name += ".dck";
            }
            chooser.setSelectedFile(new File(currentDir, name));
            chooser.approveSelection();
            finish(JFileChooser.APPROVE_OPTION);
        } else {
            File selected = fileList.getSelectedValue();
            if (selected == null || selected.isDirectory()) {
                statusLabel.setForeground(danger);
                statusLabel.setText("Selecciona primero un mazo de la lista");
                fileList.requestFocusInWindow();
                return;
            }
            choose(selected);
        }
    }

    private void cancel() {
        finish(JFileChooser.CANCEL_OPTION);
    }

    private void finish(int option) {
        if (closing) {
            return;
        }
        closing = true;
        result = option;
        dialog.setVisible(false);
    }

    // ---------------------------------------------------------------- state

    private void updateBreadcrumbs() {
        breadcrumbs.removeAll();
        List<File> chain = new ArrayList<>();
        File cursor = currentDir;
        while (cursor != null) {
            chain.add(0, cursor);
            cursor = cursor.getParentFile();
        }
        File home = new File(System.getProperty("user.home", "."));

        int baseIndex = -1;
        String baseCaption = null;
        if (containsFolder(chain, downloadedRoot)) {
            baseIndex = indexOf(chain, downloadedRoot);
            baseCaption = "Mazos descargados";
        } else if (containsFolder(chain, home)) {
            baseIndex = indexOf(chain, home);
            baseCaption = "Inicio";
        }

        int start = 0;
        if (baseIndex >= 0) {
            start = baseIndex;
        } else if (chain.size() > 4) {
            start = chain.size() - 3;
            breadcrumbs.add(crumb("...", chain.get(start - 1), false));
            breadcrumbs.add(crumbSeparator());
        }
        for (int i = start; i < chain.size(); i++) {
            File segment = chain.get(i);
            if (i > start) {
                breadcrumbs.add(crumbSeparator());
            }
            String caption = (i == baseIndex && baseCaption != null) ? baseCaption : displayName(segment);
            breadcrumbs.add(crumb(caption, segment, i == chain.size() - 1));
        }
        breadcrumbs.revalidate();
        breadcrumbs.repaint();
    }

    private static boolean containsFolder(List<File> chain, File folder) {
        return folder != null && indexOf(chain, folder) >= 0;
    }

    private static int indexOf(List<File> chain, File folder) {
        if (folder == null) {
            return -1;
        }
        for (int i = 0; i < chain.size(); i++) {
            if (sameFolder(chain.get(i), folder)) {
                return i;
            }
        }
        return -1;
    }

    private String displayName(File folder) {
        if (sameFolder(folder, downloadedRoot)) {
            return "Mazos descargados";
        }
        String name = folder.getName();
        return name.isEmpty() ? folder.getAbsolutePath() : name;
    }

    private JButton crumb(String caption, File folder, boolean active) {
        final File target = folder;
        JButton button = new JButton(caption);
        button.setFont(font(active ? Font.BOLD : Font.PLAIN, 12f));
        button.setForeground(active ? text : muted);
        button.setBorder(BorderFactory.createEmptyBorder(px(5), px(8), px(5), px(8)));
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setCursor(active ? Cursor.getDefaultCursor() : Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (!active) {
            button.addActionListener(e -> navigate(target));
            button.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    button.setForeground(accent);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    button.setForeground(muted);
                }
            });
        }
        return button;
    }

    private JLabel crumbSeparator() {
        JLabel separatorLabel = label("/", Font.PLAIN, 11.5f, faint);
        separatorLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        return separatorLabel;
    }

    private void updateStatus(List<File> visible, String query) {
        int decks = 0;
        int folders = 0;
        for (File file : visible) {
            if (file.isDirectory()) {
                folders++;
            } else {
                decks++;
            }
        }
        if (visible.isEmpty()) {
            statusLabel.setText("");
            return;
        }
        StringBuilder text = new StringBuilder();
        if (decks > 0) {
            text.append(decks).append(decks == 1 ? " mazo" : " mazos");
        }
        if (folders > 0) {
            if (text.length() > 0) {
                text.append("  ·  ");
            }
            text.append(folders).append(folders == 1 ? " carpeta" : " carpetas");
        }
        if (searchBase != null && !query.isEmpty()) {
            text.append(" en Mazos descargados");
        }
        statusLabel.setForeground(muted);
        statusLabel.setText(text.toString());
    }

    private void updateApproveState() {
        if (approveButton == null) {
            return;
        }
        if (saveMode) {
            approveButton.setEnabled(true);
            return;
        }
        File selected = fileList.getSelectedValue();
        approveButton.setEnabled(selected != null && selected.isFile());
    }

    private void updateNavButtons() {
        if (backButton != null) {
            backButton.setEnabled(!history.isEmpty());
        }
        if (upButton != null) {
            File parent = currentDir == null ? null : currentDir.getParentFile();
            upButton.setEnabled(parent != null && parent.isDirectory());
        }
    }

    private void updateLocationState() {
        for (LocationButton button : locationButtons) {
            button.setActive(sameFolder(button.folder, currentDir));
        }
    }

    private void repaintRow(int index) {
        if (index >= 0 && index < listModel.size()) {
            java.awt.Rectangle bounds = fileList.getCellBounds(index, index);
            if (bounds != null) {
                fileList.repaint(bounds);
            }
        }
    }

    // ---------------------------------------------------------------- helpers

    private static File initialDirectory(JFileChooser chooser, File downloadedRoot, File lastFolder) {
        File fromChooser = chooser.getCurrentDirectory();
        if (fromChooser != null && fromChooser.isDirectory()) {
            return fromChooser;
        }
        if (downloadedRoot != null && downloadedRoot.isDirectory()) {
            return downloadedRoot;
        }
        File recent = resolveFolder(lastFolder);
        if (recent != null && recent.isDirectory()) {
            return recent;
        }
        File home = new File(System.getProperty("user.home", "."));
        return home.isDirectory() ? home : null;
    }

    private void addLocation(JPanel rail, String caption, String tooltip, File folder) {
        if (folder == null || !folder.isDirectory()) {
            return;
        }
        LocationButton button = new LocationButton(caption, tooltip, folder);
        button.addActionListener(e -> navigate(folder));
        locationButtons.add(button);
        rail.add(button);
        rail.add(Box.createVerticalStrut(px(2)));
    }

    private JLabel section(String caption) {
        JLabel label = label(caption, Font.BOLD, 10f, muted);
        label.setBorder(BorderFactory.createEmptyBorder(0, px(10), px(8), 0));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JLabel label(String text, int style, float size, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font(style, size));
        label.setForeground(color);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JButton iconButton(int glyph, String tooltip) {
        JButton button = new IconButton(glyph);
        button.setToolTipText(tooltip);
        return button;
    }

    private JButton ghostButton(String caption, String tooltip) {
        JButton button = new JButton(caption);
        button.setForeground(muted);
        button.setFont(font(Font.PLAIN, 12.5f));
        button.setBorder(BorderFactory.createEmptyBorder(px(10), px(16), px(10), px(16)));
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setToolTipText(tooltip);
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setForeground(DeckChooserDialog.this.text);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setForeground(muted);
            }
        });
        return button;
    }

    private int px(int value) {
        return Math.max(1, Math.round(value * scale));
    }

    private float px(float value) {
        return value * scale;
    }

    private Font font(int style, float designSize) {
        return baseFont.deriveFont(style, designSize * scale);
    }

    private static Color color(String key, Color fallback) {
        Color value = UIManager.getColor(key);
        return value == null ? fallback : value;
    }

    /** 0 = c1, 1 = c2. */
    private static Color mix(Color c1, Color c2, float ratio) {
        int r = (int) (c1.getRed() + (c2.getRed() - c1.getRed()) * ratio);
        int g = (int) (c1.getGreen() + (c2.getGreen() - c1.getGreen()) * ratio);
        int b = (int) (c1.getBlue() + (c2.getBlue() - c1.getBlue()) * ratio);
        return new Color(clamp(r), clamp(g), clamp(b));
    }

    private static Color lighten(Color color, float amount) {
        return mix(color, Color.WHITE, amount);
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }

    private static float luminance(Color color) {
        return (0.2126f * color.getRed() + 0.7152f * color.getGreen() + 0.0722f * color.getBlue()) / 255f;
    }

    private static File resolveFolder(File file) {
        if (file == null) {
            return null;
        }
        return file.isDirectory() ? file : file.getParentFile();
    }

    private static boolean sameFolder(File a, File b) {
        if (a == null || b == null) {
            return false;
        }
        try {
            return a.getCanonicalFile().equals(b.getCanonicalFile());
        } catch (IOException ex) {
            return a.getAbsoluteFile().equals(b.getAbsoluteFile());
        }
    }

    private static boolean isUnder(File child, File base) {
        if (child == null || base == null) {
            return false;
        }
        try {
            String childPath = child.getCanonicalPath();
            String basePath = base.getCanonicalPath();
            return childPath.equals(basePath) || childPath.startsWith(basePath + File.separator);
        } catch (IOException ex) {
            String childPath = child.getAbsolutePath();
            String basePath = base.getAbsolutePath();
            return childPath.equals(basePath) || childPath.startsWith(basePath + File.separator);
        }
    }

    /** "Modern / 2026-11-28", shortened to the last two folders. */
    private String relativeFolder(File folder) {
        if (folder == null) {
            return "";
        }
        List<String> parts = new ArrayList<>();
        File cursor = folder;
        while (cursor != null && searchBase != null && !sameFolder(cursor, searchBase)) {
            parts.add(0, cursor.getName());
            cursor = cursor.getParentFile();
        }
        if (parts.size() > 2) {
            return "... / " + parts.get(parts.size() - 2) + " / " + parts.get(parts.size() - 1);
        }
        StringBuilder builder = new StringBuilder();
        for (String part : parts) {
            if (builder.length() > 0) {
                builder.append(" / ");
            }
            builder.append(part);
        }
        return builder.toString();
    }

    private static String formatSize(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        }
        double kb = bytes / 1024.0;
        if (kb < 1024) {
            return String.format(Locale.ROOT, "%.0f KB", kb);
        }
        return String.format(Locale.ROOT, "%.1f MB", kb / 1024.0);
    }

    private static String formatDate(long timestamp) {
        if (timestamp <= 0) {
            return "";
        }
        return new SimpleDateFormat("dd/MM/yyyy", Locale.ROOT).format(new Date(timestamp));
    }

    // ---------------------------------------------------------------- custom painting

    /** Small vector icons drawn by hand so the dialog does not inherit the dated L&F icons. */
    private static final class Glyph {
        static final int BACK = 0;
        static final int UP = 1;
        static final int REFRESH = 2;
        static final int FOLDER = 3;
        static final int DECK = 4;
        static final int SEARCH = 5;

        static void paint(Graphics2D g2, int kind, Color color, int size, int x, int y) {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.translate(x, y);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(Math.max(1f, size / 12f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int mid = size / 2;
            switch (kind) {
                case BACK:
                    g2.drawLine(mid + 3, mid - 5, mid - 3, mid);
                    g2.drawLine(mid - 3, mid, mid + 3, mid + 5);
                    break;
                case UP:
                    g2.drawLine(mid - 5, mid + 2, mid, mid - 4);
                    g2.drawLine(mid, mid - 4, mid + 5, mid + 2);
                    break;
                case REFRESH:
                    g2.drawArc(mid - 5, mid - 5, 10, 10, 40, 280);
                    g2.drawLine(mid + 1, mid - 6, mid + 5, mid - 4);
                    g2.drawLine(mid + 1, mid - 6, mid + 4, mid - 1);
                    break;
                case FOLDER: {
                    g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 44));
                    g2.fillRoundRect(2, mid - 2, size - 4, size - 5, 4, 4);
                    g2.fillRoundRect(2, mid - 6, mid - 3, 5, 2, 2);
                    g2.setColor(color);
                    g2.setStroke(new BasicStroke(Math.max(1f, size / 12f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawRoundRect(2, mid - 3, size - 4, size - 6, 4, 4);
                    g2.drawLine(2, mid - 3, 2, mid - 6);
                    g2.drawLine(2, mid - 6, mid - 3, mid - 6);
                    g2.drawLine(mid - 3, mid - 6, mid - 1, mid - 3);
                    break;
                }
                case DECK: {
                    g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 34));
                    g2.fillRoundRect(4, 2, size - 8, size - 4, 3, 3);
                    g2.setColor(color);
                    g2.setStroke(new BasicStroke(Math.max(1f, size / 12f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawRoundRect(4, 2, size - 8, size - 4, 3, 3);
                    g2.drawLine(7, mid - 2, size - 7, mid - 2);
                    g2.drawLine(7, mid + 2, size - 9, mid + 2);
                    g2.drawLine(7, mid + 6, size - 11, mid + 6);
                    break;
                }
                case SEARCH: {
                    g2.setStroke(new BasicStroke(Math.max(1f, size / 12f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawOval(2, 2, 9, 9);
                    g2.drawLine(10, 10, size - 2, size - 2);
                    break;
                }
                default:
                    break;
            }
        }
    }

    /** Rounded, theme-aware row painted by hand: icon, elided name and quiet metadata. */
    private final class RowRenderer extends JPanel implements ListCellRenderer<File> {

        private final Font nameFont;
        private final Font infoFont;
        private File value;
        private boolean selected;
        private int index = -1;

        RowRenderer() {
            setOpaque(false);
            nameFont = font(Font.PLAIN, 12.5f);
            infoFont = font(Font.PLAIN, 11f);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends File> list, File value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            this.value = value;
            this.selected = isSelected;
            this.index = index;
            return this;
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(100, px(38));
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (value == null) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            boolean rowHover = index == hoverIndex && !selected;
            if (selected || rowHover) {
                g2.setColor(selected ? accentSoft : hover);
                g2.fillRoundRect(px(2), px(3), getWidth() - px(4), getHeight() - px(6), px(8), px(8));
            }
            if (selected) {
                g2.setColor(accent);
                g2.fillRoundRect(px(2), px(10), px(3), getHeight() - px(20), px(3), px(3));
            }

            boolean directory = value.isDirectory();
            int iconSize = px(18);
            Glyph.paint(g2, directory ? Glyph.FOLDER : Glyph.DECK,
                    directory ? accent : muted, iconSize, px(14), (getHeight() - iconSize) / 2);

            String info;
            if (directory) {
                info = "";
            } else if (searchBase != null) {
                info = relativeFolder(value.getParentFile());
            } else {
                info = formatSize(value.length()) + "  ·  " + formatDate(value.lastModified());
            }
            int right = getWidth() - px(14);
            g2.setFont(infoFont);
            FontMetrics infoMetrics = g2.getFontMetrics();
            int infoWidth = infoMetrics.stringWidth(info);
            if (!info.isEmpty()) {
                g2.setColor(faint);
                int y = (getHeight() - infoMetrics.getHeight()) / 2 + infoMetrics.getAscent();
                g2.drawString(info, right - infoWidth, y);
            }

            g2.setFont(nameFont);
            FontMetrics metrics = g2.getFontMetrics();
            int available = Math.max(px(40), right - infoWidth - px(18) - px(46));
            String caption = elideMiddle(displayText(value), metrics, available);
            g2.setColor(text);
            int y = (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent();
            g2.drawString(caption, px(46), y);
            g2.dispose();
        }

        private String displayText(File file) {
            String name = file.getName();
            String lower = name.toLowerCase(Locale.ROOT);
            if (lower.endsWith(".dck_info")) {
                return name.substring(0, name.length() - ".dck_info".length()) + "  (con info)";
            }
            if (lower.endsWith(".dck")) {
                return name.substring(0, name.length() - 4);
            }
            return name;
        }
    }

    /** Shortens text in the middle so the deck name stays recognisable. */
    private static String elideMiddle(String text, FontMetrics metrics, int available) {
        if (text == null || metrics.stringWidth(text) <= available) {
            return text;
        }
        String ellipsis = "...";
        int ellipsisWidth = metrics.stringWidth(ellipsis);
        int budget = available - ellipsisWidth;
        if (budget <= 0) {
            return ellipsis;
        }
        int left = budget / 2;
        int right = budget - left;
        int start = 0;
        while (start < text.length() && metrics.stringWidth(text.substring(0, start + 1)) <= left) {
            start++;
        }
        int end = text.length();
        while (end > start && metrics.stringWidth(text.substring(end - 1)) <= right) {
            end--;
        }
        return text.substring(0, start) + ellipsis + text.substring(end);
    }

    /** Text field that shows a quiet placeholder while empty, like modern search boxes. */
    private final class PlaceholderField extends JTextField {

        private final String placeholder;

        PlaceholderField(String placeholder) {
            this.placeholder = placeholder;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            int searchSize = px(14);
            Glyph.paint(g2, Glyph.SEARCH, faint, searchSize, px(9), (getHeight() - searchSize) / 2);
            if (getText() == null || getText().isEmpty()) {
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(faint);
                g2.setFont(getFont());
                FontMetrics metrics = g2.getFontMetrics();
                int y = (getHeight() + metrics.getAscent() - metrics.getDescent()) / 2;
                g2.drawString(placeholder, getInsets().left, y);
            }
            g2.dispose();
        }
    }

    /** Flat dropdown that shows only the short deck filter names. */
    private final class FilterButton extends JButton {

        FilterButton() {
            super(shortLabel(chooser.getFileFilter()));
            setFont(font(Font.PLAIN, 11.5f));
            setForeground(text);
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(BorderFactory.createEmptyBorder(px(5), px(12), px(5), px(26)));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(px(150), px(30)));
            setMaximumSize(new Dimension(px(150), px(30)));
            addActionListener(e -> openMenu());
        }

        private void openMenu() {
            JPopupMenu menu = new JPopupMenu();
            menu.setBorder(BorderFactory.createLineBorder(separator, px(1)));
            menu.setBackground(surface);
            for (final FileFilter filter : chooser.getChoosableFileFilters()) {
                JMenuItem item = new JMenuItem(shortLabel(filter));
                item.setFont(getFont());
                item.setForeground(text);
                item.setBackground(surface);
                item.setBorder(BorderFactory.createEmptyBorder(px(7), px(10), px(7), px(10)));
                item.addActionListener(e -> {
                    chooser.setFileFilter(filter);
                    setText(shortLabel(filter));
                    refreshFiles();
                });
                menu.add(item);
            }
            menu.show(this, 0, getHeight() + 4);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getModel().isRollover() ? hover : surface);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), px(8), px(8));
            g2.setColor(separator);
            g2.drawRoundRect(0, 0, getWidth() - px(1), getHeight() - px(1), px(8), px(8));
            g2.setColor(muted);
            g2.setStroke(new BasicStroke(Math.max(1f, px(1.6f)), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int x = getWidth() - px(16);
            int y = getHeight() / 2;
            g2.drawLine(x - px(4), y - px(2), x, y + px(2));
            g2.drawLine(x, y + px(2), x + px(4), y - px(2));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static String shortLabel(FileFilter filter) {
        if (filter == null) {
            return "Mazos";
        }
        String description = filter.getDescription();
        int star = description.indexOf("*.");
        int end = description.indexOf(')', star < 0 ? 0 : star);
        if (star >= 0 && end > star) {
            return "Mazos " + description.substring(star + 1, end);
        }
        return description;
    }

    /** Flat icon button with a soft hover halo. */
    private final class IconButton extends JButton {
        private final int glyph;

        IconButton(int glyph) {
            this.glyph = glyph;
            setPreferredSize(new Dimension(px(30), px(30)));
            setMaximumSize(new Dimension(px(30), px(30)));
            setBorder(BorderFactory.createEmptyBorder());
            setContentAreaFilled(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (getModel().isRollover()) {
                g2.setColor(hover);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), px(8), px(8));
            }
            g2.dispose();
            Graphics2D icon = (Graphics2D) g.create();
            int glyphSize = px(16);
            Glyph.paint(icon, glyph, isEnabled() ? muted : faint, glyphSize,
                    (getWidth() - glyphSize) / 2, (getHeight() - glyphSize) / 2);
            icon.dispose();
        }
    }

    /** Flat rail entry: hover tint, active tint with a thin accent marker, left aligned. */
    private final class LocationButton extends JButton {

        private final File folder;
        private boolean active;

        LocationButton(String caption, String tooltip, File folder) {
            super(caption);
            this.folder = folder;
            setFont(font(Font.PLAIN, 12.5f));
            setForeground(DeckChooserDialog.this.text);
            setBorder(BorderFactory.createEmptyBorder(px(8), px(12), px(8), px(8)));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setOpaque(false);
            setHorizontalAlignment(SwingConstants.LEFT);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText(tooltip);
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, px(34)));
            setPreferredSize(new Dimension(px(194), px(32)));
        }

        void setActive(boolean active) {
            if (this.active != active) {
                this.active = active;
                setForeground(active ? text : mix(text, railBg, 0.18f));
                setFont(font(active ? Font.BOLD : Font.PLAIN, 12.5f));
                repaint();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active || getModel().isRollover()) {
                g2.setColor(active ? accentSoft : hover);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), px(8), px(8));
            }
            if (active) {
                g2.setColor(accent);
                g2.fillRoundRect(0, px(7), px(3), getHeight() - px(14), px(3), px(3));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Primary action: solid rounded accent button painted by hand for a flat look. */
    private final class PrimaryButton extends JButton {

        private final Color background;
        private final Color foreground;

        PrimaryButton(String text, Color background, Color foreground) {
            super(text);
            this.background = background;
            this.foreground = foreground;
            setFont(font(Font.BOLD, 12.5f));
            setForeground(foreground);
            setBorder(BorderFactory.createEmptyBorder(px(10), px(24), px(10), px(24)));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(px(150), px(38)));
            setMaximumSize(new Dimension(px(170), px(38)));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color fill = background;
            if (!isEnabled()) {
                fill = mix(background, panelBg, 0.55f);
            } else if (getModel().isRollover() || getModel().isPressed()) {
                fill = lighten(background, 0.10f);
            }
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), px(10), px(10));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Thin, rounded scrollbar so the list matches the rest of the dialog. */
    private final class FlatScrollBarUI extends BasicScrollBarUI {

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return zeroButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return zeroButton();
        }

        private JButton zeroButton() {
            JButton button = new JButton();
            button.setPreferredSize(new Dimension(0, 0));
            button.setMinimumSize(new Dimension(0, 0));
            button.setMaximumSize(new Dimension(0, 0));
            button.setBorder(BorderFactory.createEmptyBorder());
            return button;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, java.awt.Rectangle trackBounds) {
            g.setColor(surface);
            g.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, java.awt.Rectangle thumbBounds) {
            if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(mix(text, surface, 0.55f));
            g2.fillRoundRect(thumbBounds.x + px(2), thumbBounds.y + px(2),
                    thumbBounds.width - px(4), thumbBounds.height - px(4), px(6), px(6));
            g2.dispose();
        }

        @Override
        protected Dimension getMinimumThumbSize() {
            return new Dimension(px(8), px(28));
        }
    }
}
