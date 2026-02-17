package change.it.util;

import javafx.scene.input.ScrollEvent;
import javafx.scene.input.ZoomEvent;
import javafx.scene.layout.StackPane;

/**
 * Utility class for enabling pan and zoom interactions on the map StackPane.
 */
public class MapPanZoomHelper {
    /**
     * Sets up pan and zoom interactions for the given map StackPane.
     *
     * @param mapStackPane the StackPane representing the map view
     * @param onResize     a Runnable to call when the map is resized or zoomed
     */
    public static void setup(StackPane mapStackPane, Runnable onResize) {
        if (mapStackPane == null)
            return;
        mapStackPane.setScaleX(1.0);
        mapStackPane.setScaleY(1.0);
        mapStackPane.widthProperty().addListener((obs, oldVal, newVal) -> onResize.run());
        mapStackPane.heightProperty().addListener((obs, oldVal, newVal) -> onResize.run());

        final double[] lastMouse = new double[2];
        mapStackPane.setOnMousePressed(e -> {
            lastMouse[0] = e.getSceneX();
            lastMouse[1] = e.getSceneY();
        });
        mapStackPane.setOnMouseDragged(e -> {
            double dx = e.getSceneX() - lastMouse[0];
            double dy = e.getSceneY() - lastMouse[1];
            mapStackPane.setTranslateX(mapStackPane.getTranslateX() + dx);
            mapStackPane.setTranslateY(mapStackPane.getTranslateY() + dy);
            lastMouse[0] = e.getSceneX();
            lastMouse[1] = e.getSceneY();
        });
        mapStackPane.setOnScroll(e -> handleScroll(e, mapStackPane, onResize));
        mapStackPane.setOnZoom(e -> handleZoom(e, mapStackPane, onResize));
    }

    /**
     * Handles mouse scroll events for zooming the map.
     *
     * @param e            the ScrollEvent
     * @param mapStackPane the StackPane representing the map view
     * @param onResize     a Runnable to call when the map is resized or zoomed
     */
    private static void handleScroll(ScrollEvent e, StackPane mapStackPane, Runnable onResize) {
        double minScale = getFitScale(mapStackPane);
        double oldScale = mapStackPane.getScaleX();
        double zoomFactor = (e.getDeltaY() > 0) ? 1.1 : 0.9;
        double newScale = clamp(oldScale * zoomFactor, minScale, 3.0);
        if (newScale != oldScale) {
            double f = (newScale / oldScale) - 1;
            double dx = e.getX() - (mapStackPane.getWidth() / 2 + mapStackPane.getTranslateX());
            double dy = e.getY() - (mapStackPane.getHeight() / 2 + mapStackPane.getTranslateY());
            mapStackPane.setScaleX(newScale);
            mapStackPane.setScaleY(newScale);
            mapStackPane.setTranslateX(mapStackPane.getTranslateX() - f * dx);
            mapStackPane.setTranslateY(mapStackPane.getTranslateY() - f * dy);
        }
        e.consume();
        onResize.run();
    }

    /**
     * Handles pinch zoom events for zooming the map.
     *
     * @param e            the ZoomEvent
     * @param mapStackPane the StackPane representing the map view
     * @param onResize     a Runnable to call when the map is resized or zoomed
     */
    private static void handleZoom(ZoomEvent e, StackPane mapStackPane, Runnable onResize) {
        double minScale = getFitScale(mapStackPane);
        double oldScale = mapStackPane.getScaleX();
        double newScale = clamp(oldScale * e.getZoomFactor(), minScale, 3.0);
        if (newScale != oldScale) {
            double f = (newScale / oldScale) - 1;
            double dx = e.getX() - (mapStackPane.getWidth() / 2 + mapStackPane.getTranslateX());
            double dy = e.getY() - (mapStackPane.getHeight() / 2 + mapStackPane.getTranslateY());
            mapStackPane.setScaleX(newScale);
            mapStackPane.setScaleY(newScale);
            mapStackPane.setTranslateX(mapStackPane.getTranslateX() - f * dx);
            mapStackPane.setTranslateY(mapStackPane.getTranslateY() - f * dy);
        }
        e.consume();
        onResize.run();
    }

    /**
     * Clamps a value between a minimum and maximum.
     *
     * @param value the value to clamp
     * @param min   the minimum value
     * @param max   the maximum value
     * @return the clamped value
     */
    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    /**
     * Calculates the scale factor to fit the SVG map within the StackPane.
     *
     * @param mapStackPane the StackPane representing the map view
     * @return the scale factor to fit the map
     */
    private static double getFitScale(StackPane mapStackPane) {
        double paneW = mapStackPane.getWidth();
        double paneH = mapStackPane.getHeight();
        double svgW = 1000.0, svgH = 1000.0;
        return Math.min(paneW / svgW, paneH / svgH);
    }
}
