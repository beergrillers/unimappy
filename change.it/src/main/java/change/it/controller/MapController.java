package change.it.controller;

import java.util.Map;
import java.util.HashMap;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.List;
import java.util.ArrayList;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ScrollPane;
import javafx.scene.web.WebView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.image.ImageView;
import javafx.scene.image.Image;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.animation.TranslateTransition;
import javafx.util.Duration;

import com.fasterxml.jackson.databind.JsonNode;

import change.it.view.ViewDispatcher;
import change.it.view.ViewException;
import change.it.util.TooltipFormatter;
import change.it.util.MapPanZoomHelper;
import change.it.util.MapOverlayDrawer;
import change.it.util.MapDataLoader;
import change.it.util.RouteBuilder;
import change.it.util.SettingsManager;
import change.it.util.ThemeManager;
import javafx.scene.control.Label;
import javafx.animation.PauseTransition;
import change.it.util.LocationInvalidException;
import change.it.util.SameCityException;
import change.it.util.RouteNotFoundException;
import change.it.util.MapGeometryUtils;

import change.it.domain.Connection;
import change.it.domain.Location;
import change.it.domain.Route;

/**
 * Controller for the map view of UniMappy.
 * Manages map display, data loading, routing, and user interactions.
 */
public class MapController implements Initializable, DataInitializable<Void> {
    // Precise SVG coordinates for main cities
    private static final Map<String, double[]> CITY_SVG_COORDS = new HashMap<>();
    static {
        CITY_SVG_COORDS.put("Milano", new double[] { 315, 170 });
        CITY_SVG_COORDS.put("Torino", new double[] { 205, 217 });
        CITY_SVG_COORDS.put("Genova", new double[] { 290, 266 });
        CITY_SVG_COORDS.put("Bologna", new double[] { 423, 276 });
        CITY_SVG_COORDS.put("Firenze", new double[] { 424, 333 });
        CITY_SVG_COORDS.put("Roma", new double[] { 490, 470 });
        CITY_SVG_COORDS.put("Napoli", new double[] { 604, 555 });
        CITY_SVG_COORDS.put("Venezia", new double[] { 481, 182 });
        CITY_SVG_COORDS.put("Bari", new double[] { 752, 533 });
        CITY_SVG_COORDS.put("L'Aquila", new double[] { 556, 444 });
        CITY_SVG_COORDS.put("Perugia", new double[] { 490, 380 });
        CITY_SVG_COORDS.put("Ancona", new double[] { 555, 337 });
        CITY_SVG_COORDS.put("Palermo", new double[] { 545, 758 });
        CITY_SVG_COORDS.put("Catanzaro", new double[] { 735, 708 });
        CITY_SVG_COORDS.put("Campobasso", new double[] { 622, 496 });
        CITY_SVG_COORDS.put("Potenza", new double[] { 551, 416 });
        CITY_SVG_COORDS.put("Trieste", new double[] { 434, 16 });
        CITY_SVG_COORDS.put("Trento", new double[] { 264, -47 });
        CITY_SVG_COORDS.put("Aosta", new double[] { 40, 5 });
        CITY_SVG_COORDS.put("Cagliari", new double[] { 160, 526 });
    }

    @Override
    public void initializeData(Void data) {
    }

    @FXML
    private Button backButton;
    @FXML
    private WebView mapWebView;
    @FXML
    private Pane overlayPane;
    @FXML
    private StackPane mapStackPane;
    @FXML
    private ComboBox<String> startComboBox;
    @FXML
    private ComboBox<String> endComboBox;
    @FXML
    private Button routeButton;
    @FXML
    private ImageView logoImageView;
    @FXML
    private VBox routePanel;
    @FXML
    private Button closeRoutePanelBtn;
    private javafx.scene.control.Label routeLabel;
    @FXML
    private javafx.scene.control.Label PercorsoNonTrovatoLabel;
    /**
     * Label shown when a route is found.
     */
    @FXML
    private javafx.scene.control.Label PercorsoTrovatoLabel;
    /**
     * Button to add a new connection.
     */
    @FXML
    private Button addConnectionButton;
    /**
     * Button to open the settings view.
     */
    @FXML
    private Button settingsButton;
    /**
     * Label for showing connection status messages.
     */
    @FXML
    private Label connectionStatusLabel;

/**
 * List of location nodes loaded from the map data.
 */
private List<JsonNode> locations = new ArrayList<>();
/**
 * Root node of the loaded map JSON.
 */
private JsonNode rootNode;
/**
 * Utility for loading and parsing map data.
 */
private MapDataLoader mapDataLoader = new MapDataLoader();
/**
 * Singleton for managing application settings.
 */
private SettingsManager settingsManager = SettingsManager.getInstance();
/**
 * Stores last start city to rebuild the options list when returning from details.
 */
private String lastStartCity;
/**
 * Stores last end city to rebuild the options list when returning from details.
 */
private String lastEndCity;
/**
 * Option currently shown in details.
 */
private String currentOptionName;

