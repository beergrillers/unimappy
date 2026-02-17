package change.it.controller;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.scene.control.ComboBox;
import javafx.scene.control.CheckBox;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Button;
import javafx.application.Platform;
import change.it.view.ViewDispatcher;
import change.it.view.ViewException;
import change.it.util.ThemeManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import change.it.util.SettingsManager;

/**
 * Controller for the settings view of UniMappy.
 * Manages theme selection, visibility options for points of interest and roads,
 * default route preference, and navigation controls.
 */
public class SettingsController implements Initializable, DataInitializable<Object> {
    /** ComboBox for theme selection. */
    @FXML
    private ComboBox<String> themeComboBox;
    /** CheckBox for showing restaurants. */
    @FXML
    private CheckBox showRestaurantsCheck;
    /** CheckBox for showing hotels. */
    @FXML
    private CheckBox showHotelsCheck;
    /** CheckBox for showing gas stations. */
    @FXML
    private CheckBox showGasStationsCheck;
    /** CheckBox for showing all roads. */
    @FXML
    private CheckBox showAllRoadsCheck;
    /** ToggleGroup for default route options. */
    @FXML
    private ToggleGroup defaultRouteOptionsGroup;
    /** RadioButton for fastest route option. */
    @FXML
    private RadioButton fastestRouteRadio;
    /** RadioButton for shortest route option. */
    @FXML
    private RadioButton shortestRouteRadio;
    /** RadioButton for avoid tolls option. */
    @FXML
    private RadioButton avoidTollsRadio;
    /** Button to go back. */
    @FXML
    private Button backButton;

    /**
     * Initializes the settings view by populating UI components,
     * loading saved preferences, applying the theme, and setting listeners.
     *
     * @param url            the location used to resolve relative paths
     * @param resourceBundle the resources used to localize the root object
     */
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Populate ComboBox of themes
        themeComboBox.getItems().addAll("Chiaro", "Scuro", "Sistema");

        // Load saved preferences (simulated)
        loadPreferences();

        // Apply theme on startup
        Platform.runLater(() -> {
            if (themeComboBox.getScene() != null) {
                ThemeManager.getInstance().applyThemeToScene(themeComboBox.getScene());
            }
        });

        // Adds listeners for automatic saving
        addListeners();
    }

    /**
     * Adds listeners to UI controls to automatically update settings
     * and save preferences when values change.
     */
    private void addListeners() {
        // Listener for theme change
        themeComboBox.setOnAction(e -> {
            ThemeManager.getInstance().setTheme(themeComboBox.getValue());
            savePreferences();
        });

        // Listeners for checkboxes
        showRestaurantsCheck.selectedProperty().addListener((obs, oldVal, newVal) -> {
            SettingsManager.getInstance().showRestaurantsProperty().set(newVal);
            savePreferences();
        });
        showHotelsCheck.selectedProperty().addListener((obs, oldVal, newVal) -> {
            SettingsManager.getInstance().showHotelsProperty().set(newVal);
            savePreferences();
        });
        showGasStationsCheck.selectedProperty().addListener((obs, oldVal, newVal) -> {
            SettingsManager.getInstance().showGasStationsProperty().set(newVal);
            savePreferences();
        });
        showAllRoadsCheck.selectedProperty().addListener((obs, oldVal, newVal) -> {
            SettingsManager.getInstance().showAllRoadsProperty().set(newVal);
            savePreferences();
        });

        // Listener for radio buttons
        defaultRouteOptionsGroup.selectedToggleProperty().addListener((obs, oldVal, newVal) -> savePreferences());
    }

    /**
     * Loads user preferences into the UI components.
     * Retrieves values from ThemeManager and SettingsManager.
     */
    private void loadPreferences() {
        // In a real app, these values would be loaded from a config file.
        ThemeManager themeManager = ThemeManager.getInstance();
        String savedTheme = themeManager.getCurrentTheme();
        themeComboBox.setValue(savedTheme);

        SettingsManager settingsManager = SettingsManager.getInstance();
        showRestaurantsCheck.setSelected(settingsManager.isShowRestaurants());
        showHotelsCheck.setSelected(settingsManager.isShowHotels());
        showGasStationsCheck.setSelected(settingsManager.isShowGasStations());
        fastestRouteRadio.setSelected(true); // Valore di default
        showAllRoadsCheck.setSelected(SettingsManager.getInstance().isShowAllRoads());
    }

    /**
     * Saves current preferences by printing them to the console.
     * In a real application, this would persist settings to storage.
     */
    private void savePreferences() {
        // Logic to print settings
        System.out.println("--- Impostazioni salvate automaticamente ---");

        // The settings are already updated in the listeners via SettingsManager

        System.out.println("Mostra Ristoranti: " + SettingsManager.getInstance().isShowRestaurants());
        System.out.println("Mostra Hotel: " + SettingsManager.getInstance().isShowHotels());
        System.out.println("Mostra Stazioni di Servizio: " + SettingsManager.getInstance().isShowGasStations());
        System.out.println("Mostra tutte le strade: " + SettingsManager.getInstance().isShowAllRoads());

        boolean showRestaurants = showRestaurantsCheck.isSelected();
        boolean showHotels = showHotelsCheck.isSelected();
        boolean showGasStations = showGasStationsCheck.isSelected();
        boolean showAllRoads = showAllRoadsCheck.isSelected();

        RadioButton selectedRadio = (RadioButton) defaultRouteOptionsGroup.getSelectedToggle();
        String defaultRouteOption = "Nessuna selezione";
        if (selectedRadio != null) {
            defaultRouteOption = selectedRadio.getText();
        }

        System.out.println("Tema: " + themeComboBox.getValue());
        System.out.println("Mostra Ristoranti: " + showRestaurants);
        System.out.println("Mostra Hotel: " + showHotels);
        System.out.println("Mostra Stazioni di Servizio: " + showGasStations);
        System.out.println("Mostra tutte le strade: " + showAllRoads);
        System.out.println("Opzione percorso predefinita: " + defaultRouteOption);
        System.out.println("------------------------------------");
    }

    /**
     * Initializes data for this view. Not used for settings.
     *
     * @param data initialization data (ignored)
     */
    @Override
    public void initializeData(Object data) {
    }

    /**
     * Handles the action to navigate back to the home view.
     *
     * @param event the action event triggered by the UI
     */
    @FXML
    private void handleBackToHome(ActionEvent event) {
        ViewDispatcher viewDispatcher = ViewDispatcher.getInstance();
        try {
            viewDispatcher.homeView();
        } catch (ViewException e) {
            e.printStackTrace();
        }
    }

    /**
     * Handles the action to navigate back to the map view.
     *
     * @param event the action event triggered by the UI
     */
    @FXML
    private void handleBackToMap(ActionEvent event) {
        ViewDispatcher viewDispatcher = ViewDispatcher.getInstance();
        try {
            viewDispatcher.backToMap();
        } catch (ViewException e) {
            e.printStackTrace();
        }
    }
}
