package change.it.util;

import com.fasterxml.jackson.databind.JsonNode;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.control.Label;
import javafx.scene.Node;

import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.HashMap;

import change.it.domain.Connection;
import change.it.domain.Location;

/**
 * Utility class for drawing overlays on the map, including cities, connections,
 * and points of interest.
 */
public class MapOverlayDrawer {
    /**
     * Functional interface for handling city click events.
     */
    @FunctionalInterface
    public interface CityClickHandler {
        /**
         * Called when a city is clicked.
         * 
         * @param cityName the name of the city
         * @param screenX  the X coordinate of the click (screen)
         * @param screenY  the Y coordinate of the click (screen)
         */
        void onCityClick(String cityName, double screenX, double screenY);
    }

    private static List<Node> currentPoiLabels = new ArrayList<>();

    /**
     * Draws the overlay on the map, including cities, connections, and points of
     * interest.
     *
     * @param overlayPane        the pane to draw overlays on
     * @param rootNode           the root JsonNode containing map data
     * @param mapStackPane       the StackPane representing the map view
     * @param citySvgCoords      a map of city names to SVG coordinates
     * @param tooltipProvider    provider for tooltips
     * @param cityClickHandler   handler for city click events
     * @param drawAllConnections whether to draw all connections
     */
    public static void drawOverlay(Pane overlayPane, JsonNode rootNode, StackPane mapStackPane,
            Map<String, double[]> citySvgCoords, TooltipFormatter.TooltipProvider tooltipProvider,
            CityClickHandler cityClickHandler, boolean drawAllConnections) {
        if (overlayPane == null || rootNode == null)
            return;
        overlayPane.getChildren().clear();

        SettingsManager settingsManager = SettingsManager.getInstance();

        // Draw connections
        if (drawAllConnections && rootNode.has("connections")) {
            for (JsonNode conn : rootNode.get("connections")) {
                JsonNode start = findLocationByName(conn.get("start").asText(), rootNode);
                JsonNode end = findLocationByName(conn.get("end").asText(), rootNode);
                if (start != null && end != null) {
                    double[] startPx = getCityOrGeoPixel(start, mapStackPane, citySvgCoords);
                    double[] endPx = getCityOrGeoPixel(end, mapStackPane, citySvgCoords);
                    Line line = createRoadLine(conn, startPx, endPx);
                    overlayPane.getChildren().add(line);
                }
            }
        }
        // Popup unico sempre sopra i punti
        Label popup = new Label();
        popup.getStyleClass().add("map-tooltip");
        popup.setVisible(false);
        popup.setMouseTransparent(true);
        overlayPane.getChildren().add(popup);

        // Pre-process POIs
        Map<String, List<JsonNode>> poisByCity = new HashMap<>();
        if (rootNode.has("pointsOfInterest")) {
            for (JsonNode poi : rootNode.get("pointsOfInterest")) {
                String cityName = poi.get("location").asText();
                poisByCity.computeIfAbsent(cityName, k -> new ArrayList<>()).add(poi);
            }
        }

        if (rootNode.has("locations")) {
            for (JsonNode loc : rootNode.get("locations")) {
                double[] px = getCityOrGeoPixel(loc, mapStackPane, citySvgCoords);
                Circle circle = new Circle(px[0], px[1], 9, Color.web("#e94e77"));
                circle.setStroke(Color.WHITE);
                circle.setStrokeWidth(2);
                circle.setOpacity(0.95);
                overlayPane.getChildren().add(circle);

                // --- POIs resi statici ---
                String cityName = loc.get("name").asText();
                List<JsonNode> cityPois = poisByCity.get(cityName);
                if (cityPois != null && !cityPois.isEmpty()) {
                    List<JsonNode> visiblePois = new ArrayList<>();
                    for (JsonNode poi : cityPois) {
                        String type = poi.get("type").asText();
                        boolean shouldShow = false;
                        switch (type) {
                            case "Hotel":
                                if (settingsManager.isShowHotels())
                                    shouldShow = true;
                                break;
                            case "Restaurant":
                                if (settingsManager.isShowRestaurants())
                                    shouldShow = true;
                                break;
                            case "GasStation":
                                if (settingsManager.isShowGasStations())
                                    shouldShow = true;
                                break;
                        }
                        if (shouldShow) {
                            visiblePois.add(poi);
                        }
                    }

                    int n = visiblePois.size();
                    double radius = 25.0; // Raggio per il cerchio di POI
                    for (int i = 0; i < n; i++) {
                        JsonNode poi = visiblePois.get(i);
                        String type = poi.get("type").asText();
                        String emoji = "";
                        switch (type) {
                            case "Hotel":
                                emoji = "🏨";
                                break;
                            case "Restaurant":
                                emoji = "🍕";
                                break;
                            case "GasStation":
                                emoji = "⛽️";
                                break;
                        }

                        double angle = 2 * Math.PI * i / n;
                        double poiX = px[0] + radius * Math.cos(angle) - 10;
                        double poiY = px[1] + radius * Math.sin(angle) - 10;

                        Label poiLabel = new Label(emoji);
                        poiLabel.setStyle("-fx-font-family: '" + getEmojiFont() + "'; -fx-font-size: 20px;");
                        poiLabel.setLayoutX(poiX);
                        poiLabel.setLayoutY(poiY);

                        overlayPane.getChildren().add(poiLabel);

                        poiLabel.setOnMouseEntered(evt -> {
                            popup.setText(TooltipFormatter.buildTooltipText(poi, rootNode));
                            double tooltipWidth = popup.getWidth() > 0 ? popup.getWidth() : 150;
                            popup.setLayoutX(poiLabel.getLayoutX() - (tooltipWidth / 2) + (poiLabel.getWidth() / 2));
                            popup.setLayoutY(poiLabel.getLayoutY() - 45); // Offset sopra l'icona
                            popup.setVisible(true);
                            popup.toFront();
                        });
                        poiLabel.setOnMouseExited(evt -> popup.setVisible(false));
                    }
                }
                // --- Fine POI statici ---

                circle.setOnMouseEntered(e -> {
                    // Show city tooltip
                    popup.setText(tooltipProvider.getTooltip(loc));
                    popup.setLayoutX(circle.getCenterX() + 14);
                    popup.setLayoutY(circle.getCenterY() - 10);
                    popup.setVisible(true);
                    popup.toFront();

                    // Clear previous POI labels
                    overlayPane.getChildren().removeAll(currentPoiLabels);
                    currentPoiLabels.clear();

                    // Draw POIs for this city
                    String cityNameInner = loc.get("name").asText();
                    List<JsonNode> cityPoisInner = poisByCity.get(cityNameInner);
                    if (cityPoisInner != null && !cityPoisInner.isEmpty()) {
                        List<JsonNode> visiblePois = new ArrayList<>();
                        for (JsonNode poi : cityPoisInner) {
                            String type = poi.get("type").asText();
                            boolean shouldShow = false;
                            switch (type) {
                                case "Hotel":
                                    if (settingsManager.isShowHotels())
                                        shouldShow = true;
                                    break;
                                case "Restaurant":
                                    if (settingsManager.isShowRestaurants())
                                        shouldShow = true;
                                    break;
                                case "GasStation":
                                    if (settingsManager.isShowGasStations())
                                        shouldShow = true;
                                    break;
                            }
                            if (shouldShow) {
                                visiblePois.add(poi);
                            }
                        }

                        int n = visiblePois.size();
                        double radius = 25.0; // Radius for the circle of POIs
                        for (int i = 0; i < n; i++) {
                            JsonNode poi = visiblePois.get(i);
                            String type = poi.get("type").asText();
                            String emoji = "";
                            switch (type) {
                                case "Hotel":
                                    emoji = "🏨";
                                    break;
                                case "Restaurant":
                                    emoji = "🍕";
                                    break;
                                case "GasStation":
                                    emoji = "⛽️";
                                    break;
                            }

                            double angle = 2 * Math.PI * i / n;
                            double poiX = px[0] + radius * Math.cos(angle) - 10;
                            double poiY = px[1] + radius * Math.sin(angle) - 10;

                            Label poiLabel = new Label(emoji);
                            // Imposta il font corretto per le emoji a colori in base al sistema operativo
                            poiLabel.setStyle("-fx-font-family: '" + getEmojiFont() + "'; -fx-font-size: 20px;");
                            poiLabel.setLayoutX(poiX);
                            poiLabel.setLayoutY(poiY);

                            currentPoiLabels.add(poiLabel);

                            poiLabel.setOnMouseEntered(evt -> {
                                popup.setText(TooltipFormatter.buildTooltipText(poi, rootNode));
                                // Posiziona il tooltip sopra l'emoji per evitare sovrapposizioni
                                popup.setLayoutX(poiLabel.getLayoutX() - 10);
                                popup.setLayoutY(poiLabel.getLayoutY() - 40); // Offset sopra l'icona
                                popup.setVisible(true);
                                popup.toFront();
                            });
                            poiLabel.setOnMouseExited(evt -> popup.setVisible(false));
                        }
                        overlayPane.getChildren().addAll(currentPoiLabels);
                    }
                });

                circle.setOnMouseExited(e -> {
                    popup.setVisible(false);
                });

                if (cityClickHandler != null && loc.has("name")) {
                    String cityClickHandlerName = loc.get("name").asText();
                    circle.setOnMouseClicked(e -> {
                        // Coordinate schermo per il context menu
                        double screenX = e.getScreenX();
                        double screenY = e.getScreenY();
                        cityClickHandler.onCityClick(cityClickHandlerName, screenX, screenY);
                        // Nascondi il popup tooltip quando si clicca
                        popup.setVisible(false);
                    });
                }
            }
        }
    }

