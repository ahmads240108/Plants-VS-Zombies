package pvz;

import javafx.animation.Interpolator;
import javafx.animation.TranslateTransition;
import javafx.scene.effect.Light;
import javafx.scene.effect.Lighting;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.util.Duration;

/**
 * CONCRETE CLASS: a normal zombie. It walks left along its row with a
 * TranslateTransition on X (Lecture 10), and eats any plant in its way.
 *
 * Position: the zombie's x is its ImageView's translateX. Its body is the part
 * from x+20 to x+70; projectiles and explosions hit the body.
 */
public class Zombie {

    public static final double VIEW_W = 90;
    public static final double VIEW_H = 130;
    public static final double SPEED = 21;        // pixels per second (was 18)
    public static final double HOUSE_X = GamePanel.LAWN_X - 90;   // walking ends here = it reached the house
    private static final int BITE_DAMAGE = 1;     // per tick = 60 per second

    /** The frozen look: an icy blue light on the zombie's own picture (no extra picture needed). */
    private static final Lighting FROZEN_LOOK = createFrozenLook();

    // IMAGE: zombie_walk.gif
    // What it is: the animated regular zombie (grey-green skin, brown suit, red tie)
    // WALKING to the LEFT, about 80x110 px, transparent background.
    private static final Image WALK_IMAGE = ImageLoader.load("zombie_walk.gif");

    // IMAGE: zombie_eat.gif
    // What it is: the same zombie standing still and EATING toward the LEFT.
    // Same size as zombie_walk.gif.
    private static final Image EAT_IMAGE = ImageLoader.load("zombie_eat.gif");

    // IMAGE: zombie_eat_on_fire.gif
    // What it is: the same zombie EATING toward the LEFT while it is on fire
    // (flames on its head and body). Same size as zombie_eat.gif (441x586), 2 s loop.
    // Shown while it is eating Khalid.
    private static final Image BURN_IMAGE = ImageLoader.load("zombie_eat_on_fire.gif");

    protected int row;
    protected int health;
    private Plant target;          // the plant it is eating right now (null = walking)
    private int slowTimer;         // > 0 while frozen by Sal7a
    private boolean reachedHouse;
    private final ImageView view;
    private final TranslateTransition move;

    /** New zombie that enters from the right edge. */
    public Zombie(int row) {
        this(row, 200, GamePanel.WIDTH);
    }

    /** Zombie with its own health and start position (used by ConeheadZombie). */
    public Zombie(int row, int health, double startX) {
        this.row = row;
        this.health = health;
        view = new ImageView();
        view.setFitWidth(VIEW_W);
        view.setFitHeight(VIEW_H);
        view.setPreserveRatio(true);
        view.setLayoutY(GamePanel.LAWN_Y + (row + 1) * GamePanel.CELL_H - VIEW_H - 5);
        view.setTranslateX(startX);
        view.setImage(chooseImage());

        move = new TranslateTransition();
        move.setNode(view);
        move.setInterpolator(Interpolator.LINEAR);   // walk at the same speed the whole way (no speeding up / slowing down)
        move.setOnFinished(e -> reachedHouse = true);   // event: the walk is over = it reached the house
    }

    /** Starts (or restarts) the walk from where it is now to the house. */
    public void startWalking() {
        double distance = calculateX() - HOUSE_X;
        move.stop();
        if (distance <= 0) {
            reachedHouse = true;
            return;
        }
        move.setDuration(Duration.seconds(distance / SPEED));
        move.setByX(-distance);                          // move LEFT along X
        move.setRate(isSlowed() ? 0.5 : 1);
        move.play();
    }

    /** Called 60 times per second: eat, or keep walking; count down the freeze. */
    public void update(GamePanel game) {
        if (target != null && target.isDead()) {
            target = null;
            move.play();                                 // plant eaten: walk on
        }
        if (target == null) {
            Plant plant = game.findPlantAt(row, calculateMouthX());
            if (plant != null) {
                target = plant;
                move.pause();                            // stop to eat
            }
        }
        if (target != null && (!isSlowed() || slowTimer % 2 == 0)) {
            target.takeDamage(BITE_DAMAGE);              // frozen: bites every other tick = half as fast
        }
        if (slowTimer > 0) {
            slowTimer--;
            if (slowTimer == 0) {
                move.setRate(1);                         // freeze is over: normal speed
                view.setEffect(null);                    // and normal colours
            }
        }
        Image image = chooseImage();
        if (view.getImage() != image) {
            view.setImage(image);
        }
    }

    /** Sal7a's freeze ball: icy blue, walks and eats at half speed for this many ticks. */
    public void slowDown(int ticks) {
        slowTimer = ticks;
        move.setRate(0.5);
        view.setEffect(FROZEN_LOOK);
    }

    /** Light-blue light from straight above, flat surface: tints the picture icy blue, keeps its shape. */
    private static Lighting createFrozenLook() {
        Lighting look = new Lighting(new Light.Distant(0, 90, Color.rgb(120, 190, 255)));
        look.setSurfaceScale(0);
        look.setDiffuseConstant(1.2);
        look.setSpecularConstant(0.4);
        return look;
    }

    public boolean isSlowed() {
        return slowTimer > 0;
    }

    /** Fares' ball: pushed back to the right, lets go of the plant, and walks again from there. */
    public void pushBack(int pixels) {
        move.stop();
        view.setTranslateX(calculateX() + pixels);
        target = null;
        startWalking();
    }

    /** Stops the walk (when the zombie dies or the game ends). */
    public void stopMoving() {
        move.stop();
    }

    public Image chooseImage() {
        return isEating() ? chooseEatImage() : chooseWalkImage();
    }

    protected Image chooseWalkImage() {
        return WALK_IMAGE;
    }

    /** Eating picture: on fire while eating Khalid, normal otherwise. */
    protected Image chooseEatImage() {
        return isBurning() ? BURN_IMAGE : EAT_IMAGE;
    }

    public boolean isEating() {
        return target != null;
    }

    /** True while it is eating Khalid (his fire burns it). */
    public boolean isBurning() {
        return target instanceof Khalid;
    }

    public boolean hasReachedHouse() {
        return reachedHouse;
    }

    /** The zombie's x: where the TranslateTransition has moved it to. */
    public double calculateX() {
        return view.getTranslateX();
    }

    /** The point where the zombie bites (a little inside its left edge). */
    public int calculateMouthX() {
        return (int) calculateX() + 20;
    }

    public double calculateBodyLeft() {
        return calculateX() + 20;
    }

    public double calculateBodyRight() {
        return calculateX() + 70;
    }

    public boolean isHitBy(Projectile p) {
        return p.getRow() == row
                && p.calculateCenterX() >= calculateBodyLeft()
                && p.calculateCenterX() <= calculateBodyRight();
    }

    public void takeDamage(int amount) {
        health -= amount;
    }

    public boolean isDead() {
        return health <= 0;
    }

    public Plant getTarget() {
        return target;
    }

    public int getHealth() {
        return health;
    }

    public int getRow() {
        return row;
    }

    public ImageView getView() {
        return view;
    }
}