    /**
     * Initializes the map view: sets up logo, loads map data, configures UI
     * interactions,
     * and applies the current theme.
     *
     * @param location  URL used to resolve relative paths
     * @param resources resources used to localize the root object
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Set logo image programmatically for best compatibility
        if (logoImageView != null) {
            try {
                logoImageView.setImage(
                        new javafx.scene.image.Image(getClass().getResourceAsStream("/viste/icons/unimappy_logo.png")));
            } catch (Exception e) {
                System.out.println("Logo image not found: /viste/icons/unimappy_logo.png");
            }
        }

        try {
            rootNode = mapDataLoader.loadMapData();
            // Calibrate geo-to-pixel conversion using cities with both x/y and lat/lon
            MapGeometryUtils.calibrateFromMap(rootNode);
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Applies the current theme to the map screen
        javafx.application.Platform.runLater(() -> {
            ThemeManager themeManager = ThemeManager.getInstance();
            if (logoImageView != null && logoImageView.getScene() != null) {
                themeManager.applyThemeToScene(logoImageView.getScene());
            }
        });

        MapPanZoomHelper.setup(mapStackPane, this::onMapResize);
        // Disables pan/zoom interactions on the map
        mapStackPane.setOnMousePressed(event -> event.consume());
        mapStackPane.setOnMouseDragged(event -> event.consume());
        mapStackPane.setOnScroll(event -> event.consume());

        if (mapStackPane != null && mapStackPane.getWidth() > 10 && mapStackPane.getHeight() > 10) {
            loadAndDrawMap();
        } else {
            mapStackPane.widthProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal.doubleValue() > 10 && mapStackPane.getHeight() > 10) {
                    loadAndDrawMap();
                }
            });
            mapStackPane.heightProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal.doubleValue() > 10 && mapStackPane.getWidth() > 10) {
                    loadAndDrawMap();
                }
            });
        }

        settingsManager.showAllRoadsProperty().addListener((obs, oldVal, newVal) -> {
            loadAndDrawMap();
        });

        settingsManager.showHotelsProperty().addListener((obs, old, a) -> loadAndDrawMap());
        settingsManager.showRestaurantsProperty().addListener((obs, old, a) -> loadAndDrawMap());
        settingsManager.showGasStationsProperty().addListener((obs, old, a) -> loadAndDrawMap());

        // Populates the ComboBox with cities
        List<String> cityNames = new ArrayList<>();
        if (rootNode != null && rootNode.has("locations")) {
            for (JsonNode loc : rootNode.get("locations")) {
                cityNames.add(loc.get("name").asText());
            }
        }
        startComboBox.setEditable(false);
        endComboBox.setEditable(false);
        javafx.collections.ObservableList<String> observableCityNames = javafx.collections.FXCollections
                .observableArrayList(cityNames);
        startComboBox.setItems(observableCityNames);
        endComboBox.setItems(observableCityNames);

        if (closeRoutePanelBtn != null && routePanel != null) {
            closeRoutePanelBtn.setOnAction(e -> hideRoutePanelAnimated());
        }
    }

    /**
     * Callback for container resize: fits map to container and redraws.
     */
    private void onMapResize() {
        fitMapToContainer();
        loadAndDrawMap();
    }

    /**
     * Scales and centers the map to fit its container.
     */
    private void fitMapToContainer() {
        double fitScale = getFitScale();
        mapStackPane.setScaleX(fitScale);
        mapStackPane.setScaleY(fitScale);
        centerMap();
    }

    /**
     * Calculates the appropriate scale factor to fit the SVG map inside the pane.
     *
     * @return scale factor
     */
    private double getFitScale() {
        double paneW = mapStackPane.getWidth();
        double paneH = mapStackPane.getHeight();
        double svgW = 1000.0, svgH = 1000.0;

        double scale = Math.min(paneW / svgW, paneH / svgH);
        return Math.max(scale, 0.9);
    }

    /**
     * Centers the map by resetting translations.
     */
    private void centerMap() {
        mapStackPane.setTranslateX(0);
        mapStackPane.setTranslateY(0);
    }

