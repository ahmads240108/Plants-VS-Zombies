package pvz;

import javafx.scene.image.Image;

/**
 * CONCRETE CLASS (inherits Plant): makes a sun every 10 seconds.
 */
public class Sunflower extends Plant {

    private static final int SUN_INTERVAL = 600; // ticks (60 per second) = 10 s

    // IMAGE: sunflower.gif
    // What it is: the animated Sunflower (smiling face, yellow petals, two leaves),
    // about 70x80 px, transparent background.
    private static final Image IMAGE = ImageLoader.load("sunflower.gif");

    private int sunTimer = 360; // the first sun comes after 6 s

    public Sunflower(int row, int col) {
        super(row, col, 300);
    }

    @Override
    public void update(GamePanel game) {
        sunTimer--;
        if (sunTimer <= 0) {
            game.addSun(new Sun(calculateX() + 15, calculateY() + 5, calculateY() + 35));
            sunTimer = SUN_INTERVAL;
        }
    }

    @Override
    public Image chooseImage() {
        return IMAGE;
    }
}
