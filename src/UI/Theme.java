package UI;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

/**
 * Colors for the light and dark theme. Everything in the UI asks Theme, so
 * switching is instant.
 */
public final class Theme {
        private Theme() {
        }

        public static boolean dark = false;

        static final Color[] GROUPS = {
                        new Color(0x7c5cff), new Color(0xff5c8a), new Color(0x22d3ee), new Color(0xffb020),
                        new Color(0x34d399), new Color(0x60a5fa), new Color(0xf472b6), new Color(0xa3e635) };

        static Color bg() {
                return dark ? new Color(0x0b0e14) : new Color(0xf3f5fa);
        }

        public static Color surface() {
                return dark ? new Color(0x121722) : new Color(0xffffff);
        }

        static Color surface2() {
                return dark ? new Color(0x1a2030) : new Color(0xeef1f8);
        }

        public static Color border() {
                return dark ? new Color(0x232a3b) : new Color(0xe1e5ef);
        }

        public static Color text() {
                return dark ? new Color(0xe8ebf2) : new Color(0x1b2130);
        }

        public static Color muted() {
                return dark ? new Color(0x8b94a8) : new Color(0x66708a);
        }

        public static Color accent() {
                return dark ? new Color(0x7c5cff) : new Color(0x6d4aff);
        }

        public static Color cyan() {
                return dark ? new Color(0x22d3ee) : new Color(0x06b6d4);
        }

        public static Color pink() {
                return dark ? new Color(0xff5c8a) : new Color(0xf43f6e);
        }

        public static Color alpha(Color c, int a) {
                return new Color(c.getRed(), c.getGreen(), c.getBlue(), a);
        }

        public static Color mix(Color a, Color b, double t) {
                return new Color((int) (a.getRed() + (b.getRed() - a.getRed()) * t),
                                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));
        }

        /** sets the look and feel and the $App.* colors used by the style strings. */
        public static void install() {
                FlatLaf.setGlobalExtraDefaults(dark
                                ? Map.of("@background", "#0b0e14", "@foreground", "#e8ebf2", "@accentColor", "#7c5cff",
                                                "@componentBackground", "#171c28", "@buttonBackground", "#1a2030",
                                                "@menuBackground", "#0f131c")
                                : Map.of("@background", "#f3f5fa", "@foreground", "#1b2130", "@accentColor", "#6d4aff",
                                                "@componentBackground", "#ffffff", "@buttonBackground", "#eef1f8",
                                                "@menuBackground", "#ffffff"));
                FlatLaf.setup(dark ? new FlatDarkLaf() : new FlatLightLaf());

                UIManager.put("App.accent", accent());
                UIManager.put("App.accentHover", mix(accent(), Color.WHITE, 0.15));
                UIManager.put("App.accentPressed", mix(accent(), Color.BLACK, 0.15));
                UIManager.put("App.surface", surface());
                UIManager.put("App.surface2", surface2());
                UIManager.put("App.border", border());
                UIManager.put("App.muted", muted());
                UIManager.put("App.text", text());
                UIManager.put("App.selection", mix(surface(), accent(), dark ? 0.28 : 0.14));

                UIManager.put("Button.arc", 14);
                UIManager.put("Component.arc", 14);
                UIManager.put("TextComponent.arc", 14);
                UIManager.put("ScrollBar.thumbArc", 999);
                UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
                UIManager.put("ScrollBar.trackArc", 999);
                UIManager.put("ScrollBar.width", 10);
                UIManager.put("Table.gridColor", border());
        }

        // ---- style strings (use the $App.* keys, so they follow the theme) ----
        public static final String PRIMARY = "arc:14; margin:9,14,9,14; background:$App.accent; foreground:#ffffff; borderWidth:0; "
                        + "focusWidth:0; hoverBackground:$App.accentHover; pressedBackground:$App.accentPressed; font:bold";
        public static final String GHOST = "arc:14; margin:9,14,9,14; background:$App.surface2; borderColor:$App.border; "
                        + "focusWidth:0; hoverBackground:$App.border; pressedBackground:$App.border";
        static final String TOOL = "arc:12; margin:5,11,5,11; background:$App.surface2; borderColor:$App.border; focusWidth:0; "
                        + "hoverBackground:$App.border; selectedBackground:$App.accent; selectedForeground:#ffffff; font:-1";
        static final String TABLE = "showHorizontalLines:true; cellFocusColor:null; selectionBackground:$App.selection; "
                        + "selectionForeground:$App.text; selectionInactiveBackground:$App.selection; selectionInactiveForeground:$App.text";
        static final String TABLE_HEADER = "height:34; background:$App.surface; foreground:$App.muted; font:bold -1; "
                        + "separatorColor:$App.surface; bottomSeparatorColor:$App.border";
}
