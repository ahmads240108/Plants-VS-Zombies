package pvz;

import java.io.Serializable;

/**
 * ABSTRACT CLASS: what every user has (id, username, password).
 * You cannot create a plain "User" — only an Admin or a Player.
 * Each subclass decides its own role and its own home screen (polymorphism).
 *
 * Serializable (Lecture 08): lets ObjectOutputStream write the user into the binary file users.dat.
 */
public abstract class User implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int id;
    private String username;
    private String password;

    protected User(int id, String username, String password) {
        this.id = id;
        this.username = username;
        this.password = password;
    }

    /** ADMIN or PLAYER — each subclass answers differently. */
    public abstract UserRole identifyRole();

    /** Opens this user's home screen: the Admin form or the Player form (polymorphism). */
    public abstract void openHomeScreen();

    public boolean checkPassword(String attempt) {
        return password.equals(attempt);
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        return id + "\t" + username + "\t" + identifyRole();
    }
}