    /**
     * Loads the SVG map content and draws overlays including cities and routes.
     */
    private void loadAndDrawMap() {
        if (mapWebView != null) {
            try {
                String svgPath = getClass().getResource("/viste/italy_map.svg").toExternalForm();
                String bgColor = ThemeManager.getInstance().isDarkTheme() ? "#2d2d2d" : "#eef2f9";
                mapWebView.getEngine()
                        .loadContent("<html><body style='margin:0;padding:0;background-color:" + bgColor
                                + ";'><img id='svgmap' src='" + svgPath
                                + "' style='width:100%;height:100%;object-fit:contain;'/></body></html>");
            } catch (Exception e) {
                mapWebView.getEngine().loadContent("<html><body>Errore caricamento mappa SVG</body></html>");
            }
        }
        MapOverlayDrawer.drawOverlay(
                overlayPane,
                rootNode,
                mapStackPane,
                CITY_SVG_COORDS,
                loc -> TooltipFormatter.buildTooltipText(loc, rootNode),
                (cityName, screenX, screenY) -> showCityContextMenu(cityName, screenX, screenY),
                settingsManager.isShowAllRoads());
    }

    // Maintains reference to the currently open ContextMenu
    private javafx.scene.control.ContextMenu activeContextMenu;

    /**
     * Shows a context menu for a city with options to set as start or end.
     *
     * @param cityName name of the city
     * @param screenX  x-coordinate for menu placement
     * @param screenY  y-coordinate for menu placement
     */
    private void showCityContextMenu(String cityName, double screenX, double screenY) {
        // Close the active menu if it exists
        if (activeContextMenu != null) {
            activeContextMenu.hide();
        }
        javafx.scene.control.ContextMenu menu = new javafx.scene.control.ContextMenu();
        javafx.scene.control.MenuItem setStart = new javafx.scene.control.MenuItem("Imposta come partenza");
        javafx.scene.control.MenuItem setEnd = new javafx.scene.control.MenuItem("Imposta come arrivo");
        setStart.setOnAction(e -> {
            startComboBox.setValue(cityName);
            startComboBox.getEditor().setText(cityName);
            startComboBox.getSelectionModel().select(cityName);
            startComboBox.hide();
            menu.hide();
            activeContextMenu = null;
        });
        setEnd.setOnAction(e -> {
            endComboBox.setValue(cityName);
            endComboBox.getEditor().setText(cityName);
            endComboBox.getSelectionModel().select(cityName);
            endComboBox.hide();
            menu.hide();
            activeContextMenu = null;
        });
        menu.getItems().addAll(setStart, setEnd);
        menu.setOnHidden(e -> activeContextMenu = null);
        menu.show(mapStackPane, screenX, screenY);
        activeContextMenu = menu;
    }

    /**
     * Navigates back to the home view.
     */
    @FXML
    private void handleBack() {
        ViewDispatcher viewDispatcher = ViewDispatcher.getInstance();
        try {
            viewDispatcher.homeView();
        } catch (ViewException e) {
            e.printStackTrace();
        }
    }

    /**
     * Toggles visibility of route found/not found labels.
     *
     * @param t true if route found, false otherwise
     */
    private void PercorsoTrovato(boolean t) {
        PercorsoTrovatoLabel.setVisible(t);
        PercorsoTrovatoLabel.setManaged(t);
        PercorsoNonTrovatoLabel.setVisible(!t);
        PercorsoNonTrovatoLabel.setManaged(!t);
    }

    /**
     * Displays an error panel when selected locations are invalid.
     */
    private void LocationInvalid() {
        HBox closeButton = new HBox(8);
        closeButton.setAlignment(javafx.geometry.Pos.TOP_RIGHT);
        closeButton.getChildren().add(closeRoutePanelBtn);

        HBox messaggioBox = new HBox(8);
        messaggioBox.setAlignment(javafx.geometry.Pos.CENTER);

        ImageView leftIcon = new ImageView(new Image(getClass().getResourceAsStream("/viste/icons/remove.png")));
        leftIcon.setFitWidth(24);
        leftIcon.setFitHeight(24);

        javafx.scene.control.Label msgLabel = new javafx.scene.control.Label("Percorso non trovato");
        msgLabel.setStyle("-fx-font-size: 16; -fx-font-weight: bold; -fx-text-fill: #c0392b;");

        ImageView rightIcon = new ImageView(new Image(getClass().getResourceAsStream("/viste/icons/remove.png")));
        rightIcon.setFitWidth(24);
        rightIcon.setFitHeight(24);

        messaggioBox.getChildren().addAll(leftIcon, msgLabel, rightIcon);

        routeLabel.setText("\nSeleziona due città valide \n");
        routePanel.getChildren().clear();
        routePanel.getChildren().add(closeButton);
        routePanel.getChildren().addAll(messaggioBox, routeLabel);
        showRoutePanelAnimated();
        return;
    }

