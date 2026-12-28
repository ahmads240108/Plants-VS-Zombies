package pvz;

import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.scene.image.Image;
import javafx.util.Duration;

/**
 * CONCRETE CLASS (inherits SpecialCharacter): an angry girl who grows until she explodes.
 *
 *  - Every 5 seconds she gets bigger (ScaleTransition, Lecture 10): x1.15, x1.3, x1.5.
 *  - The 3rd time is her maximum: she turns red (salma_angry.gif starts from its first frame),
 *    fire grows at her feet, and when the GIF shows the explosion (1.3 s) every zombie in the
 *    3x3 squares around her is destroyed. When the GIF ends (3 s) she is gone.
 *  - Zombies can still eat her before she explodes, so protect her.
 */
public class Salma extends SpecialCharacter {

    public static final int COST = 150;                        // her card's price (the others cost 200)
    private static final int HEALTH = 600;
    private static final int GROW_EVERY = 300;                 // ticks = 5 seconds between growths
    private static final double[] SIZES = {1.15, 1.3, 1.5};    // her size after growth 1, 2 and 3 (3 = maximum)
    private static final double GROW_SECONDS = 0.5;            // how long one growth animation takes
    private static final double EXPLODE_TIME = 1.3;            // seconds into salma_angry.gif: the explosion appears (frame 13)
    private static final double GONE_TIME = 3.0;               // seconds: salma_angry.gif ends
    private static final int EXPLOSION_DAMAGE = 1800;
    private static final int RADIUS = 1;                       // 1 square in every direction = 3x3

    // IMAGE: salma.gif
    // What it is: Salma standing, angry, in a white sweater and black hijab with steam puffs
    // above her head, 360x640, transparent background, 3 s loop. Shown while she grows.
    private static final Image CALM_IMAGE = ImageLoader.load("salma.gif");

    // IMAGE: salma_angry.gif
    // What it is: Salma with a red face, fire growing at her feet, then a big explosion
    // (from frame 13 = 1.3 s), 360x640, transparent background, 3 s, 30 frames.
    private static final String ANGRY_FILE = "salma_angry.gif";

    private int growTimer;
    private int growths;              // 0, 1, 2 or 3 (3 = maximum)
    private Image angryImage;         // her own copy, made at the 3rd growth, so the GIF starts from its first frame
    private long angryStart;          // when angryImage started (System.nanoTime)
    private boolean exploded;

    public Salma(int row, int col) {
        super("Salma", row, col, HEALTH);
        showPart(20, 40, 320, 600);   // cut empty space around her (the explosion still fits)
    }

    /** Grows every 5 s; after the 3rd growth, explodes with the GIF. */
    @Override
    public void useAbility(GamePanel game) {
        if (growths < SIZES.length) {
            growTimer++;
            if (growTimer == GROW_EVERY) {
                growTimer = 0;
                grow();
            }
            return;
        }

        // maximum size: follow salma_angry.gif's clock
        double seconds = (System.nanoTime() - angryStart) / 1e9;
        if (!exploded && seconds >= EXPLODE_TIME) {
            game.damageZombiesInArea(row, col, RADIUS, EXPLOSION_DAMAGE);
            exploded = true;
        }
        if (seconds >= GONE_TIME) {
            health = 0;                // used up: the game removes her
        }
    }

    /** One growth: a smooth bigger size, feet stay on the ground. The 3rd one turns her red. */
    private void grow() {
        double size = SIZES[growths];
        growths++;

        ScaleTransition bigger = new ScaleTransition(Duration.seconds(GROW_SECONDS), view);
        bigger.setToX(size);
        bigger.setToY(size);

        // scaling grows from the middle, so move her up by half the extra height to keep her feet in place
        double height = view.getBoundsInLocal().getHeight();
        TranslateTransition up = new TranslateTransition(Duration.seconds(GROW_SECONDS), view);
        up.setToY(-(size - 1) * height / 2);

        bigger.play();
        up.play();

        if (isAtMaximum()) {
            angryImage = ImageLoader.load(ANGRY_FILE);
            angryStart = System.nanoTime();
        }
    }

    public boolean isAtMaximum() {
        return growths == SIZES.length;
    }

    public int countGrowths() {
        return growths;
    }

    public boolean hasExploded() {
        return exploded;
    }

    @Override
    public String describeAbility() {
        return "Grows 3 times, then explodes in a 3x3 area";
    }

    @Override
    public Image chooseImage() {
        return angryImage != null ? angryImage : CALM_IMAGE;
    }
}
