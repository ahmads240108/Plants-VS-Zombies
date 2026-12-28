package pvz;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.image.Image;

/**
 * UTILITY CLASS: loads the pictures and GIFs from src/pvz/images/ as JavaFX Images
 * (JavaFX keeps animated GIFs animated).
 * There are NO backup drawings: findMissing() checks the pictures first, and the
 * screen that needs them does not open if one is missing.
 */
public final class ImageLoader {

    private static final String FOLDER = "/pvz/images/";

    /** The picture of the first screen. */
    public static final String WELCOME_IMAGE = "welcome.png";

    /** The picture of the sign-in screen. */
    public static final String SIGNIN_IMAGE = "signin.png";

    /** The garden behind the sign-in tombstone. */
    public static final String SIGNIN_BACKGROUND = "signin_background.jpg";

    /** The garden at dusk behind the sign-up form. */
    public static final String SIGNUP_BACKGROUND = "signup_background.jpg";

    /** The sunny garden behind the player page (scores and leaderboard). */
    public static final String PLAYER_BACKGROUND = "player_background.jpg";

    /** Every picture the game needs (the full list with sizes is in images/IMAGES_NEEDED.txt). */
    public static final String[] GAME_IMAGES = {
        // background
        "lawn.png",
        // plants
        "sunflower.gif", "peashooter.gif", "wallnut.png", "wallnut_cracked1.png", "wallnut_cracked2.png",
        // special characters
        "khalid.gif", "sal7a_idle.gif", "sal7a_shoot.gif", "omar.gif", "fares.gif", "salma.gif", "salma_angry.gif",
        // zombies
        "zombie_walk.gif", "zombie_eat.gif", "zombie_eat_on_fire.gif", "zombie_burnt.gif", "lawn_mower.png", "conehead_walk.gif", "conehead_eat.gif",
        // projectiles and sun
        "pea.png", "freeze_ball.png", "ball.png", "sun.png",
        // seed cards
        "card_sunflower.png", "card_peashooter.png", "card_wallnut.png",
        "card_khalid.png", "card_sal7a.png", "card_omar.png", "card_fares.png", "card_salma.png"
    };

    private ImageLoader() {
    }

    /** Returns the names of the pictures that are missing or broken (empty list = all good). */
    public static List<String> findMissing(String... fileNames) {
        List<String> missing = new ArrayList<>();
        for (String name : fileNames) {
            URL url = ImageLoader.class.getResource(FOLDER + name);
            if (url == null || new Image(url.toExternalForm()).isError()) {
                missing.add(name);
            }
        }
        return missing;
    }

    /** Loads one picture. Returns null if the file is missing (findMissing() stops the screen before that matters). */
    public static Image load(String fileName) {
        URL url = ImageLoader.class.getResource(FOLDER + fileName);
        return url == null ? null : new Image(url.toExternalForm());
    }
}