    /**
     * Displays an error panel when no route exists between the two cities.
     */
    private void NoRouteFound() {
        HBox closeButton = new HBox(8);
        closeButton.setAlignment(javafx.geometry.Pos.TOP_RIGHT);
        closeButton.getChildren().add(closeRoutePanelBtn);

        HBox messaggioBox = new HBox(8);
        messaggioBox.setAlignment(javafx.geometry.Pos.CENTER);

        ImageView leftIcon = new ImageView(new Image(getClass().getResourceAsStream("/viste/icons/remove.png")));
        leftIcon.setFitWidth(24);
        leftIcon.setFitHeight(24);

        javafx.scene.control.Label msgLabel = new javafx.scene.control.Label("Percorso non trovato");
        msgLabel.setStyle("-fx-font-size: 16; -fx-font-weight: bold; -fx-text-fill: #c0392b;");

        ImageView rightIcon = new ImageView(new Image(getClass().getResourceAsStream("/viste/icons/remove.png")));
        rightIcon.setFitWidth(24);
        rightIcon.setFitHeight(24);

        messaggioBox.getChildren().addAll(leftIcon, msgLabel, rightIcon);

        routeLabel.setText("\nNon ci sono strade che collegano le due citta\n");

        routePanel.getChildren().clear();
        routePanel.getChildren().add(closeButton);
        routePanel.getChildren().addAll(messaggioBox, routeLabel);
        showRoutePanelAnimated();
    }

    /**
     * Displays an error panel when start and end cities are the same.
     */
    private void SameCity() {
        HBox closeButton = new HBox(8);
        closeButton.setAlignment(javafx.geometry.Pos.TOP_RIGHT);
        closeButton.getChildren().add(closeRoutePanelBtn);

        HBox messaggioBox = new HBox(8);
        messaggioBox.setAlignment(javafx.geometry.Pos.CENTER);

        ImageView leftIcon = new ImageView(new Image(getClass().getResourceAsStream("/viste/icons/remove.png")));
        leftIcon.setFitWidth(24);
        leftIcon.setFitHeight(24);

        javafx.scene.control.Label msgLabel = new javafx.scene.control.Label("Percorso non trovato");
        msgLabel.setStyle("-fx-font-size: 16; -fx-font-weight: bold; -fx-text-fill: #c0392b;");

        ImageView rightIcon = new ImageView(new Image(getClass().getResourceAsStream("/viste/icons/remove.png")));
        rightIcon.setFitWidth(24);
        rightIcon.setFitHeight(24);

        messaggioBox.getChildren().addAll(leftIcon, msgLabel, rightIcon);

        routeLabel.setText("\nSeleziona due città diverse per calcolare un percorso.\n");

        routePanel.getChildren().clear();
        routePanel.getChildren().add(closeButton);
        routePanel.getChildren().addAll(messaggioBox, routeLabel);
        showRoutePanelAnimated();
    }

    /**
     * Handles route calculation based on selected route options.
     */
    @FXML
    private void handleRouteCalculation() {
        lastStartCity = startComboBox.getValue();
        lastEndCity = endComboBox.getValue();
        RouteBuilder baseBuilder = new RouteBuilder();
        try { baseBuilder.findRoute(lastStartCity, lastEndCity, c -> c.getDistance()); }
        catch (LocationInvalidException e){ PercorsoTrovato(false); LocationInvalid(); return; }
        catch (SameCityException e){ PercorsoTrovato(false); SameCity(); return; }
        catch (RouteNotFoundException e){ PercorsoTrovato(false); NoRouteFound(); return; }
        showRouteOptions(lastStartCity, lastEndCity);
    }

