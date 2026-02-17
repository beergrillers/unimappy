package change.it.view;

import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * The ViewDispatcher class is responsible for managing the application's views.
 * It provides methods to initialize the main stage and switch between different
 * views.
 */
public class ViewDispatcher {

    /** Base path for FXML resources. */
    private static final String RESOURCE_BASE = "/viste/";

    /** Suffix for FXML files. */
    private static final String FXML_SUFFIX = ".fxml";

    /** Singleton instance of ViewDispatcher. */
    private static ViewDispatcher instance = new ViewDispatcher();

    /** The main application stage. */
    private Stage stage;

    /** The main application scene. */
    private Scene scene;

    /**
     * Private constructor to enforce singleton pattern.
     */
    private ViewDispatcher() {
    }

    /**
     * Returns the singleton instance of the ViewDispatcher.
     *
     * @return the singleton instance
     */
    public static ViewDispatcher getInstance() {
        return instance;
    }

    /**
     * Initializes the main stage of the application.
     *
     * @param stage the primary stage of the application
     */
    public void init(Stage stage) {
        this.stage = stage;
        try {
            Parent homeView = loadView("homePage").getView();
            this.scene = new Scene(homeView);
            this.stage.setScene(scene);
            this.stage.setFullScreen(true);
            this.stage.show();
        } catch (ViewException e) {
            e.printStackTrace();
        }
    }

    /**
     * Switches to the home view.
     *
     * @throws ViewException if the view cannot be loaded
     */
    public void homeView() throws ViewException {
        Parent homeView = loadView("homePage").getView();
        scene.setRoot(homeView);
    }

    /**
     * Switches back to the map view.
     *
     * @throws ViewException if the view cannot be loaded
     */
    public void backToMap() throws ViewException {
        map();
    }

    /**
     * Switches to the settings view.
     *
     * @throws ViewException if the view cannot be loaded
     */
    public void settings() throws ViewException {
        Parent settingsView = loadView("settings").getView();
        scene.setRoot(settingsView);
    }

    /**
     * Loads a view by its name.
     *
     * @param <T>      the type of the controller associated with the view
     * @param viewName the name of the view to load
     * @return the loaded view
     * @throws ViewException if the view cannot be loaded
     */
    private <T> View<T> loadView(String viewName) throws ViewException {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(RESOURCE_BASE + viewName + FXML_SUFFIX));
            Parent parent = (Parent) loader.load();
            return new View<>(parent, loader.getController());

        } catch (IOException ex) {
            throw new ViewException(ex);
        }
    }

    /**
     * Switches to the map view.
     *
     * @throws ViewException if the view cannot be loaded
     */
    public void map() throws ViewException {
        Parent mapView = loadView("map").getView();
        scene.setRoot(mapView);
    }
}