    /**
     * Draws a route on the map overlay, highlighting the path between cities.
     *
     * @param overlayPane    the pane to draw overlays on
     * @param path           the list of locations representing the route
     * @param usedConnection a map of city names to used connections
     * @param rootNode       the root JsonNode containing map data
     * @param mapStackPane   the StackPane representing the map view
     * @param citySvgCoords  a map of city names to SVG coordinates
     */
    public static void drawRoute(Pane overlayPane, List<Location> path, Map<String, Connection> usedConnection,
            JsonNode rootNode, StackPane mapStackPane, Map<String, double[]> citySvgCoords) {
        if (overlayPane == null || path == null || path.size() < 2)
            return;

        for (int i = 0; i < path.size() - 1; i++) {
            Location startLoc = path.get(i);
            Location endLoc = path.get(i + 1);

            JsonNode startNode = findLocationByName(startLoc.getName(), rootNode);
            JsonNode endNode = findLocationByName(endLoc.getName(), rootNode);

            if (startNode != null && endNode != null) {
                double[] startPx = getCityOrGeoPixel(startNode, mapStackPane, citySvgCoords);
                double[] endPx = getCityOrGeoPixel(endNode, mapStackPane, citySvgCoords);

                Connection conn = usedConnection.get(endLoc.getName());
                if (conn != null) {
                    JsonNode connNode = findConnectionNode(conn, rootNode);
                    if (connNode != null) {
                        Line line = createRoadLine(connNode, startPx, endPx);
                        overlayPane.getChildren().add(line);
                    }
                }
            }
        }
    }