    /**
     * Shows the list of three route options (avoid tolls / fastest / shortest).
     *
     * @param startCity name of the start city
     * @param endCity name of the end city
     */
    private void showRouteOptions(String startCity, String endCity){
        routePanel.getChildren().clear();
        HBox topBar = new HBox();
        topBar.setAlignment(javafx.geometry.Pos.TOP_RIGHT);
        topBar.getChildren().add(closeRoutePanelBtn);
        javafx.scene.control.Label titolo = new javafx.scene.control.Label("Opzioni di percorso");
        titolo.setStyle("-fx-font-weight: bold; -fx-font-size: 18;");
        VBox headerBox = new VBox(8, topBar, titolo);
        routePanel.getChildren().add(headerBox);

        VBox optionsBox = new VBox(12); optionsBox.setFillWidth(true);
        class RouteOption { String nome; java.util.function.Function<Connection, Double> weightFn; String descr; }
        List<RouteOption> optionDefs = new ArrayList<>();
        RouteOption avoid = new RouteOption(); avoid.nome = "Evita pedaggi"; avoid.descr = "Percorso senza pedaggi se possibile"; avoid.weightFn = conn -> conn.getTollCost() > 0 ? Double.POSITIVE_INFINITY : conn.getDistance();
        RouteOption fastest = new RouteOption(); fastest.nome = "Più veloce"; fastest.descr = "Minimizza il tempo di viaggio"; fastest.weightFn = conn -> conn.getDistance() / conn.getSpeedLimit();
        RouteOption shortest = new RouteOption(); shortest.nome = "Più corta"; shortest.descr = "Minimizza la distanza"; shortest.weightFn = Connection::getDistance;
        optionDefs.add(avoid); optionDefs.add(fastest); optionDefs.add(shortest);
    for (RouteOption def : optionDefs) {
            VBox card = new VBox(6); card.getStyleClass().add("route-option-card");
            HBox header = new HBox(8); header.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            ImageView icon = new ImageView(); icon.setFitWidth(28); icon.setFitHeight(28);
            if ("Evita pedaggi".equals(def.nome)) icon.setImage(new Image(getClass().getResourceAsStream("/viste/icons/bill.png")));
            else if ("Più veloce".equals(def.nome)) icon.setImage(new Image(getClass().getResourceAsStream("/viste/icons/clock.png")));
            else icon.setImage(new Image(getClass().getResourceAsStream("/viste/icons/highway.png")));
            VBox textBox = new VBox(2);
            javafx.scene.control.Label nameLbl = new javafx.scene.control.Label(def.nome); nameLbl.getStyleClass().add("route-option-title");
            javafx.scene.control.Label descLbl = new javafx.scene.control.Label(def.descr); descLbl.getStyleClass().add("route-option-desc");
            textBox.getChildren().addAll(nameLbl, descLbl); header.getChildren().addAll(icon, textBox);
            Button dettagliBtn = new Button("Dettagli"); dettagliBtn.getStyleClass().addAll("secondary-button","route-option-button");
            RouteBuilder builder = new RouteBuilder(); Route route = null; Map<String,Object> info = null; Map<String,Connection> usedConn = null; boolean ok = true; String errore = null;
            try { route = builder.findRoute(startCity, endCity, def.weightFn::apply); }
            catch (RouteNotFoundException e) { ok = false; errore = "Nessun percorso"; }
            catch (Exception e) { ok = false; errore = "Errore"; }
            if (ok && route != null) { info = builder.getPercorsoInfo(route); usedConn = builder.getLastUsedConnection(); }
            javafx.scene.control.Label summary = new javafx.scene.control.Label();
            if (ok && info != null) summary.setText(String.format("Distanza %.1f km · Tempo %.1f h · Pedaggi €%.2f", info.get("distanzaTotale"), info.get("tempoTotale"), info.get("costoPedaggi")));
            else { summary.setText(errore); summary.setStyle("-fx-text-fill: #c0392b;"); dettagliBtn.setDisable(true);} summary.setWrapText(true);
            Map<String,Object> finalInfo = info; Route finalRoute = route; Map<String,Connection> finalUsedConn = usedConn;
            dettagliBtn.setOnAction(ev -> {
                if (finalInfo != null) {
                    for (javafx.scene.Node n : optionsBox.getChildren()) n.getStyleClass().remove("selected");
                    card.getStyleClass().add("selected");
                    showRouteInPanel(finalInfo);
                    if (finalRoute != null && !finalRoute.getConnections().isEmpty()) {
                        loadAndDrawMap();
                        List<Location> routeLocations = new ArrayList<>();
                        for (Connection c : finalRoute.getConnections()) routeLocations.add(c.getStart());
                        routeLocations.add(finalRoute.getConnections().get(finalRoute.getConnections().size()-1).getEnd());
                        MapOverlayDrawer.drawRoute(overlayPane, routeLocations, finalUsedConn, rootNode, mapStackPane, CITY_SVG_COORDS);
                    }
                }
            });
            card.getChildren().addAll(header, summary, dettagliBtn); card.setOnMouseClicked(e -> { if (!dettagliBtn.isDisabled()) dettagliBtn.fire(); });
            // Se stiamo tornando alle opzioni evidenzia quella corrente
            if (currentOptionName != null && currentOptionName.equals(def.nome)) {
                card.getStyleClass().add("selected");
            }
            optionsBox.getChildren().add(card);
        }
        ScrollPane scrollPane = new ScrollPane(optionsBox); scrollPane.setFitToWidth(true); scrollPane.setPrefViewportHeight(500); scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        routePanel.getChildren().add(scrollPane); PercorsoTrovato(true); showRoutePanelAnimated();
    }


