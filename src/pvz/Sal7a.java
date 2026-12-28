package pvz;

import javafx.scene.image.Image;

/**
 * CONCRETE CLASS (inherits SpecialCharacter): shoots freeze balls that damage
 * zombies and slow them down.
 *
 * Two animations:
 *   no zombie in his row  -> sal7a_idle.gif  (arms crossed)
 *   zombie in his row     -> sal7a_shoot.gif (ice punch), and a freeze ball comes out
 *                            each time the punch lands
 */
public class Sal7a extends SpecialCharacter {

    private static final int SHOOT_INTERVAL = 72;  // ticks = 1.2 s = one loop of sal7a_shoot.gif
    private static final int PUNCH_DELAY = 24;     // ticks = 0.4 s: when the fist lands in the GIF

    // IMAGE: sal7a_idle.gif
    // What it is: Sal7a standing with his arms crossed in the snow, facing RIGHT,
    // 360x640, transparent background. Shown while no zombie is in his row.
    private static final Image IDLE_IMAGE = ImageLoader.load("sal7a_idle.gif");

    // IMAGE: sal7a_shoot.gif
    // What it is: Sal7a doing an ice punch to the RIGHT, 360x640, transparent background,
    // 1.2 s loop. Shown while a zombie is in his row.
    private static final String SHOOT_FILE = "sal7a_shoot.gif";

    private Image shootImage;     // null = idle; a new copy each time he starts, so the punch starts from its first frame
    private int shootTimer;

    public Sal7a(int row, int col) {
        super("Sal7a", row, col, 300);
        showPart(0, 60, 360, 560);    // cut the empty space above and below him (both GIFs are 360x640)
    }

    /** Switches between idle and shooting, and shoots a FreezeBall when the punch lands. */
    @Override
    public void useAbility(GamePanel game) {
        boolean zombieAhead = game.hasZombieAhead(row, calculateX());

        if (zombieAhead && shootImage == null) {
            shootImage = ImageLoader.load(SHOOT_FILE);   // start punching from the first frame
            shootTimer = PUNCH_DELAY;
        } else if (!zombieAhead) {
            shootImage = null;                           // no zombie: back to idle
        }

        if (shootImage != null) {
            shootTimer--;
            if (shootTimer == 0) {
                game.addProjectile(new FreezeBall(calculateX() + 60, row));
                shootTimer = SHOOT_INTERVAL;
            }
        }
    }

    public boolean isShooting() {
        return shootImage != null;
    }

    @Override
    public String describeAbility() {
        return "Freeze: slows zombies down";
    }

    @Override
    public Image chooseImage() {
        return isShooting() ? shootImage : IDLE_IMAGE;
    }
}