    private static JsonNode findConnectionNode(Connection conn, JsonNode rootNode) {
        if (rootNode != null && rootNode.has("connections")) {
            for (JsonNode connNode : rootNode.get("connections")) {
                String startName = connNode.get("start").asText();
                String endName = connNode.get("end").asText();
                String type = connNode.get("type").asText();

                if ((startName.equals(conn.getStart().getName()) && endName.equals(conn.getEnd().getName())
                        && type.equals(conn.getClass().getSimpleName())) ||
                        (startName.equals(conn.getEnd().getName()) && endName.equals(conn.getStart().getName())
                                && type.equals(conn.getClass().getSimpleName()))) {
                    return connNode;
                }
            }
        }
        return null;
    }

    private static Line createRoadLine(JsonNode conn, double[] startPx, double[] endPx) {
        Line line = new Line(startPx[0], startPx[1], endPx[0], endPx[1]);
        String type = conn.has("type") ? conn.get("type").asText() : "";
        switch (type) {
            case "Autostrada":
                line.setStroke(Color.web("#1a237e")); // blu scuro
                line.setStrokeWidth(7);
                line.getStrokeDashArray().clear();
                break;
            case "Superstrada":
                line.setStroke(Color.web("#388e3c")); // verde scuro
                line.setStrokeWidth(4.5);
                line.getStrokeDashArray().addAll(18.0, 12.0); // tratteggio molto largo
                break;
            case "StradaStatale":
                line.setStroke(Color.web("#ff9800")); // arancione acceso
                line.setStrokeWidth(2.5);
                line.getStrokeDashArray().addAll(4.0, 7.0); // tratteggio fitto
                break;
            default:
                line.setStroke(Color.GRAY);
                line.setStrokeWidth(2);
        }
        line.setOpacity(0.8);
        return line;
    }