    /**
     * Displays route details and path in the side panel.
     *
     * @param info map containing route information
     */
    @SuppressWarnings("unchecked")
    private void showRouteInPanel(Map<String, Object> info) {
        routePanel.getChildren().clear();

        // Titolo con icona percorso
        HBox titoloBox = new HBox(8);
        ImageView percorsoIcon = new ImageView(
                new Image(getClass().getResourceAsStream("/viste/icons/destination.png")));
        percorsoIcon.setFitWidth(32);
        percorsoIcon.setFitHeight(32);
        javafx.scene.control.Label titoloLabel = new javafx.scene.control.Label("Percorso trovato");
        titoloLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 18;");
        titoloBox.getChildren().addAll(percorsoIcon, titoloLabel);

        VBox tappeBox = new VBox(0);
        tappeBox.setAlignment(javafx.geometry.Pos.TOP_LEFT);

        List<Connection> percorso = (List<Connection>) info.get("path");

        // Visualizza le tappe (città) partendo dalle Connection
        for (int i = 0; i < percorso.size(); i++) {
            Connection conn = percorso.get(i);
            Location loc = conn.getStart();

            VBox puntoLineaBox = new VBox(0);
            puntoLineaBox.setAlignment(javafx.geometry.Pos.TOP_CENTER);
            puntoLineaBox.setPrefWidth(32);

            ImageView puntoIcon = new ImageView(new Image(getClass().getResourceAsStream("/viste/icons/circle.png")));
            puntoIcon.setFitWidth(20);
            puntoIcon.setFitHeight(20);
            puntoLineaBox.getChildren().add(puntoIcon);

            if (i < percorso.size()) {
                ImageView linea = new ImageView(new Image(getClass().getResourceAsStream("/viste/icons/line.png")));
                linea.setFitWidth(32);
                linea.setFitHeight(32);
                puntoLineaBox.getChildren().add(linea);
            }

            HBox tappa = new HBox(8);
            tappa.setAlignment(javafx.geometry.Pos.TOP_LEFT);

            javafx.scene.control.Label nomeCitta = new javafx.scene.control.Label(loc.getName());
            nomeCitta.setStyle("-fx-font-size: 15;");
            HBox.setMargin(nomeCitta, new javafx.geometry.Insets(0, 0, 0, 4));

            // BOX COLORATA PER IL NOME DELLA STRADA
            javafx.scene.control.Label stradaBox = null;
            String codiceStrada = conn.getName();
            String tipo = conn.getClass().getSimpleName();
            stradaBox = new javafx.scene.control.Label(codiceStrada);
            stradaBox.setStyle(
                    "-fx-font-size: 13; -fx-font-weight: bold; -fx-text-fill: white; " +
                            "-fx-padding: 2 8 2 8; -fx-background-radius: 8;");
            if (tipo.equalsIgnoreCase("Autostrada")) {
                stradaBox.setStyle(stradaBox.getStyle() + "-fx-background-color: #2ecc40;"); // green
            } else if (tipo.equalsIgnoreCase("StradaStatale")) {
                stradaBox.setStyle(stradaBox.getStyle() + "-fx-background-color: #3498db;"); // blue
            } else {
                stradaBox.setStyle(stradaBox.getStyle() + "-fx-background-color: #888888;"); // gray
            }

            tappa.getChildren().addAll(puntoLineaBox, nomeCitta, stradaBox);
            tappeBox.getChildren().add(tappa);
        }
        // Aggiungi anche la città di arrivo come ultima tappa
        if (!percorso.isEmpty()) {
            Location lastLoc = percorso.get(percorso.size() - 1).getEnd();
            VBox puntoLineaBox = new VBox(0);
            puntoLineaBox.setAlignment(javafx.geometry.Pos.TOP_CENTER);
            puntoLineaBox.setPrefWidth(32);

            ImageView puntoIcon = new ImageView(new Image(getClass().getResourceAsStream("/viste/icons/circle.png")));
            puntoIcon.setFitWidth(20);
            puntoIcon.setFitHeight(20);
            puntoLineaBox.getChildren().add(puntoIcon);

            HBox tappa = new HBox(8);
            tappa.setAlignment(javafx.geometry.Pos.TOP_LEFT);

            javafx.scene.control.Label nomeCitta = new javafx.scene.control.Label(lastLoc.getName());
            nomeCitta.setStyle("-fx-font-size: 15;");
            HBox.setMargin(nomeCitta, new javafx.geometry.Insets(0, 0, 0, 4));

            tappa.getChildren().addAll(puntoLineaBox, nomeCitta);
            tappeBox.getChildren().add(tappa);
        }

        // Dettagli percorso con icone
        ImageView infoIconLeft = new ImageView(new Image(getClass().getResourceAsStream("/viste/icons/info.png")));
        infoIconLeft.setFitWidth(25);
        infoIconLeft.setFitHeight(25);

        ImageView infoIconRight = new ImageView(new Image(getClass().getResourceAsStream("/viste/icons/info.png")));
        infoIconRight.setFitWidth(25);
        infoIconRight.setFitHeight(25);

        javafx.scene.control.Label infoLabel = new javafx.scene.control.Label("Informazioni sul percorso");
        infoLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        HBox informazioni = new HBox(8,
                infoIconLeft,
                infoLabel,
                infoIconRight);
        VBox.setMargin(informazioni, new javafx.geometry.Insets(18, 0, 0, 0));

        HBox distanzaBox = new HBox(8,
                new ImageView(new Image(getClass().getResourceAsStream("/viste/icons/highway.png"))),
                new javafx.scene.control.Label(
                        "Distanza totale: " + String.format("%.2f", info.get("distanzaTotale")) + " km"));
        HBox tempoBox = new HBox(8,
                new ImageView(new Image(getClass().getResourceAsStream("/viste/icons/clock.png"))),
                new javafx.scene.control.Label(
                        "Tempo totale: " + String.format("%.2f", info.get("tempoTotale")) + " h"));
        HBox pedaggiBox = new HBox(8,
                new ImageView(new Image(getClass().getResourceAsStream("/viste/icons/bill.png"))),
                new javafx.scene.control.Label("Pedaggi totali: €" + String.format("%.2f", info.get("costoPedaggi"))));

        javafx.scene.control.Label traghettoLabel = new javafx.scene.control.Label(
                (boolean) info.get("contieneTraghetto") ? "⚓ Traghetto incluso nel percorso"
                        : "Nessun traghetto nel percorso");
        traghettoLabel.setStyle("-fx-text-fill: #888;");

        // Si aggiunge tutto al pannello
        HBox xBox = new HBox();
        xBox.setAlignment(javafx.geometry.Pos.TOP_RIGHT);
        xBox.getChildren().add(closeRoutePanelBtn);

        routePanel.getChildren().clear();
        // Barra superiore con pulsante indietro alle opzioni e chiudi
        HBox topBar = new HBox(8);
        topBar.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        Button backToOptionsBtn = new Button("◀ Opzioni");
        backToOptionsBtn.getStyleClass().add("secondary-button");
        backToOptionsBtn.setOnAction(e -> {
            if (lastStartCity != null && lastEndCity != null) {
                showRouteOptions(lastStartCity, lastEndCity);
            }
        });
        HBox spacer = new HBox(); spacer.setMinWidth(10); spacer.setPrefWidth(10);
        HBox closeBox = new HBox(); closeBox.setAlignment(javafx.geometry.Pos.CENTER_RIGHT); closeBox.getChildren().add(closeRoutePanelBtn); closeBox.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(closeBox, javafx.scene.layout.Priority.ALWAYS);
        topBar.getChildren().addAll(backToOptionsBtn, closeBox);
        routePanel.getChildren().add(topBar);
        routePanel.getChildren().addAll(
                titoloBox,
                tappeBox,
                informazioni,
                distanzaBox,
                tempoBox,
                pedaggiBox,
                traghettoLabel);
        showRoutePanelAnimated();
    }

