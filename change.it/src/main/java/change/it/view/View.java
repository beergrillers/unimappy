package change.it.view;

import change.it.controller.DataInitializable;
import javafx.scene.Parent;

/**
 * Represents a generic view in the application.
 *
 * @param <T> the type of data that the controller can initialize
 */
public class View<T> {

    /**
     * The parent node of the view.
     */
    private Parent view;

    /**
     * The controller associated with the view.
     */
    private DataInitializable<T> controller;

    /**
     * Constructs a new View with the specified parent and controller.
     *
     * @param view       the parent node of the view
     * @param controller the controller associated with the view
     */
    public View(Parent view, DataInitializable<T> controller) {
        super();
        this.view = view;
        this.controller = controller;
    }

    /**
     * Returns the parent node of the view.
     *
     * @return the parent node
     */
    public Parent getView() {
        return view;
    }

    /**
     * Sets the parent node of the view.
     *
     * @param view the parent node to set
     */
    public void setView(Parent view) {
        this.view = view;
    }

    /**
     * Returns the controller associated with the view.
     *
     * @return the controller
     */
    public DataInitializable<T> getController() {
        return controller;
    }

    /**
     * Sets the controller associated with the view.
     *
     * @param controller the controller to set
     */
    public void setController(DataInitializable<T> controller) {
        this.controller = controller;
    }
}
