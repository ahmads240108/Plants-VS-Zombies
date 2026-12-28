package pvz;

import javafx.scene.image.Image;

/**
 * CONCRETE CLASS (inherits Plant): blocks zombies for a long time.
 * Its picture changes as it gets damaged.
 */
public class WallNut extends Plant {

    private static final int MAX_HEALTH = 2400;

    // IMAGE: wallnut.png
    // What it is: the healthy Wall-nut (big brown walnut, calm face), about 65x75 px,
    // transparent background.
    private static final Image HEALTHY = ImageLoader.load("wallnut.png");

    // IMAGE: wallnut_cracked1.png
    // What it is: the same Wall-nut with some cracks and a worried face
    // (shown after it loses 1/3 of its health). Same size.
    private static final Image CRACKED_1 = ImageLoader.load("wallnut_cracked1.png");

    // IMAGE: wallnut_cracked2.png
    // What it is: the same Wall-nut badly broken with a scared face
    // (shown when it is almost dead). Same size.
    private static final Image CRACKED_2 = ImageLoader.load("wallnut_cracked2.png");

    public WallNut(int row, int col) {
        super(row, col, MAX_HEALTH);
    }

    @Override
    public void update(GamePanel game) {
        // a Wall-nut does nothing; it just takes bites
    }

    @Override
    public Image chooseImage() {
        if (health > MAX_HEALTH * 2 / 3) {
            return HEALTHY;
        }
        if (health > MAX_HEALTH / 3) {
            return CRACKED_1;
        }
        return CRACKED_2;
    }
}
