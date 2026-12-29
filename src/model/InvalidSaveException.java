package src.model;

/** Says why a saved game cannot be loaded, in words that can be shown to the player. */
public class InvalidSaveException extends Exception {

    private static final long serialVersionUID = 1L;

    /** Creates the exception with a message for the player. */
    public InvalidSaveException(String message) {
        super(message);
    }
}
