package com.smartfilemanager.ui.preview;

import javafx.scene.Scene;

public final class CSSManager {

    public enum Theme {
        DARK_BLUE("Dark Blue", "/css/styles.css"),
        LIGHT("Light Mode", "/css/styles-light.css"),
        DRACULA("Dracula", "/css/styles-dracula.css");

        private final String displayName;
        private final String path;

        Theme(String displayName, String path) {
            this.displayName = displayName;
            this.path = path;
        }

        public String getPath() {
            return path;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    private static Theme currentTheme = Theme.DARK_BLUE;

    private CSSManager() {}

    public static void apply(Scene scene, Theme theme) {
        scene.getStylesheets().setAll(
            CSSManager.class.getResource(theme.getPath()).toExternalForm()
        );
        currentTheme = theme;
    }

    public static Theme getCurrentTheme() {
        return currentTheme;
    }
}
