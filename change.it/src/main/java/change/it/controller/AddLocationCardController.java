package change.it.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;

import change.it.service.LocationService;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

public class AddLocationCardController {
    // Callback invoked when a location is successfully saved
    private java.util.function.Consumer<String> onLocationSaved;
    // Campi per supporto al trascinamento
    @FXML
    private javafx.scene.layout.VBox cardRoot;
    private double mouseAnchorX;
    private double mouseAnchorY;

    /**
     * Sets a callback to be invoked when a location is successfully saved or updated.
     * @param listener Consumer<String> che riceve "add" o "update"
     */
    public void setOnLocationSaved(java.util.function.Consumer<String> listener) {
        this.onLocationSaved = listener;
    }
    @FXML
    private TextField locationNameField;
    @FXML
    private TextField latitudeField;
    @FXML
    private TextField longitudeField;
    @FXML
    private Button cancelButton;
    @FXML
    private Button saveButton;

    @FXML
    public void initialize() {
        saveButton.setOnAction(e -> handleSave());
        //clear error highlight on edit
        latitudeField.textProperty().addListener((obs, oldVal, newVal) -> latitudeField.getStyleClass().remove("error"));
        longitudeField.textProperty().addListener((obs, oldVal, newVal) -> longitudeField.getStyleClass().remove("error"));
        locationNameField.textProperty().addListener((obs, oldVal, newVal) -> locationNameField.getStyleClass().remove("error"));

        // Drag & drop come AddConnectionCardController
        if (cardRoot != null) {
            cardRoot.setPickOnBounds(true);
            cardRoot.setOnMousePressed(event -> {
                mouseAnchorX = event.getSceneX() - cardRoot.getTranslateX();
                mouseAnchorY = event.getSceneY() - cardRoot.getTranslateY();
                event.consume();
            });
            cardRoot.setOnMouseDragged(event -> {
                cardRoot.setTranslateX(event.getSceneX() - mouseAnchorX);
                cardRoot.setTranslateY(event.getSceneY() - mouseAnchorY);
                event.consume();
            });
        }
    }

    private void handleSave() {
        String name = locationNameField.getText().trim();
        String latStr = latitudeField.getText().trim();
        String lonStr = longitudeField.getText().trim();
        boolean valid = true;
        double lat = 0, lon = 0;
        if (name.isEmpty()) {
            locationNameField.getStyleClass().add("error");
            valid = false;
        }
        try {
            lat = Double.parseDouble(latStr);
            if (!LocationService.isValidLatitude(lat)) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            latitudeField.getStyleClass().add("error");
            valid = false;
        }
        try {
            lon = Double.parseDouble(lonStr);
            if (!LocationService.isValidLongitude(lon)) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            longitudeField.getStyleClass().add("error");
            valid = false;
        }
        if (!valid) {
            showError("Per favore inserisci dati validi.\nLatitudine [-90,90], Longitudine [-180,180].");
            return;
        }
        try {
            LocationService service = new LocationService();
            boolean updated = service.addOrUpdateLocation(name, lat, lon);
            // Notify parent via callback
            if (onLocationSaved != null) {
                onLocationSaved.accept(updated ? "update" : "add");
            }
        } catch (Exception ex) {
            showError("Errore durante il salvataggio: " + ex.getMessage());
        }
    }

    private void showError(String msg) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Errore");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        // Set the owner to the card's window so it appears in front
        if (saveButton != null && saveButton.getScene() != null) {
            alert.initOwner(saveButton.getScene().getWindow());
        }
        alert.showAndWait();
    }
}
