package pvz;

import javafx.animation.Interpolator;
import javafx.animation.TranslateTransition;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;

/**
 * CONCRETE CLASS: a sun the player clicks to collect (+25).
 * It falls to its spot with a TranslateTransition on Y (Lecture 10),
 * then disappears after 10 seconds if nobody clicks it.
 */
public class Sun {

    public static final int VALUE = 25;
    public static final int SIZE = 70;
    private static final int LIFETIME = 600;        // ticks on the ground (10 s)
    private static final double FALL_SPEED = 90;    // pixels per second

    // IMAGE: sun.png
    // What it is: the glowing yellow sun, transparent background. Drawn at 70x70.
    // Also used as the icon next to the sun counter.
    private static final Image IMAGE = ImageLoader.load("sun.png");

    private final double targetY;
    private int landedTicks;
    private boolean landed;
    private final ImageView view;
    private final TranslateTransition fall;

    public Sun(double x, double y, double targetY) {
        this.targetY = targetY;
        view = new ImageView(IMAGE);
        view.setFitWidth(SIZE);
        view.setFitHeight(SIZE);
        view.setLayoutX(x);
        view.setTranslateY(y);

        fall = new TranslateTransition();
        fall.setNode(view);
        fall.setInterpolator(Interpolator.LINEAR);   // fall at the same speed the whole way (no speeding up / slowing down)
        fall.setOnFinished(e -> landed = true);    // event: it reached its spot
    }

    /** Starts falling from where it is down to targetY. */
    public void startFalling() {
        double distance = targetY - view.getTranslateY();
        if (distance <= 0) {
            landed = true;
            return;
        }
        fall.setDuration(Duration.seconds(distance / FALL_SPEED));
        fall.setByY(distance);                      // move DOWN along Y
        fall.play();
    }

    /** Counts the time it has been lying on the ground. */
    public void update() {
        if (landed) {
            landedTicks++;
        }
    }

    public boolean isExpired() {
        return landedTicks > LIFETIME;
    }

    /** Stops the fall (when it is collected or the game ends). */
    public void stopFalling() {
        fall.stop();
    }

    public boolean isLanded() {
        return landed;
    }

    public ImageView getView() {
        return view;
    }

    public static Image getImage() {
        return IMAGE;
    }
}
