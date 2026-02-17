package change.it.util;

import com.fasterxml.jackson.databind.JsonNode;
import javafx.scene.layout.StackPane;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Utility class for geometric calculations related to the map view.
 */
public class MapGeometryUtils {
    // Calibrated parameters
    private static double minLat = 36.6, maxLat = 47.1, minLon = 6.6, maxLon = 19.5;
    private static double minX = 0, maxX = 1000, minY = 0, maxY = 1000;

    /**
     * Calibrates the mapping parameters using cities with both lat/lon and x/y.
     * Call this once at startup, passing the rootNode from map.json.
     */
    public static void calibrateFromMap(JsonNode rootNode) {
        List<Double> lats = new ArrayList<>();
        List<Double> lons = new ArrayList<>();
        List<Double> xs = new ArrayList<>();
        List<Double> ys = new ArrayList<>();
        if (rootNode != null && rootNode.has("locations")) {
            for (JsonNode loc : rootNode.get("locations")) {
                JsonNode coords = loc.get("coordinates");
                if (coords != null && coords.has("x") && coords.has("y") &&
                    coords.has("latitude") && coords.has("longitude")) {
                    lats.add(coords.get("latitude").asDouble());
                    lons.add(coords.get("longitude").asDouble());
                    xs.add(coords.get("x").asDouble());
                    ys.add(coords.get("y").asDouble());
                }
            }
        }
        if (!lats.isEmpty()) {
            minLat = Collections.min(lats);
            maxLat = Collections.max(lats);
            minLon = Collections.min(lons);
            maxLon = Collections.max(lons);
            minX = Collections.min(xs);
            maxX = Collections.max(xs);
            minY = Collections.min(ys);
            maxY = Collections.max(ys);
        }
    }

    /**
     * Converts geographic coordinates (latitude, longitude) to pixel coordinates on the map pane.
     * Uses calibrated parameters if available.
     */
    public static double[] geoToPixel(double lat, double lon, StackPane mapStackPane) {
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

        // Use calibrated parameters
        double xSvg = (lon - minLon) / (maxLon - minLon) * (maxX - minX) + minX;
        double ySvg = (maxLat - lat) / (maxLat - minLat) * (maxY - minY) + minY;

        double x = xSvg * scale + offsetX;
        double y = ySvg * scale + offsetY;
        return new double[] { x, y };
    }
}
