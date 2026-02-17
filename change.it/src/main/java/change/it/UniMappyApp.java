package change.it;

import change.it.view.ViewDispatcher;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Main application class for UniMappy.
 * Launches the JavaFX application and initializes the main view.
 */
public class UniMappyApp extends Application {

    /**
     * Main entry point for the UniMappy application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Starts the JavaFX application and initializes the main view.
     *
     * @param primaryStage the primary stage for this application
     */
    @Override
    public void start(Stage primaryStage) {
        ViewDispatcher viewDispatcher = ViewDispatcher.getInstance();
        viewDispatcher.init(primaryStage);
    }

}
