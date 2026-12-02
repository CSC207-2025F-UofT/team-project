package view;

import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.UIDefaults;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.UIResource;
import javax.swing.table.JTableHeader;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Manages application-wide font scaling (A- / A+ / Reset Default) across all Swing components
 * and UIManager defaults for accessibility, integrated with the native OS top menu bar.
 */
public class FontScaleManager {
    public static final double DEFAULT_SCALE = 1.0;
    public static final double MIN_SCALE = 0.75;
    public static final double MAX_SCALE = 1.75;
    public static final double SCALE_STEP = 0.125;

    private double currentScale = DEFAULT_SCALE;
    private final Map<Component, Float> baseFontSizes = new WeakHashMap<>();
    private final Map<JTable, Integer> baseTableRowHeights = new WeakHashMap<>();
    private final Map<Object, UiDefaultFontEntry> baseUiDefaultFonts = new LinkedHashMap<>();
    private final List<Runnable> scaleListeners = new ArrayList<>();

    /**
     * Call at the very start of {@code main(String[] args)} (before creating any Swing components)
     * so macOS places the {@link JMenuBar} in the native top screen menu bar.
     */
    public static void configureNativeMenuBar(String appName) {
        System.setProperty("apple.laf.useScreenMenuBar", "true");
        if (appName != null && !appName.trim().isEmpty()) {
            System.setProperty("apple.awt.application.name", appName.trim());
        }
    }

