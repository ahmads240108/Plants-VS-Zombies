package pvz;

import javafx.scene.image.Image;

/**
 * CONCRETE CLASS (inherits SpecialCharacter): throws a ball that pushes zombies back.
 */
public class Fares extends SpecialCharacter {

    private static final int THROW_INTERVAL = 180; // ticks = 3 s

    // IMAGE: fares.gif
    // What it is: the animated Fares character, facing RIGHT, about 70x90 px,
    // transparent background.
    private static final Image IMAGE = ImageLoader.load("fares.gif");

    private int throwTimer = 30;

    public Fares(int row, int col) {
        super("Fares", row, col, 300);
    }

    /** Throws a PushBall when a zombie is in the row. */
    @Override
    public void useAbility(GamePanel game) {
        if (throwTimer > 0) {
            throwTimer--;
        }
        if (throwTimer == 0 && game.hasZombieAhead(row, calculateX())) {
            game.addProjectile(new PushBall(calculateX() + 60, row));
            throwTimer = THROW_INTERVAL;
        }
    }

    @Override
    public String describeAbility() {
        return "Push: knocks zombies back one square";
    }

    @Override
    public Image chooseImage() {
        return IMAGE;
    }
}
