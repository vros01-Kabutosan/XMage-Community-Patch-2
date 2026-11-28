package mage.client.game;

import mage.client.dialog.PreferencesDialog;
import mage.client.themes.ThemePalette;
import mage.client.themes.ThemeType;
import mage.client.util.GUISizeHelper;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Supplier;

/**
 * v40: barra de fases de la UI v2.
 *
 * <p>Sustituye las 12 etiquetas planas por una linea de tiempo de 7 hitos reales:
 * Enderezar, Mantener, Robar, Principal 1, Combate (con sus 5 sub-pasos plegados),
 * Principal 2 y Final. Conserva intacta la semantica de la barra clásica: cada hito
 * ejecuta la misma macro de salto que antes, los atajos F no cambian y el clic
 * derecho permite volver a la barra clásica.</p>
 *
 * <p>No tiene dependencias nuevas: pinta con Graphics2D y toma los colores de
 * {@link ThemePalette} y las medidas de {@link GUISizeHelper}.</p>
 */
public class PhaseTrackBar extends JComponent {

    public interface Listener {
        /** Misma accion que la barra clásica: {@code phaseId} es la fase legacy y {@code skipKey} la macro. */
        void onPhaseClick(String phaseId, String skipKey);

        /** Clic derecho: cambiar entre barra clásica y moderna (persistido en preferencias). */
        void onToggleBarStyle();
    }

    /** Fases reales (7). El combate agrupa los 5 sub-pasos del motor. */
    private static final String[] PHASES = {
            "Untap", "Upkeep", "Draw", "Main1", "Combat", "Main2", "End"
    };
    private static final String[] LABELS_ES = {
            "Enderezar", "Mantener", "Robar", "Principal 1", "Combate", "Principal 2", "Final"
    };
    /** Macro de salto por hito (identica a PHASE_FUSION_SKIP_KEYS). */
    private static final String[] SKIP_KEYS = {
            "controlNextTurn", "controlNextTurn", "controlNextTurn", "controlMainStep",
            "controlEndStep", "controlMainStep", "controlEndStep"
    };
    private static final String[] COMBAT_STEPS_ES = {
            "Inicio del combate", "Declarar atacantes", "Declarar bloqueadores",
            "Daño de combate", "Fin del combate"
    };
    private static final int COMBAT_INDEX = 4;

    private final Listener listener;
    private final Supplier<ThemePalette> paletteSupplier;
    private int activeIndex = 0;
    private int combatStep = -1;
    private Set<Integer> skipTargets = Collections.emptySet();
    private int hoverIndex = -1;
    private boolean compact;
    private final int[] phaseLeft = new int[PHASES.length];
    private final int[] phaseRight = new int[PHASES.length];
    private boolean phaseLayoutReady = false;

    public PhaseTrackBar(Listener listener) {
        this(listener, null);
    }

