package pvz;

import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Iterator;

/**
 * Stores every user in an ArrayList (Lecture 07) and keeps them in the BINARY file
 * users.dat with ObjectOutputStream / ObjectInputStream (Lecture 08).
 * Add / edit / delete / search / login all happen here.
 */
public class UserManager {

    private static final String FILE_NAME = "users.dat";

    private static final ArrayList<User> users = new ArrayList<>();
    private final File file;

    public UserManager() {
        this(new File(FILE_NAME));  //overloading
    }

    /** Lets a test use a different file. */
    public UserManager(File file) {
        this.file = file;
        loadFromFile();
        if (users.isEmpty()) {
            // first run: create a default admin so someone can log in
            users.add(new Admin(1, "admin", "admin123"));
            saveToFile();
        }
    }

    // ---------------------------------------------------------------- ADD / EDIT / DELETE

    public void addUser(User user) {
        users.add(user);
        saveToFile();
    }

    /** Edit = change username and/or password (null means "keep the old one"). */
    public boolean editUser(int id, String newUsername, String newPassword) {
        User user = findById(id);
        if (user == null) {
            return false;
        }
        if (newUsername != null) {
            user.setUsername(newUsername);
        }
        if (newPassword != null) {
            user.setPassword(newPassword);
        }
        saveToFile();
        return true;
    }

    public boolean deleteUser(int id) {
        User user = findById(id);
        if (user == null) {
            return false;
        }
        users.remove(user);
        saveToFile();
        return true;
    }

    // ---------------------------------------------------------------- FIND / LIST / LOGIN

    /** All users (for the Admin form's list). */
    public ArrayList<User> getUsers() {
        return users;
    }

    public User findById(int id) {
        for (User user : users) {
            if (user.getId() == id) {
                return user;
            }
        }
        return null;
    }

    public User findByUsername(String username) {
        // Iterator (Lecture 07)
        Iterator<User> it = users.iterator();
        while (it.hasNext()) {
            User user = it.next();
            if (user.getUsername().equalsIgnoreCase(username)) {
                return user;
            }
        }
        return null;
    }

    /** Returns the user if the username and password match, otherwise null. */
    public User login(String username, String password) {
        User user = findByUsername(username);
        if (user != null && user.checkPassword(password)) {
            return user;
        }
        return null;
    }

    public ArrayList<Player> findPlayers() {
        ArrayList<Player> players = new ArrayList<>();
        for (User user : users) {
            if (user instanceof Player) {
                players.add((Player) user);
            }
        }
        return players;
    }

    /** Players sorted by high score, highest first (for the leaderboard). */
    public ArrayList<Player> findLeaderboard() {
        ArrayList<Player> players = findPlayers();

        // selection sort (Lecture 3), highest score first:
        // find the best player from position i onwards and swap it into position i
        for (int i = 0; i < players.size() - 1; i++) {
            int maxIndex = i;
            for (int j = i + 1; j < players.size(); j++) {
                if (players.get(j).getHighScore() > players.get(maxIndex).getHighScore()) {
                    maxIndex = j;
                }
            }
            if (maxIndex != i) {
                Player temp = players.get(i);
                players.set(i, players.get(maxIndex));
                players.set(maxIndex, temp);
            }
        }
        return players;
    }

    public int nextId() {
        int max = 0;
        for (User user : users) {
            max = Math.max(max, user.getId());
        }
        return max + 1;
    }

    public int size() {
        return users.size();
    }

    // ---------------------------------------------------------------- BINARY FILE (Lecture 08)

    /** Writes the whole ArrayList of users into users.dat as one object. */
    public void saveToFile() {
        ObjectOutputStream output = null;
        try {
            output = new ObjectOutputStream(new FileOutputStream(file));
            output.writeObject(users);   // ArrayList and every User are Serializable
        } catch (IOException e) {
            System.out.println("Could not save " + file + ": " + e.getMessage());
        } finally {
            try {
                if (output != null) {
                    output.close();
                }
            } catch (IOException e) {
                System.out.println("Could not close " + file);
            }
        }
    }

    /** Reads the ArrayList of users back from users.dat. */
    @SuppressWarnings("unchecked")
    public void loadFromFile() {
        users.clear();
        ObjectInputStream input = null;
        try {
            input = new ObjectInputStream(new FileInputStream(file));
            ArrayList<User> saved = (ArrayList<User>) input.readObject();   // typecast (Lecture 08)
            users.addAll(saved);
        } catch (FileNotFoundException e) {
            // first run: there is no file yet, the constructor creates the default admin
        } catch (EOFException e) {
            System.out.println(file + " is empty.");
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Could not read " + file + ": " + e.getMessage());
        } finally {
            try {
                if (input != null) {
                    input.close();
                }
            } catch (IOException e) {
                System.out.println("Could not close " + file);
            }
        }
    }
}