    /**
     * Enables the native OS Look and Feel (required on macOS for {@code apple.laf.useScreenMenuBar}).
     */
    public static void installSystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default Swing look and feel.
        }
    }

    public double getCurrentScale() {
        return currentScale;
    }

    public int getScalePercentage() {
        return (int) Math.round(currentScale * 100.0);
    }

    public boolean canIncrease() {
        return currentScale + 1e-6 < MAX_SCALE;
    }

    public boolean canDecrease() {
        return currentScale - 1e-6 > MIN_SCALE;
    }

    public void increaseFontSize(Container... roots) {
        setScale(currentScale + SCALE_STEP, roots);
    }

    public void decreaseFontSize(Container... roots) {
        setScale(currentScale - SCALE_STEP, roots);
    }

    public void resetDefaultFontSize(Container... roots) {
        setScale(DEFAULT_SCALE, roots);
    }

    public void setScale(double newScale, Container... roots) {
        double clamped = Math.max(MIN_SCALE, Math.min(MAX_SCALE, newScale));
        this.currentScale = clamped;

        applyToUiDefaults(clamped);

        if (roots != null && roots.length > 0) {
            for (Container root : roots) {
                if (root != null) {
                    applyToComponentTree(root, clamped);
                }
            }
        } else {
            for (Window window : Window.getWindows()) {
                if (window.isDisplayable()) {
                    applyToComponentTree(window, clamped);
                }
            }
        }

        notifyListeners();
    }

    /**
     * Applies the current scale to a component subtree (useful when dynamically adding new panels).
     */
    public void applyCurrentScale(Component root) {
        if (root != null) {
            applyToComponentTree(root, currentScale);
        }
    }

    /**
     * Builds a pure standard JMenuBar (containing only JMenus so macOS renders it natively in the
     * top screen menu bar) with Settings -> A+, A-, and Reset Default.
     */
    public JMenuBar createMenuBar(Container root) {
        JMenuBar menuBar = new JMenuBar();
        menuBar.add(createSettingsMenu(root));
        return menuBar;
    }

    /**
     * Builds a "Settings" JMenu with font size controls (A+ / A- / Reset Default) and shortcuts.
     */
    public JMenu createSettingsMenu(Container root) {
        int shortcutMask = getMenuShortcutMaskSafe();
        JMenu menu = new JMenu("Settings");

        JMenuItem currentSizeItem = new JMenuItem("Font Size: " + getScalePercentage() + "%");
        currentSizeItem.setEnabled(false);

        JMenuItem increaseItem = new JMenuItem("A+  Increase Font Size");
        increaseItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_EQUALS, shortcutMask));
        increaseItem.addActionListener(e -> increaseFontSize(root));

        JMenuItem decreaseItem = new JMenuItem("A-  Decrease Font Size");
        decreaseItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_MINUS, shortcutMask));
        decreaseItem.addActionListener(e -> decreaseFontSize(root));

        JMenuItem resetItem = new JMenuItem("Reset Default (100%)");
        resetItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_0, shortcutMask));
        resetItem.addActionListener(e -> resetDefaultFontSize(root));

        Runnable syncMenuItems = () -> {
            currentSizeItem.setText("Font Size: " + getScalePercentage() + "%");
            increaseItem.setEnabled(canIncrease());
            decreaseItem.setEnabled(canDecrease());
            resetItem.setEnabled(Math.abs(currentScale - DEFAULT_SCALE) > 1e-6);
        };
        scaleListeners.add(syncMenuItems);
        syncMenuItems.run();

        menu.add(currentSizeItem);
        menu.addSeparator();
        menu.add(increaseItem);
        menu.add(decreaseItem);
        menu.addSeparator();
        menu.add(resetItem);
        return menu;
    }

    private void applyToComponentTree(Component component, double scale) {
        Font font = component.getFont();
        if (font != null) {
            Float baseSize = baseFontSizes.computeIfAbsent(
                    component,
                    c -> font instanceof ScaledFont ? ((ScaledFont) font).getBaseSize() : font.getSize2D());
            float targetSize = Math.max(8f, (float) (baseSize * scale));
            Font derived = font.deriveFont(targetSize);
            component.setFont(font instanceof UIResource ? new ScaledFontUIResource(derived, baseSize) : derived);
        }

        if (component instanceof JTable) {
            JTable table = (JTable) component;
            int baseHeight = baseTableRowHeights.computeIfAbsent(table, JTable::getRowHeight);
            table.setRowHeight(Math.max(18, (int) Math.round(baseHeight * scale)));
            JTableHeader header = table.getTableHeader();
            if (header != null) {
                applyToComponentTree(header, scale);
            }
        }

        if (component instanceof JMenu) {
            JMenu menu = (JMenu) component;
            for (int i = 0; i < menu.getItemCount(); i++) {
                JMenuItem item = menu.getItem(i);
                if (item != null) {
                    applyToComponentTree(item, scale);
                }
            }
        }

        if (component instanceof JScrollPane) {
            JScrollPane scrollPane = (JScrollPane) component;
            if (scrollPane.getViewport() != null && scrollPane.getViewport().getView() != null) {
                applyToComponentTree(scrollPane.getViewport().getView(), scale);
            }
        }

        if (component instanceof Container) {
            Container container = (Container) component;
            for (Component child : container.getComponents()) {
                applyToComponentTree(child, scale);
            }
        }

        component.revalidate();
        component.repaint();
    }

    private void applyToUiDefaults(double scale) {
        UIDefaults defaults = UIManager.getDefaults();
        UIDefaults lafDefaults = UIManager.getLookAndFeelDefaults();

        if (Math.abs(scale - DEFAULT_SCALE) < 1e-6) {
            for (Map.Entry<Object, UiDefaultFontEntry> entry : baseUiDefaultFonts.entrySet()) {
                UiDefaultFontEntry info = entry.getValue();
                UIManager.put(entry.getKey(), info.originallyUserOverride ? info.originalFont : null);
            }
            baseUiDefaultFonts.clear();
            return;
        }

        Set<Object> keys = collectUiDefaultFontKeys(defaults, lafDefaults);
        for (Object key : keys) {
            UiDefaultFontEntry info = baseUiDefaultFonts.get(key);
            if (info == null) {
                Font currentFont = UIManager.getFont(key);
                if (currentFont == null) {
                    continue;
                }
                Font lafFont = lafDefaults != null ? lafDefaults.getFont(key) : null;
                boolean fromScaledManager = currentFont instanceof ScaledFont;
                Font originalFont = (fromScaledManager && lafFont != null) ? lafFont : currentFont;
                float baseSize = fromScaledManager
                        ? ((ScaledFont) currentFont).getBaseSize()
                        : currentFont.getSize2D();
                boolean originallyUserOverride = !fromScaledManager
                        && (lafFont == null || !lafFont.equals(currentFont));
                boolean uiResource = originalFont instanceof UIResource;
                info = new UiDefaultFontEntry(originalFont, baseSize, originallyUserOverride, uiResource);
                baseUiDefaultFonts.put(key, info);
            }

            float targetSize = Math.max(8f, (float) (info.baseSize * scale));
            Font scaled = info.originalFont.deriveFont(targetSize);
            UIManager.put(key, info.uiResource
                    ? new ScaledFontUIResource(scaled, info.baseSize)
                    : new ScaledDerivedFont(scaled, info.baseSize));
        }
    }

    private Set<Object> collectUiDefaultFontKeys(UIDefaults defaults, UIDefaults lafDefaults) {
        Set<Object> keys = new LinkedHashSet<>(baseUiDefaultFonts.keySet());
        if (lafDefaults != null) {
            for (Map.Entry<Object, Object> entry : new ArrayList<>(lafDefaults.entrySet())) {
                Object key = entry.getKey();
                if (entry.getValue() instanceof Font || isFontKey(key)) {
                    keys.add(key);
                }
            }
        }
        Enumeration<Object> defaultKeys = defaults.keys();
        while (defaultKeys.hasMoreElements()) {
            Object key = defaultKeys.nextElement();
            if (isFontKey(key)) {
                keys.add(key);
            }
        }
        for (Map.Entry<Object, Object> entry : new ArrayList<>(defaults.entrySet())) {
            Object key = entry.getKey();
            if (entry.getValue() instanceof Font || isFontKey(key)) {
                keys.add(key);
            }
        }
        return keys;
    }

    private static boolean isFontKey(Object key) {
        return key instanceof String && ((String) key).toLowerCase(Locale.ROOT).contains("font");
    }

    private interface ScaledFont {
        float getBaseSize();
    }

    private static final class ScaledFontUIResource extends FontUIResource implements ScaledFont {
        private final float baseSize;

        ScaledFontUIResource(Font font, float baseSize) {
            super(font);
            this.baseSize = baseSize;
        }

        @Override
        public float getBaseSize() {
            return baseSize;
        }

        @Override
        public Font deriveFont(int style) {
            return new ScaledDerivedFont(super.deriveFont(style), baseSize);
        }
    }

    private static final class ScaledDerivedFont extends Font implements ScaledFont {
        private final float baseSize;

        ScaledDerivedFont(Font font, float baseSize) {
            super(font);
            this.baseSize = baseSize;
        }

        @Override
        public float getBaseSize() {
            return baseSize;
        }

        @Override
        public Font deriveFont(int style) {
            return new ScaledDerivedFont(super.deriveFont(style), baseSize);
        }
    }

    private static final class UiDefaultFontEntry {
        final Font originalFont;
        final float baseSize;
        final boolean originallyUserOverride;
        final boolean uiResource;

        UiDefaultFontEntry(Font originalFont, float baseSize,
                           boolean originallyUserOverride, boolean uiResource) {
            this.originalFont = originalFont;
            this.baseSize = baseSize;
            this.originallyUserOverride = originallyUserOverride;
            this.uiResource = uiResource;
        }
    }

    private void notifyListeners() {
        for (Runnable listener : scaleListeners) {
            listener.run();
        }
    }

    private static int getMenuShortcutMaskSafe() {
        try {
            return Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
        } catch (Exception ex) {
            return KeyEvent.CTRL_DOWN_MASK;
        }
    }
}