    private static JsonNode findLocationByName(String name, JsonNode rootNode) {
        if (rootNode != null && rootNode.has("locations")) {
            for (JsonNode loc : rootNode.get("locations")) {
                if (loc.get("name").asText().equals(name))
                    return loc;
            }
        }
        return null;
    }

    private static double[] getCityOrGeoPixel(JsonNode loc, StackPane mapStackPane,
            Map<String, double[]> citySvgCoords) {
        String name = loc.has("name") ? loc.get("name").asText() : null;
        // 1. Se la città ha x/y nel JSON, usa quelli (applicando la stessa scala e
        // offset della mappa SVG)
        if (loc.has("coordinates") && loc.get("coordinates").has("x") && loc.get("coordinates").has("y")) {
            double svgX = loc.get("coordinates").get("x").asDouble();
            double svgY = loc.get("coordinates").get("y").asDouble();
            double svgWidth = 1000.0, svgHeight = 1000.0;
            double paneWidth = 600.0, paneHeight = 550.0;
            if (mapStackPane != null) {
                paneWidth = mapStackPane.getWidth();
                paneHeight = mapStackPane.getHeight();
            }
            double scale = Math.min(paneWidth / svgWidth, paneHeight / svgHeight);
            double realMapWidth = svgWidth * scale;
            double realMapHeight = svgHeight * scale;
            double offsetX = (paneWidth - realMapWidth) / 2.0;
            double offsetY = (paneHeight - realMapHeight) / 2.0;
            double x = svgX * scale + offsetX;
            double y = svgY * scale + offsetY;
            return new double[] { x, y };
        }
        // 2. Altrimenti, se presente in citySvgCoords, usa quelle
        if (name != null && citySvgCoords.containsKey(name)) {
            double[] svg = citySvgCoords.get(name);
            double svgWidth = 1000.0, svgHeight = 1000.0;
            double paneWidth = 600.0, paneHeight = 550.0;
            if (mapStackPane != null) {
                paneWidth = mapStackPane.getWidth();
                paneHeight = mapStackPane.getHeight();
            }
            double scale = Math.min(paneWidth / svgWidth, paneHeight / svgHeight);
            double realMapWidth = svgWidth * scale;
            double realMapHeight = svgHeight * scale;
            double offsetX = (paneWidth - realMapWidth) / 2.0;
            double offsetY = (paneHeight - realMapHeight) / 2.0;
            double x = svg[0] * scale + offsetX;
            double y = svg[1] * scale + offsetY;
            return new double[] { x, y };
        }
        // 3. Fallback: conversione geografica
        double lat = loc.get("coordinates").get("latitude").asDouble();
        double lon = loc.get("coordinates").get("longitude").asDouble();
        return MapGeometryUtils.geoToPixel(lat, lon, mapStackPane);
    }

    private static String getEmojiFont() {
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) {
            return "Segoe UI Emoji";
        } else if (os.contains("mac")) {
            return "Apple Color Emoji";
        } else {
            // Font di fallback per Linux e altri sistemi
            return "Noto Color Emoji";
        }
    }
}
