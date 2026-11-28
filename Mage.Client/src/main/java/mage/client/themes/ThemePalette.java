package mage.client.themes;

import java.awt.Color;

/**
 * v40: capa de tokens semanticos de color para la UI v2.
 *
 * <p>Los temas existentes ({@link ThemeType}) se mantienen intactos: este adaptador
 * deriva de ellos un conjunto pequeno y estable de tokens (fondo, superficie, borde,
 * texto, acento, estados) para que las pantallas nuevas no vuelvan a inventar colores.
 * Los valores historicos se conservan en los temas claros, asi que activar la UI v2
 * no cambia el aspecto de por si.</p>
 */
public final class ThemePalette {

    public final Color bg;
    public final Color surface;
    public final Color surfaceElevated;
    public final Color border;
    public final Color borderSubtle;
    public final Color text;
    public final Color textMuted;
    public final Color accent;
    public final Color accentSoft;
    public final Color success;
    public final Color warning;
    public final Color danger;
    public final Color info;
    public final Color overlay;
    public final Color focus;

    private ThemePalette(Color bg, Color surface, Color surfaceElevated, Color border, Color borderSubtle,
                         Color text, Color textMuted, Color accent, Color accentSoft, Color success,
                         Color warning, Color danger, Color info, Color overlay, Color focus) {
        this.bg = bg;
        this.surface = surface;
        this.surfaceElevated = surfaceElevated;
        this.border = border;
        this.borderSubtle = borderSubtle;
        this.text = text;
        this.textMuted = textMuted;
        this.accent = accent;
        this.accentSoft = accentSoft;
        this.success = success;
        this.warning = warning;
        this.danger = danger;
        this.info = info;
        this.overlay = overlay;
        this.focus = focus;
    }

    /** Paleta oscura «Slate arcano» (la de la UI v2). */
    public static ThemePalette dark() {
        Color bg = new Color(0x12, 0x16, 0x1F);
        Color surface = new Color(0x1B, 0x21, 0x30);
        Color accent = new Color(0x5B, 0x8D, 0xEF);
        return new ThemePalette(
                bg,
                surface,
                new Color(0x23, 0x2A, 0x3B),
                new Color(0x2F, 0x37, 0x50),
                new Color(0x23, 0x2A, 0x38),
                new Color(0xE6, 0xE9, 0xF2),
                new Color(0x9A, 0xA3, 0xB8),
                accent,
                alpha(accent, 42),
                new Color(0x2E, 0xCC, 0x8F),
                new Color(0xE0, 0xA8, 0x3A),
                new Color(0xE5, 0x48, 0x4D),
                new Color(0x4F, 0xB3, 0xD9),
                new Color(0, 0, 0, 150),
                accent);
    }

    /** Paleta clara historica (equivalente al tema Default). */
    public static ThemePalette light() {
        Color bg = new Color(0xD6, 0xD9, 0xDF);
        Color surface = Color.WHITE;
        Color accent = new Color(0x33, 0x62, 0x8C);
        return new ThemePalette(
                bg,
                surface,
                new Color(0xFA, 0xFA, 0xFA),
                new Color(0xA9, 0xB0, 0xBE),
                new Color(0xC8, 0xC8, 0xC8),
                new Color(0x19, 0x19, 0x19),
                new Color(0x5A, 0x5A, 0x5A),
                accent,
                alpha(accent, 36),
                new Color(0x0E, 0x8F, 0x5C),
                new Color(0xB4, 0x53, 0x09),
                new Color(0xB9, 0x1C, 0x1C),
                new Color(0x0E, 0x74, 0x90),
                new Color(0, 0, 0, 90),
                accent);
    }

    /**
     * Deriva los tokens del tema activo. Los temas oscuros reciben un acento legible
     * (el color base Nimbus de Carbon Fiber, por ejemplo, es casi negro).
     */
    public static ThemePalette of(ThemeType theme) {
        if (theme == null) {
            theme = ThemeType.DEFAULT;
        }
        if (theme == ThemeType.SLATE_ARCANO) {
            return dark();
        }
        boolean dark = theme.isDarkTheme();
        Color bg = safe(theme.getControl(), dark ? new Color(0x1B, 0x21, 0x30) : new Color(0xD6, 0xD9, 0xDF));
        Color surface = safe(theme.getNimbusLightBackground(), dark ? new Color(0x23, 0x2A, 0x3B) : Color.WHITE);
        Color border = safe(theme.getNimbusBlueGrey(), new Color(0x2F, 0x37, 0x50));
        Color text = safe(theme.getTextColor(), dark ? new Color(0xE6, 0xE9, 0xF2) : Color.BLACK);
        Color accent = dark ? new Color(0x5B, 0x8D, 0xEF) : safe(theme.getNimbusBase(), new Color(0x33, 0x62, 0x8C));
        return new ThemePalette(
                bg,
                surface,
                mix(surface, dark ? Color.WHITE : Color.BLACK, dark ? 0.06f : 0.02f),
                border,
                mix(border, bg, 0.55f),
                text,
                mix(text, bg, 0.45f),
                accent,
                alpha(accent, 42),
                dark ? new Color(0x2E, 0xCC, 0x8F) : new Color(0x0E, 0x8F, 0x5C),
                dark ? new Color(0xE0, 0xA8, 0x3A) : new Color(0xB4, 0x53, 0x09),
                dark ? new Color(0xE5, 0x48, 0x4D) : new Color(0xB9, 0x1C, 0x1C),
                dark ? new Color(0x4F, 0xB3, 0xD9) : new Color(0x0E, 0x74, 0x90),
                new Color(0, 0, 0, dark ? 150 : 90),
                accent);
    }

    public static Color alpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(),
                Math.max(0, Math.min(255, alpha)));
    }

    /** Mezcla {@code a} hacia {@code b} con el factor {@code f} (0 = a, 1 = b). */
    public static Color mix(Color a, Color b, float f) {
        float t = Math.max(0f, Math.min(1f, f));
        return new Color(
                Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t),
                Math.round(a.getAlpha() + (b.getAlpha() - a.getAlpha()) * t));
    }

    private static Color safe(Color color, Color fallback) {
        return color != null ? color : fallback;
    }
}
