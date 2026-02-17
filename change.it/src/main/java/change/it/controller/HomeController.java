package change.it.controller;

import java.net.URL;
import java.util.ResourceBundle;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.application.Platform;
import change.it.view.ViewDispatcher;
import change.it.view.ViewException;
import change.it.util.ThemeManager;

/**
 * Controller for the home view of UniMappy.
 * Handles initialization, welcome message, map loading, and settings.
 */
public class HomeController implements Initializable, DataInitializable<Void> {

    @FXML
    private Label benvenutoLabel;

    @FXML
    private Button loadMapButton;

    @FXML
    private Button openSettings;

    @FXML
    private ImageView logoImageView;

    /**
     * Initializes the home view, sets the logo image, and applies the current
     * theme.
     *
     * @param url            the location used to resolve relative paths for the
     *                       root object
     * @param resourceBundle the resources used to localize the root object
     */
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Set logo image programmatically for best compatibility
        if (logoImageView != null) {
            try {
                logoImageView.setImage(
                        new javafx.scene.image.Image(getClass().getResourceAsStream("/viste/icons/unimappy_logo.png")));
            } catch (Exception e) {
                System.out.println("Logo image not found: //viste/icons/unimappy_logo.png");
            }
        }

        // Applica il tema corrente alla schermata home
        Platform.runLater(() -> {
            ThemeManager themeManager = ThemeManager.getInstance();
            if (logoImageView != null && logoImageView.getScene() != null) {
                themeManager.applyThemeToScene(logoImageView.getScene());
            }
        });
    }

    /**
     * Sets the welcome message in the home view.
     */
    public void benvenuto() {
        StringBuilder testo = new StringBuilder();
        testo.append("Benvenuto");
        benvenutoLabel.setText(testo.toString());
    }

    /**
     * Loads the default map view.
     * Triggered by the corresponding FXML button.
     */
    @FXML
    private void loadDefaultMap() {
        System.out.println("Caricamento mappa di default...");
        ViewDispatcher viewDispatcher = ViewDispatcher.getInstance();
        try {
            viewDispatcher.map();
        } catch (ViewException e) {
            e.printStackTrace();
        }
    }

    /**
     * Opens the settings view.
     * Triggered by the corresponding FXML button.
     */
    @FXML
    private void handleSettings() {
        System.out.println("Aprendo impostazioni...");
        ViewDispatcher viewDispatcher = ViewDispatcher.getInstance();
        try {
            viewDispatcher.settings();
        } catch (ViewException e) {
            e.printStackTrace();
        }
    }

    /**
     * Closes the application.
     * Triggered by the corresponding FXML button.
     */
    @FXML
    private void handleClose() {
        Platform.exit();
    }

    /**
     * Initializes data for the home view. No data needed for this view.
     *
     * @param data not used
     */
    @Override
    public void initializeData(Void data) {
        // Non sono necessari dati per questa vista
    }

}
