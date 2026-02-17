package change.it.view;

/**
 * Represents an exception specific to view-related operations in the
 * application.
 */
public class ViewException extends Exception {

    /**
     * Constructs a new ViewException with no detail message or cause.
     */
    public ViewException() {
        super();
    }

    /**
     * Constructs a new ViewException with the specified detail message, cause,
     * suppression enabled or disabled, and writable stack trace enabled or
     * disabled.
     *
     * @param message            the detail message
     * @param cause              the cause of the exception
     * @param enableSuppression  whether or not suppression is enabled or disabled
     * @param writableStackTrace whether or not the stack trace should be writable
     */
    public ViewException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }

    /**
     * Constructs a new ViewException with the specified detail message and cause.
     *
     * @param message the detail message
     * @param cause   the cause of the exception
     */
    public ViewException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs a new ViewException with the specified detail message.
     *
     * @param message the detail message
     */
    public ViewException(String message) {
        super(message);
    }

    /**
     * Constructs a new ViewException with the specified cause.
     *
     * @param cause the cause of the exception
     */
    public ViewException(Throwable cause) {
        super(cause);
    }
}
