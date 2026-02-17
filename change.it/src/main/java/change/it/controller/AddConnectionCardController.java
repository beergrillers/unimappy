package change.it.controller;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Controller for the add connection card overlay.
 * Manages UI elements for creating or updating a connection, including drag
 * behavior and form fields.
 */
public class AddConnectionCardController {
    /** Root VBox of the card overlay. */
    @FXML
    private VBox cardRoot;
    /** Callback invoked when a connection is successfully saved. */
    private java.util.function.Consumer<String> onConnectionSaved;
    /** Mouse anchor X for drag support. */
    private double mouseAnchorX;
    /** Mouse anchor Y for drag support. */
    private double mouseAnchorY;
    /** ComboBox for selecting start location. */
    @FXML
    private ComboBox<String> startLocationComboBox;
    /** ComboBox for selecting end location. */
    @FXML
    private ComboBox<String> endLocationComboBox;
    /** ComboBox for selecting connection type. */
    @FXML
    private ComboBox<String> typeComboBox;
    /** TextField for distance input. */
    @FXML
    private TextField distanceField;
    /** TextField for speed limit input. */
    @FXML
    private TextField speedLimitField;
    /** TextField for extra input. */
    @FXML
    private TextField extraField;
    /** Button to save the connection. */
    @FXML
    private Button saveButton;
    /** Button to cancel the operation. */
    @FXML
    private Button cancelButton;
    /** HBox for buttons. */
    @FXML
    private HBox buttonBox;
    /** TextField for connection name. */
    @FXML
    private TextField nameField;
    /** TextField for toll cost. */
    @FXML
    private TextField tollCostField;
    /** TextField for dual carriageway km. */
    @FXML
    private TextField dualCarriagewayKmField;
    /** TextField for traffic lights. */
    @FXML
    private TextField semaforiField;
    /** TextField for ticket cost. */
    @FXML
    private TextField ticketCostField;
    /** HBox for toll cost field. */
    @FXML
    private HBox tollCostBox;
    /** HBox for dual carriageway km field. */
    @FXML
    private HBox dualCarriagewayKmBox;
    /** HBox for traffic lights field. */
    @FXML
    private HBox semaforiBox;
    /** HBox for ticket cost field. */
    @FXML
    private HBox ticketCostBox;

    /**
     * Initializes the add connection card: sets up dragging, populates type and
     * location fields,
     * and configures the save button action.
     */
    @FXML
    public void initialize() {
        // Prevent events from passing to the background and enable pickOnBounds
        cardRoot.setPickOnBounds(true);
        // Enable card dragging using "translate"
        cardRoot.setOnMousePressed(event -> {
            mouseAnchorX = event.getSceneX() - cardRoot.getTranslateX();
            mouseAnchorY = event.getSceneY() - cardRoot.getTranslateY();
            event.consume(); // block propagation
        });
        cardRoot.setOnMouseDragged(event -> {
            cardRoot.setTranslateX(event.getSceneX() - mouseAnchorX);
            cardRoot.setTranslateY(event.getSceneY() - mouseAnchorY);
            event.consume(); // block propagation
        });

        typeComboBox.getItems().addAll("Autostrada", "Superstrada", "StradaStatale", "Traghetto");
        // Populate city names from map data
        java.util.List<String> cityNames = change.it.util.MapDataLoader.getCityNames();
        startLocationComboBox.getItems().addAll(cityNames);
        endLocationComboBox.getItems().addAll(cityNames);

        // Show/hide extra fields based on type selection
        typeComboBox.valueProperty().addListener((obs, oldType, newType) -> {
            tollCostBox.setVisible("Autostrada".equals(newType));
            tollCostBox.setManaged("Autostrada".equals(newType));
            dualCarriagewayKmBox.setVisible("Superstrada".equals(newType));
            dualCarriagewayKmBox.setManaged("Superstrada".equals(newType));
            semaforiBox.setVisible("StradaStatale".equals(newType));
            semaforiBox.setManaged("StradaStatale".equals(newType));
            ticketCostBox.setVisible("Traghetto".equals(newType));
            ticketCostBox.setManaged("Traghetto".equals(newType));
        });
        // Handler for saving
        saveButton.setOnAction(e -> {
            try {
                String type = typeComboBox.getValue();
                String name = nameField.getText();
                String start = startLocationComboBox.getValue();
                String end = endLocationComboBox.getValue();
                double distance = Double.parseDouble(distanceField.getText());
                int speedLimit = Integer.parseInt(speedLimitField.getText());
                Double tollCost = tollCostBox.isVisible() ? Double.parseDouble(tollCostField.getText()) : null;
                Integer dualKm = dualCarriagewayKmBox.isVisible() ? Integer.parseInt(dualCarriagewayKmField.getText())
                        : null;
                Integer semafori = semaforiBox.isVisible() ? Integer.parseInt(semaforiField.getText()) : null;
                Double ticketCost = ticketCostBox.isVisible() ? Double.parseDouble(ticketCostField.getText()) : null;
                // Save or update
                change.it.service.ConnectionService service = new change.it.service.ConnectionService();
                boolean updated = service.addOrUpdateConnection(type, name, start, end, distance, speedLimit, tollCost,
                        dualKm, semafori, ticketCost);
                // Close overlay
                javafx.scene.layout.Pane parent = (javafx.scene.layout.Pane) cardRoot.getParent();
                parent.getChildren().remove(cardRoot);
                // Notify listener of successful save or update
                if (onConnectionSaved != null) {
                    onConnectionSaved.accept(updated ? "update" : "add");
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                // Show error popup
            }
        });
    }

    /**
     * Sets a callback to be invoked when a connection is successfully saved or
     * updated.
     * 
     * @param listener Consumer<String> che riceve "add" o "update"
     */
    public void setOnConnectionSaved(java.util.function.Consumer<String> listener) {
        this.onConnectionSaved = listener;
    }
}
