package pvz;

import javafx.animation.Interpolator;
import javafx.animation.TranslateTransition;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;

/**
 * CONCRETE CLASS: the lawn mower at the house end of each row (one per row).
 * When a zombie reaches it, it drives to the right across the whole row with a
 * TranslateTransition on X (Lecture 10) and destroys every zombie it touches.
 * Each mower works only once; after that, a zombie in that row can reach the house.
 */
public class LawnMower {

    public static final double VIEW_W = 70;
    public static final double VIEW_H = 58;
    private static final double START_X = GamePanel.LAWN_X - 78;   // on the path between the house and the grass
    private static final double SPEED = 300;                       // pixels per second
    private static final int MOW_DAMAGE = 100000;                  // destroys any zombie

    // IMAGE: lawn_mower.png
    // What it is: a red lawn mower facing RIGHT, transparent background, 200x164, shown 70x58.
    private static final Image IMAGE = ImageLoader.load("lawn_mower.png");

    private final int row;
    private boolean running;
    private boolean used;
    private final ImageView view;
    private final TranslateTransition move;

    public LawnMower(int row) {
        this.row = row;
        view = new ImageView(IMAGE);
        view.setFitWidth(VIEW_W);
        view.setFitHeight(VIEW_H);
        view.setPreserveRatio(true);
        view.setLayoutY(GamePanel.LAWN_Y + (row + 1) * GamePanel.CELL_H - VIEW_H - 12);
        view.setTranslateX(START_X);

        move = new TranslateTransition();
        move.setNode(view);
        move.setInterpolator(Interpolator.LINEAR);       // same speed the whole way
        move.setOnFinished(e -> {                        // event: it left the screen
            running = false;
            used = true;
        });
    }

    /** Starts driving from where it is to the right edge of the screen. */
    public void start() {
        running = true;
        double distance = GamePanel.WIDTH - calculateX();
        move.setDuration(Duration.seconds(distance / SPEED));
        move.setByX(distance);                           // move RIGHT along X
        move.play();
    }

    /** While driving: destroys every zombie in its row that it touches. */
    public void update(GamePanel game) {
        if (!running) {
            return;
        }
        for (Zombie zombie : game.getZombies()) {
            if (touches(zombie)) {
                zombie.takeDamage(MOW_DAMAGE);
            }
        }
    }

    /** True if this zombie is in the mower's row and its body overlaps the mower. */
    public boolean touches(Zombie zombie) {
        return zombie.getRow() == row
                && zombie.calculateBodyLeft() <= calculateRight()
                && zombie.calculateBodyRight() >= calculateX();
    }

    /** Ready = still waiting at the house (not started, not used). */
    public boolean isReady() {
        return !running && !used;
    }

    public boolean isRunning() {
        return running;
    }

    public boolean isUsed() {
        return used;
    }

    /** Stops it (when the game ends). */
    public void stopMoving() {
        move.stop();
    }

    /** Left edge: where the TranslateTransition has moved it to. */
    public double calculateX() {
        return view.getTranslateX();
    }

    public double calculateRight() {
        return calculateX() + VIEW_W;
    }

    public int getRow() {
        return row;
    }

    public ImageView getView() {
        return view;
    }
}
