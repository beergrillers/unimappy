package change.it.util;

import java.util.prefs.Preferences;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Singleton class for managing application theme (light, dark, system) and
 * applying it to all windows.
 */
public class ThemeManager {
    /** Singleton instance. */
    private static ThemeManager instance;
    /** Preferences key for theme. */
    private static final String PREFS_KEY = "theme";
    /** Default theme name. */
    private static final String DEFAULT_THEME = "Sistema";
    /** Currently selected theme. */
    private String currentTheme;

    private ThemeManager() {
        // Carica il tema salvato
        Preferences prefs = Preferences.userNodeForPackage(ThemeManager.class);
        currentTheme = prefs.get(PREFS_KEY, DEFAULT_THEME);
    }

    /**
     * Returns the singleton instance of ThemeManager.
     *
     * @return the singleton instance
     */
    public static ThemeManager getInstance() {
        if (instance == null) {
            instance = new ThemeManager();
        }
        return instance;
    }

    /**
     * Returns the current theme name.
     *
     * @return the current theme ("Chiaro", "Scuro", or "Sistema")
     */
    public String getCurrentTheme() {
        return currentTheme;
    }

    /**
     * Sets the current theme and applies it to all open windows.
     *
     * @param theme the theme to set ("Chiaro", "Scuro", or "Sistema")
     */
    public void setTheme(String theme) {
        this.currentTheme = theme;

        // Save preference
        Preferences prefs = Preferences.userNodeForPackage(ThemeManager.class);
        prefs.put(PREFS_KEY, theme);

        // Apply the theme to all open windows
        applyThemeToAllWindows();
    }

    /**
     * Applies the current theme to the given JavaFX Scene.
     *
     * @param scene the JavaFX Scene to apply the theme to
     */
    public void applyThemeToScene(Scene scene) {
        if (scene == null)
            return;

        // Remove all previous themes
        scene.getStylesheets().removeIf(s -> s.contains("light-theme.css") || s.contains("dark-theme.css"));

        // Determine which theme to apply
        String themeFile = getThemeFile(currentTheme);

        // Apply the theme
        scene.getStylesheets().add(getClass().getResource(themeFile).toExternalForm());
        scene.getRoot().applyCss();
    }

    private void applyThemeToAllWindows() {
        Stage.getWindows().forEach(window -> {
            if (window.getScene() != null) {
                applyThemeToScene(window.getScene());
            }
        });
    }

    private String getThemeFile(String theme) {
        switch (theme) {
            case "Chiaro":
                return "/viste/light-theme.css";
            case "Scuro":
                return "/viste/dark-theme.css";
            case "Sistema":
            default:
                if (isSystemDarkTheme()) {
                    return "/viste/dark-theme.css";
                } else {
                    return "/viste/light-theme.css";
                }
        }
    }

    /**
     * Checks if the current theme is dark.
     *
     * @return true if the current theme is dark, false otherwise
     */
    public boolean isDarkTheme() {
        if ("Scuro".equals(currentTheme)) {
            return true;
        }
        if ("Sistema".equals(currentTheme)) {
            return isSystemDarkTheme();
        }
        return false;
    }

    /**
     * Checks if the system is currently using a dark theme.
     *
     * @return true if the system is in dark mode, false otherwise
     */
    private boolean isSystemDarkTheme() {
        String os = System.getProperty("os.name").toLowerCase();
        try {
            if (os.contains("mac")) {
                Process proc = Runtime.getRuntime()
                        .exec(new String[] { "defaults", "read", "-g", "AppleInterfaceStyle" });
                java.io.BufferedReader reader = new java.io.BufferedReader(
                        new java.io.InputStreamReader(proc.getInputStream()));
                String result = reader.readLine();
                return result != null && result.equalsIgnoreCase("Dark");
            } else if (os.contains("win")) {
                Process proc = Runtime.getRuntime()
                        .exec(new String[] { "reg", "query",
                                "HKEY_CURRENT_USER\\Software\\Microsoft\\Windows\\CurrentVersion\\Themes\\Personalize",
                                "/v", "AppsUseLightTheme" });
                java.io.BufferedReader reader = new java.io.BufferedReader(
                        new java.io.InputStreamReader(proc.getInputStream()));
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.contains("AppsUseLightTheme")) {
                        String[] parts = line.trim().split("    ");
                        String value = parts[parts.length - 1].trim();
                        return value.equals("0x0"); // 0 = dark, 1 = light
                    }
                }
            }
        } catch (Exception e) {
        }
        return false;
    }
}
