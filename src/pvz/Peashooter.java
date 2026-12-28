package pvz;

import javafx.scene.image.Image;

/**
 * CONCRETE CLASS (inherits Plant): shoots a Pea every 1.5 seconds when a zombie is in its row.
 */
public class Peashooter extends Plant {

    private static final int SHOOT_INTERVAL = 90; // ticks = 1.5 s

    // IMAGE: peashooter.gif
    // What it is: the animated Peashooter, mouth pointing RIGHT, about 70x70 px,
    // transparent background.
    private static final Image IMAGE = ImageLoader.load("peashooter.gif");

    private int shootTimer = 30;

    public Peashooter(int row, int col) {
        super(row, col, 300);
    }

    @Override
    public void update(GamePanel game) {
        if (shootTimer > 0) {
            shootTimer--;
        }
        if (shootTimer == 0 && game.hasZombieAhead(row, calculateX())) {
            game.addProjectile(new Pea(calculateX() + 60, row));
            shootTimer = SHOOT_INTERVAL;
        }
    }

    @Override
    public Image chooseImage() {
        return IMAGE;
    }
}