    /**
     * Animates the route panel sliding into view.
     */
    private void showRoutePanelAnimated() {
        routePanel.setVisible(true);
        routePanel.setTranslateX(routePanel.getWidth());
        TranslateTransition slideIn = new TranslateTransition(Duration.millis(250), routePanel);
        slideIn.setFromX(routePanel.getWidth());
        slideIn.setToX(0);
        slideIn.play();
    }

    /**
     * Animates the route panel sliding out of view.
     */
    private void hideRoutePanelAnimated() {
        TranslateTransition slideOut = new TranslateTransition(Duration.millis(150), routePanel);
        slideOut.setFromX(0);
        slideOut.setToX(routePanel.getWidth());
        slideOut.setOnFinished(e -> routePanel.setVisible(false));
        slideOut.play();
    }

    /**
     * Handles the Add Location button click. Loads and shows the addLocationCard overlay.
     */
    @FXML
    public void handleAddLocation(){
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                    getClass().getResource("/viste/addLocationCard.fxml"));
            VBox addLocationCard = loader.load();
            AddLocationCardController controller = loader.getController();
            // Show as overlay in mapStackPane
            addLocationCard.setStyle(
                    "-fx-background-color: rgba(255,255,255,0.98); -fx-border-radius: 10; -fx-effect: dropshadow(gaussian, gray, 10, 0.5, 0, 0);");
            addLocationCard.setMaxWidth(400);
            addLocationCard.setMaxHeight(350);
            mapStackPane.getChildren().add(addLocationCard);

