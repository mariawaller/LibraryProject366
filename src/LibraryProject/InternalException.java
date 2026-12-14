package LibraryProject;

/**
 * thrown when a database operation fails
 */
public class InternalException extends Exception {
    private String message;

    public InternalException(String message) {
        this.message = message;
    }

    @Override
    public String getMessage() {
        return this.message;
    }
}