    public PhaseTrackBar(Listener listener, Supplier<ThemePalette> paletteSupplier) {
        this.listener = listener;
        this.paletteSupplier = paletteSupplier;
        setOpaque(false);
        setFocusable(false);
        setToolTipText(" ");
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getButton() == MouseEvent.BUTTON3) {
                    if (listener != null) {
                        listener.onToggleBarStyle();
                    }
                    return;
                }
                int index = indexAt(e.getX());
                if (index >= 0 && listener != null) {
                    listener.onPhaseClick(PHASES[index], SKIP_KEYS[index]);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (hoverIndex != -1) {
                    hoverIndex = -1;
                    repaint();
                }
                setCursor(Cursor.getDefaultCursor());
            }
        });
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int index = indexAt(e.getX());
                if (index != hoverIndex) {
                    hoverIndex = index;
                    repaint();
                }
                setCursor(index >= 0 ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                        : Cursor.getDefaultCursor());
            }
        });
    }

    /** Fase activa en el vocabulario legacy de GamePanel (Untap, Combat_Attack, Cleanup...). */
    public void setPhase(String legacyPhase) {
        int newIndex = 0;
        int newCombatStep = -1;
        if (legacyPhase == null) {
            newIndex = 0;
        } else {
            switch (legacyPhase) {
                case "Untap":
                    newIndex = 0;
                    break;
                case "Upkeep":
                    newIndex = 1;
                    break;
                case "Draw":
                    newIndex = 2;
                    break;
                case "Main1":
                    newIndex = 3;
                    break;
                case "Combat_Start":
                    newIndex = COMBAT_INDEX;
                    newCombatStep = 0;
                    break;
                case "Combat_Attack":
                    newIndex = COMBAT_INDEX;
                    newCombatStep = 1;
                    break;
                case "Combat_Block":
                    newIndex = COMBAT_INDEX;
                    newCombatStep = 2;
                    break;
                case "Combat_Damage":
                    newIndex = COMBAT_INDEX;
                    newCombatStep = 3;
                    break;
                case "Combat_End":
                    newIndex = COMBAT_INDEX;
                    newCombatStep = 4;
                    break;
                case "Main2":
                    newIndex = 5;
                    break;
                case "Cleanup":
                case "Next_Turn":
                case "END_TURN":
                    newIndex = 6;
                    break;
                default:
                    newIndex = 0;
                    break;
            }
        }
        if (newIndex != activeIndex || newCombatStep != combatStep) {
            activeIndex = newIndex;
            combatStep = newCombatStep;
            repaint();
        }
    }

    /** Objetivos del skip activo, en vocabulario legacy (Main1, Combat_End, Cleanup...). */
    public void setSkipTargets(Set<String> legacyTargets) {
        Set<Integer> mapped = new LinkedHashSet<Integer>();
        if (legacyTargets != null) {
            for (String name : legacyTargets) {
                if (name == null) {
                    continue;
                }
                switch (name) {
                    case "Untap":
                        mapped.add(0);
                        break;
                    case "Upkeep":
                        mapped.add(1);
                        break;
                    case "Draw":
                        mapped.add(2);
                        break;
                    case "Main1":
                        mapped.add(3);
                        break;
                    case "Combat_End":
                        mapped.add(COMBAT_INDEX);
                        break;
                    case "Main2":
                        mapped.add(5);
                        break;
                    case "Cleanup":
                    case "Next_Turn":
                        mapped.add(6);
                        break;
                    default:
                        break;
                }
            }
        }
        Set<Integer> normalized = mapped.isEmpty() ? Collections.<Integer>emptySet()
                : Collections.unmodifiableSet(mapped);
        if (!skipTargets.equals(normalized)) {
            skipTargets = normalized;
            repaint();
        }
    }

    public void setCompact(boolean compact) {
        if (this.compact != compact) {
            this.compact = compact;
            revalidate();
            repaint();
        }
    }

    /** Relee escala/tema. Llamar tras cambiar el tamano de GUI o el tema. */
    public void refreshMetrics() {
        revalidate();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(10, Math.round((compact ? 30f : 40f) * scale()));
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    public String getToolTipText(MouseEvent event) {
        int index = indexAt(event.getX());
        if (index < 0) {
            return null;
        }
        StringBuilder tip = new StringBuilder("<html><b>").append(LABELS_ES[index]).append("</b>");
        if (index == COMBAT_INDEX && combatStep >= 0 && combatStep < COMBAT_STEPS_ES.length) {
            tip.append(" · ").append(COMBAT_STEPS_ES[combatStep]);
        }
        tip.append("<br>").append(actionText(index));
        tip.append("<br><span style='color:#9AA3B8'>Clic derecho: barra clásica</span></html>");
        return tip.toString();
    }

    private String actionText(int index) {
        String keyText = keyText(SKIP_KEYS[index]);
        String action;
        if ("controlMainStep".equals(SKIP_KEYS[index])) {
            action = "Pasar hasta la próxima fase principal";
        } else if ("controlEndStep".equals(SKIP_KEYS[index])) {
            action = "Pasar hasta el final del turno";
        } else {
            action = "Pasar hasta tu próximo turno";
        }
        return keyText.isEmpty() ? action : action + " (" + keyText + ")";
    }

    private static String keyText(String key) {
        try {
            String text = PreferencesDialog.getCachedKeyText(key);
            return text == null ? "" : text;
        } catch (Throwable ignore) {
            return "";
        }
    }

    private float scale() {
        float value = GUISizeHelper.dialogGuiScale;
        if (value <= 0.1f) {
            value = 1f;
        }
        return Math.max(0.85f, Math.min(2.6f, value));
    }

    private Font baseFont() {
        Font font = GUISizeHelper.dialogFont;
        if (font == null) {
            font = new Font("SansSerif", Font.PLAIN, 12);
        }
        return font;
    }

    private Font nameFont(boolean bold) {
        float size = Math.max(10f, Math.min(24f, 12.5f * scale()));
        return baseFont().deriveFont(bold ? Font.BOLD : Font.PLAIN, size);
    }

    private ThemePalette palette() {
        if (paletteSupplier != null) {
            ThemePalette palette = paletteSupplier.get();
            if (palette != null) {
                return palette;
            }
        }
        return ThemePalette.of(PreferencesDialog.getCurrentTheme());
    }

    private void layoutPhaseCells(Graphics2D g, int w) {
        int pad = Math.max(4, Math.round(8f * scale()));
        Font font = nameFont(true);
        FontMetrics fm = g.getFontMetrics(font);
        int pillPad = Math.round(9f * scale());
        int gap = Math.max(8, Math.round(14f * scale()));
        int sum = 0;
        int[] labelWidths = new int[PHASES.length];
        for (int i = 0; i < PHASES.length; i++) {
            labelWidths[i] = fm.stringWidth(LABELS_ES[i]);
            sum += labelWidths[i] + 2 * pillPad;
        }
        int total = sum + gap * (PHASES.length - 1);
        if (total <= w - 2 * pad) {
            int x = (w - total) / 2;
            for (int i = 0; i < PHASES.length; i++) {
                phaseLeft[i] = x;
                phaseRight[i] = x + labelWidths[i] + 2 * pillPad;
                x = phaseRight[i] + gap;
            }
        } else {
            int cellWidth = Math.max(1, (w - 2 * pad) / PHASES.length);
            for (int i = 0; i < PHASES.length; i++) {
                phaseLeft[i] = pad + i * cellWidth;
                phaseRight[i] = phaseLeft[i] + cellWidth;
            }
        }
        phaseLayoutReady = true;
    }

    private int indexAt(int x) {
        int width = getWidth();
        if (width <= 0 || getHeight() <= 0) {
            return -1;
        }
        if (!phaseLayoutReady) {
            int padX = Math.max(4, Math.round(8f * scale()));
            int cellWidth = Math.max(1, (width - 2 * padX) / PHASES.length);
            if (x < padX || x >= padX + cellWidth * PHASES.length) {
                return -1;
            }
            return Math.min(PHASES.length - 1, (x - padX) / cellWidth);
        }
        for (int i = 0; i < PHASES.length; i++) {
            if (x >= phaseLeft[i] && x < phaseRight[i]) {
                return i;
            }
        }
        return -1;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            ThemePalette p = palette();
            int arc = Math.max(8, Math.round(14f * scale()));
            g.setColor(p.surface);
            g.fillRoundRect(0, 0, w - 1, h - 1, arc, arc);
            g.setColor(p.border);
            g.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);
            if (compact) {
                paintCompact(g, p, w, h);
            } else {
                paintFull(g, p, w, h);
            }
        } finally {
            g.dispose();
        }
    }

    private void paintFull(Graphics2D g, ThemePalette p, int w, int h) {
        layoutPhaseCells(g, w);
        int dotsArea = Math.round(12f * scale());
        int nameCenterY = Math.max(0, (h - dotsArea) / 2);
        int dotY = h - Math.max(6, Math.round(8f * scale()));

        // v40: rail de progreso del turno (fases pasadas en acento tenue).
        int trackStart = (phaseLeft[0] + phaseRight[0]) / 2;
        int trackEnd = (phaseLeft[PHASES.length - 1] + phaseRight[PHASES.length - 1]) / 2;
        g.setStroke(new BasicStroke(Math.max(1f, 2f * scale()), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(p.borderSubtle);
        g.drawLine(trackStart, dotY, trackEnd, dotY);
        int activeCenter = (phaseLeft[activeIndex] + phaseRight[activeIndex]) / 2;
        g.setColor(ThemePalette.alpha(p.accent, activeIndex == 0 ? 40 : 110));
        g.drawLine(trackStart, dotY, activeCenter, dotY);
        g.setStroke(new BasicStroke(1f));

        for (int i = 0; i < PHASES.length; i++) {
            int cellLeft = phaseLeft[i];
            int cellRight = phaseRight[i];
            int cellWidth = cellRight - cellLeft;
            int cx = cellLeft + cellWidth / 2;
            boolean active = i == activeIndex;
            boolean skip = skipTargets.contains(i);
            boolean passed = i < activeIndex;

            if (i == hoverIndex && !active) {
                int hoverArc = Math.max(6, Math.round(10f * scale()));
                g.setColor(ThemePalette.alpha(p.text, 12));
                g.fillRoundRect(cellLeft + 2, Math.max(2, nameCenterY - Math.round(16f * scale())),
                        cellWidth - 4, Math.round(32f * scale()), hoverArc, hoverArc);
            }

            Font font = nameFont(active);
            String label = LABELS_ES[i];
            int maxWidth = Math.max(28, cellWidth - Math.round(14f * scale()));
            FontMetrics fm = g.getFontMetrics(font);
            while (fm.stringWidth(label) > maxWidth && font.getSize2D() > 9.5f) {
                font = font.deriveFont(font.getSize2D() - 0.5f);
                fm = g.getFontMetrics(font);
            }
            int textWidth = fm.stringWidth(label);
            int textHeight = fm.getAscent() + fm.getDescent();
            int baseline = nameCenterY + (fm.getAscent() - fm.getDescent()) / 2;

            int pillPadX = Math.round(9f * scale());
            int pillPadY = Math.max(2, Math.round(4f * scale()));
            int pillX = cx - textWidth / 2 - pillPadX;
            int pillY = baseline - fm.getAscent() - pillPadY;
            int pillW = textWidth + pillPadX * 2;
            int pillH = textHeight + pillPadY * 2;

            if (active) {
                g.setColor(p.accentSoft);
                g.fillRoundRect(pillX, pillY, pillW, pillH, pillH, pillH);
                g.setColor(p.accent);
                g.setStroke(new BasicStroke(Math.max(1f, 1.1f * scale())));
            } else if (skip) {
                g.setColor(p.success);
                g.setStroke(new BasicStroke(Math.max(1f, 1.2f * scale()), BasicStroke.CAP_ROUND,
                        BasicStroke.JOIN_ROUND, 1f, new float[]{Math.max(2f, 3f * scale()), Math.max(2f, 3f * scale())},
                        0f));
            }
            if (active || skip) {
                g.drawRoundRect(pillX, pillY, pillW, pillH + 1, pillH, pillH);
            }
            g.setStroke(new BasicStroke(1f));

            Color fg;
            if (active) {
                fg = p.text;
            } else if (skip) {
                fg = p.success;
            } else if (passed) {
                fg = ThemePalette.alpha(p.textMuted, 200);
            } else {
                fg = ThemePalette.alpha(p.textMuted, 150);
            }
            g.setColor(fg);
            g.setFont(font);
            g.drawString(label, cx - textWidth / 2, baseline);

            if (i == COMBAT_INDEX) {
                int dotRadius = Math.max(1, Math.round(1.7f * scale()));
                int gap = Math.max(2, Math.round(3.2f * scale()));
                int total = COMBAT_STEPS_ES.length * (dotRadius * 2) + (COMBAT_STEPS_ES.length - 1) * gap;
                int dotX = cx - total / 2 + dotRadius;
                for (int d = 0; d < COMBAT_STEPS_ES.length; d++) {
                    boolean current = active && d == combatStep;
                    boolean done = (active && d < combatStep) || (passed && d <= 4);
                    if (current) {
                        g.setColor(p.accent);
                    } else if (done) {
                        g.setColor(ThemePalette.alpha(p.textMuted, 170));
                    } else {
                        g.setColor(p.border);
                    }
                    int radius = current ? dotRadius + Math.max(1, Math.round(1f * scale())) : dotRadius;
                    g.fillOval(dotX - radius, dotY - radius, radius * 2, radius * 2);
                    if (current) {
                        g.setColor(ThemePalette.alpha(p.accent, 90));
                        g.setStroke(new BasicStroke(Math.max(1f, 1f * scale())));
                        g.drawOval(dotX - radius - 2, dotY - radius - 2, (radius + 2) * 2, (radius + 2) * 2);
                        g.setStroke(new BasicStroke(1f));
                    }
                    dotX += dotRadius * 2 + gap;
                }
            } else {
                int dotRadius = Math.max(2, Math.round(2.6f * scale()));
                if (active) {
                    g.setColor(p.accent);
                } else if (skip) {
                    g.setColor(p.success);
                } else if (passed) {
                    g.setColor(ThemePalette.alpha(p.textMuted, 170));
                } else {
                    g.setColor(p.border);
                }
                g.fillOval(cx - dotRadius, dotY - dotRadius, dotRadius * 2, dotRadius * 2);
            }
        }
    }
    private void paintCompact(Graphics2D g, ThemePalette p, int w, int h) {
        int padX = Math.max(8, Math.round(12f * scale()));
        Font font = nameFont(true);
        String label = LABELS_ES[activeIndex];
        if (activeIndex == COMBAT_INDEX && combatStep >= 0 && combatStep < COMBAT_STEPS_ES.length) {
            label = label + " · " + COMBAT_STEPS_ES[combatStep];
        }
        FontMetrics fm = g.getFontMetrics(font);
        if (fm.stringWidth(label) > w - 2 * padX) {
            while (fm.stringWidth(label) > w - 2 * padX && font.getSize2D() > 10f) {
                font = font.deriveFont(font.getSize2D() - 0.5f);
                fm = g.getFontMetrics(font);
            }
        }
        int baseline = h / 2 + (fm.getAscent() - fm.getDescent()) / 2;
        int textWidth = fm.stringWidth(label);
        int pillX = padX - Math.round(6f * scale());
        int pillY = Math.max(2, baseline - fm.getAscent() - Math.round(3f * scale()));
        int pillH = fm.getAscent() + fm.getDescent() + Math.max(4, Math.round(6f * scale()));
        g.setColor(p.accentSoft);
        g.fillRoundRect(pillX, pillY, textWidth + Math.round(12f * scale()), pillH, pillH, pillH);
        g.setColor(p.accent);
        g.drawRoundRect(pillX, pillY, textWidth + Math.round(12f * scale()), pillH, pillH, pillH);
        g.setColor(p.text);
        g.setFont(font);
        g.drawString(label, padX, baseline);

        int dotRadius = Math.max(1, Math.round(1.6f * scale()));
        int gap = Math.max(2, Math.round(3f * scale()));
        int total = PHASES.length * (dotRadius * 2) + (PHASES.length - 1) * gap;
        int dotX = w - padX - total + dotRadius;
        for (int i = 0; i < PHASES.length; i++) {
            if (i == activeIndex) {
                g.setColor(p.accent);
            } else if (skipTargets.contains(i)) {
                g.setColor(p.success);
            } else if (i < activeIndex) {
                g.setColor(ThemePalette.alpha(p.textMuted, 180));
            } else {
                g.setColor(p.border);
            }
            g.fillOval(dotX - dotRadius, h / 2 - dotRadius, dotRadius * 2, dotRadius * 2);
            dotX += dotRadius * 2 + gap;
        }
    }

    /** Helper de preview/tests: paleta fija. */
    public static Supplier<ThemePalette> fixedPalette(final ThemePalette palette) {
        return new Supplier<ThemePalette>() {
            @Override
            public ThemePalette get() {
                return palette;
            }
        };
    }

    /** Helper de preview/tests: tema fijo. */
    public static Supplier<ThemePalette> themePalette(final ThemeType theme) {
        return new Supplier<ThemePalette>() {
            @Override
            public ThemePalette get() {
                return ThemePalette.of(theme);
            }
        };
    }
}