            // Handle cancel button to remove overlay
            Button cancelButton = (Button) addLocationCard.lookup("#cancelButton");
            if (cancelButton != null) {
                cancelButton.setOnAction(e -> mapStackPane.getChildren().remove(addLocationCard));
            }
            // Set callback for save or update
            controller.setOnLocationSaved((action) -> {
                mapStackPane.getChildren().remove(addLocationCard);
                // Show reload message first
                connectionStatusLabel.setText("Ricaricamento mappa... Attendere");
                connectionStatusLabel.setVisible(true);
                // Force reload the map
                try {
                    rootNode = mapDataLoader.loadMapData();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
                loadAndDrawMap();
                // Immediately show success message
                String msg = "add".equals(action) ? "Posizione aggiunta con successo ✅" : "Posizione modificata con successo ✏️";
                connectionStatusLabel.setText(msg);
                connectionStatusLabel.setVisible(true);
                PauseTransition successPause = new PauseTransition(Duration.seconds(2));
                successPause.setOnFinished(evtt -> connectionStatusLabel.setVisible(false));
                successPause.play();
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
        

    /**
     * Handles the Add Connection button click. Loads and shows the addConnectionCard overlay.
     */
    @FXML
    public void handleAddConnection() {
        try {
            // Load FXML with controller instance
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                    getClass().getResource("/viste/addConnectionCard.fxml"));
            VBox addConnectionCard = loader.load();
            AddConnectionCardController controller = loader.getController();
            // Show as overlay in mapStackPane
            addConnectionCard.setStyle(
                    "-fx-background-color: rgba(255,255,255,0.98); -fx-border-radius: 10; -fx-effect: dropshadow(gaussian, gray, 10, 0.5, 0, 0);");
            addConnectionCard.setMaxWidth(400);
            addConnectionCard.setMaxHeight(500);
            mapStackPane.getChildren().add(addConnectionCard);

            // Handle cancel button to remove overlay
            Button cancelButton = (Button) addConnectionCard.lookup("#cancelButton");
            if (cancelButton != null) {
                cancelButton.setOnAction(e -> mapStackPane.getChildren().remove(addConnectionCard));
            }
            // Set callback for save or update
            controller.setOnConnectionSaved((action) -> {
                mapStackPane.getChildren().remove(addConnectionCard);
                // Show reload message first
                connectionStatusLabel.setText("Ricaricamento mappa... Attendere");
                connectionStatusLabel.setVisible(true);
                // Force reload the map
                try {
                    rootNode = mapDataLoader.loadMapData();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
                loadAndDrawMap();
                // Immediately show success message
                String msg = "update".equals(action) ? "Connessione modificata con successo ✏️" : "Connessione aggiunta con successo ✅";
                connectionStatusLabel.setText(msg);
                connectionStatusLabel.setVisible(true);
                PauseTransition successPause = new PauseTransition(Duration.seconds(2));
                successPause.setOnFinished(evtt -> connectionStatusLabel.setVisible(false));
                successPause.play();
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    /**
     * Handles the Settings button click. Navigates to the settings view.
     */
    @FXML
    private void handleSettings() {
        ViewDispatcher viewDispatcher = ViewDispatcher.getInstance();
        try {
            viewDispatcher.settings();
        } catch (ViewException e) {
            e.printStackTrace();
        }
    }
}