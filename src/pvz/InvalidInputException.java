package pvz;

/**
 * CUSTOM EXCEPTION (Lecture 06): thrown by InputValidator when something the user typed is wrong.
 * The forms catch it and show its message in an Alert.
 * It extends Exception, so it is a checked exception: Java forces the forms to catch it.
 */
public class InvalidInputException extends Exception {

    private static final long serialVersionUID = 1L;

    public InvalidInputException(String message) {
        super(message);
    }
}
