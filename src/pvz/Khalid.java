package pvz;

import javafx.scene.image.Image;

/**
 * CONCRETE CLASS (inherits SpecialCharacter): a defender with fire above his head.
 * Any zombie that eats Khalid gets burned (and shows zombie_eat_on_fire.gif).
 */
public class Khalid extends SpecialCharacter {

    private static final int HEALTH = 1200;        // was 1500
    private static final int BURN_DAMAGE = 2;      // every BURN_EVERY ticks
    private static final int BURN_EVERY = 3;       // 2 damage every 3 ticks = 40 per second (was 90, before that 120)

    // IMAGE: khalid.gif
    // What it is: Khalid with fire on his head and in both hands, facing the front,
    // 640x360 with empty space on both sides, transparent background, 1.6 s loop.
    private static final Image IMAGE = ImageLoader.load("khalid.gif");

    private int burnTimer;   // counts ticks: a zombie (200 health) burns down in about 5 s

    public Khalid(int row, int col) {
        super("Khalid", row, col, HEALTH);
        showPart(140, 0, 354, 360);   // only the middle of khalid.gif, where he and his fire are
        resizeView(116, 125);        // a bit wider than one square: the fire above his head takes room
    }

    /** Every 3 ticks: burns every zombie that is eating Khalid. */
    @Override
    public void useAbility(GamePanel game) {
        burnTimer++;
        if (burnTimer < BURN_EVERY) {
            return;
        }
        burnTimer = 0;
        for (Zombie zombie : game.getZombies()) {
            if (zombie.getTarget() == this) {
                zombie.takeDamage(BURN_DAMAGE);
            }
        }
    }

    @Override
    public String describeAbility() {
        return "Fire: burns zombies that eat him";
    }

    @Override
    public Image chooseImage() {
        return IMAGE;
    }
}
