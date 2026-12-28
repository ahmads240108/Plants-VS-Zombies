package pvz;

/**
 * UTILITY CLASS: checks what the user typed in the forms (user input validation).
 * Every method throws InvalidInputException with a message the form shows in an Alert.
 */
public final class InputValidator {

    public static final int MIN_NAME = 3;
    public static final int MAX_NAME = 15;
    public static final int MIN_PASSWORD = 4;

    private InputValidator() {
    }

    /** 3-15 characters, only letters, digits and underscore. */
    public static void checkUsername(String username) throws InvalidInputException {
        if (username == null || username.trim().isEmpty()) {
            throw new InvalidInputException("Please enter a username.");
        }
        if (username.length() < MIN_NAME || username.length() > MAX_NAME) {
            throw new InvalidInputException("The username must be " + MIN_NAME + " to " + MAX_NAME + " characters.");
        }
        for (int i = 0; i < username.length(); i++) {
            char c = username.charAt(i);
            if (!Character.isLetterOrDigit(c) && c != '_') {
                throw new InvalidInputException("The username can only have letters, digits and _ (no spaces).");
            }
        }
    }

    /** At least 4 characters and no spaces. */
    public static void checkPassword(String password) throws InvalidInputException {
        if (password == null || password.isEmpty()) {
            throw new InvalidInputException("Please enter a password.");
        }
        if (password.length() < MIN_PASSWORD) {
            throw new InvalidInputException("The password must be at least " + MIN_PASSWORD + " characters.");
        }
        if (password.contains(" ")) {
            throw new InvalidInputException("The password cannot contain spaces.");
        }
    }

    /** Both password boxes must be the same. */
    public static void checkMatch(String password, String confirm) throws InvalidInputException {
        if (!password.equals(confirm)) {
            throw new InvalidInputException("The two passwords are not the same.");
        }
    }

    /** The username must not belong to another user. */
    public static void checkFreeUsername(UserManager manager, String username, User except) throws InvalidInputException {
        User other = manager.findByUsername(username);
        if (other != null && other != except) {
            throw new InvalidInputException("The username \"" + username + "\" is already taken.");
        }
    }

    /** Sign-in boxes must not be empty. */
    public static void checkNotEmpty(String value, String fieldName) throws InvalidInputException {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidInputException("Please enter your " + fieldName + ".");
        }
    }
}
