package pvz;

import javafx.scene.image.Image;

/**
 * CONCRETE CLASS (inherits SpecialCharacter): a bomb.
 * omar.gif is 3 seconds long: Omar stands in his fire for 1.5 s, then the explosion.
 * The game follows the GIF: the zombies in the 3x3 squares around him are destroyed
 * when the explosion appears (1.5 s), and he is gone when the GIF ends (3 s).
 */
public class Omar extends SpecialCharacter {

    private static final double EXPLODE_TIME = 1.5;   // seconds: the explosion starts in omar.gif (frame 15)
    private static final double GONE_TIME = 3.0;      // seconds: omar.gif ends
    private static final int EXPLOSION_DAMAGE = 1800;
    private static final int RADIUS = 1;            // 1 square in every direction = 3x3

    // IMAGE: omar.gif
    // What it is: Omar standing in a fire aura (1.5 s) and then a big explosion (1.5 s),
    // 360x640, transparent background, 3 s, 30 frames.
    private static final String IMAGE_FILE = "omar.gif";

    private final Image image;     // his own copy, so the GIF starts from its first frame when he is planted
    private final long startTime;  // when his GIF started (System.nanoTime)
    private boolean exploded;

    public Omar(int row, int col) {
        super("Omar", row, col, 300);
        image = ImageLoader.load(IMAGE_FILE);
        startTime = System.nanoTime();     // the GIF plays by the clock, so Omar follows the same clock
        showPart(0, 20, 360, 620);    // cut a little empty space above and below
    }

    /** Explodes once when the GIF shows the explosion, and is removed when the GIF ends. */
    @Override
    public void useAbility(GamePanel game) {
        double seconds = (System.nanoTime() - startTime) / 1e9;
        if (!exploded && seconds >= EXPLODE_TIME) {
            game.damageZombiesInArea(row, col, RADIUS, EXPLOSION_DAMAGE);
            exploded = true;
        }
        if (seconds >= GONE_TIME) {
            health = 0;                // used up: the game removes him
        }
    }

    public boolean hasExploded() {
        return exploded;
    }

    @Override
    public String describeAbility() {
        return "Bomb: destroys zombies in a 3x3 area";
    }

    @Override
    public Image chooseImage() {
        return image;
    }
}
