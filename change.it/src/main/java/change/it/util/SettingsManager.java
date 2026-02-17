package change.it.util;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

/**
 * Singleton class for managing application settings related to map overlays and
 * POI visibility.
 */
public class SettingsManager {
    /** Singleton instance. */
    private static SettingsManager instance;
    /** Property for showing all roads. */
    private final BooleanProperty showAllRoads = new SimpleBooleanProperty(false);
    /** Property for showing hotels. */
    private final BooleanProperty showHotels = new SimpleBooleanProperty(true);
    /** Property for showing restaurants. */
    private final BooleanProperty showRestaurants = new SimpleBooleanProperty(true);
    /** Property for showing gas stations. */
    private final BooleanProperty showGasStations = new SimpleBooleanProperty(true);

    private SettingsManager() {
    }

    /**
     * Returns the singleton instance of SettingsManager.
     *
     * @return the singleton instance
     */
    public static synchronized SettingsManager getInstance() {
        if (instance == null) {
            instance = new SettingsManager();
        }
        return instance;
    }

    /**
     * Returns whether all roads should be shown on the map.
     *
     * @return true if all roads should be shown, false otherwise
     */
    public boolean isShowAllRoads() {
        return showAllRoads.get();
    }

    /**
     * Returns the BooleanProperty for showing all roads.
     *
     * @return the BooleanProperty for all roads visibility
     */
    public BooleanProperty showAllRoadsProperty() {
        return showAllRoads;
    }

    /**
     * Returns whether hotels should be shown on the map.
     *
     * @return true if hotels should be shown, false otherwise
     */
    public boolean isShowHotels() {
        return showHotels.get();
    }

    /**
     * Returns the BooleanProperty for showing hotels.
     *
     * @return the BooleanProperty for hotels visibility
     */
    public BooleanProperty showHotelsProperty() {
        return showHotels;
    }

    /**
     * Returns whether restaurants should be shown on the map.
     *
     * @return true if restaurants should be shown, false otherwise
     */
    public boolean isShowRestaurants() {
        return showRestaurants.get();
    }

    /**
     * Returns the BooleanProperty for showing restaurants.
     *
     * @return the BooleanProperty for restaurants visibility
     */
    public BooleanProperty showRestaurantsProperty() {
        return showRestaurants;
    }

    /**
     * Returns whether gas stations should be shown on the map.
     *
     * @return true if gas stations should be shown, false otherwise
     */
    public boolean isShowGasStations() {
        return showGasStations.get();
    }

    /**
     * Returns the BooleanProperty for showing gas stations.
     *
     * @return the BooleanProperty for gas stations visibility
     */
    public BooleanProperty showGasStationsProperty() {
        return showGasStations;
    }
}
