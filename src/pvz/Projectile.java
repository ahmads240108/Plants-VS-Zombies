package pvz;

import javafx.animation.Interpolator;
import javafx.animation.TranslateTransition;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;

/**
 * ABSTRACT CLASS: anything that flies right along a row and hits a zombie.
 * It flies with a TranslateTransition on X (Lecture 10).
 * Pea, FreezeBall and PushBall inherit the flying; each decides what happens on a hit.
 */
public abstract class Projectile {

    protected int row;
    protected double speed;          // pixels per second
    private boolean active = true;
    private final ImageView view;
    private final TranslateTransition move;

    /** width x height = the box its picture is fitted into (the picture keeps its shape). */
    protected Projectile(double startX, int row, double speed, double width, double height) {
        this.row = row;
        this.speed = speed;
        view = new ImageView();
        view.setFitWidth(width);
        view.setFitHeight(height);
        view.setPreserveRatio(true);
        view.setLayoutY(calculateY() - height / 2);   // its middle on the shooting line
        view.setTranslateX(startX);

        move = new TranslateTransition();
        move.setNode(view);
        move.setInterpolator(Interpolator.LINEAR);   // fly at the same speed the whole way (no speeding up / slowing down)
        move.setOnFinished(e -> active = false);   // event: it left the screen without hitting anything
    }

    /** Starts flying from where it is to the right edge of the screen. */
    public void launch() {
        view.setImage(chooseImage());
        double distance = GamePanel.WIDTH - calculateX();
        move.setDuration(Duration.seconds(distance / speed));
        move.setByX(distance);                     // move RIGHT along X
        move.play();
    }

    /** What happens to the zombie it hits. */
    public abstract void onHit(Zombie zombie);

    public abstract Image chooseImage();

    /** The shooting line: level with the shooter's mouth (the middle of the picture goes here). */
    public int calculateY() {
        return GamePanel.LAWN_Y + row * GamePanel.CELL_H + 43;
    }

    /** Where the TranslateTransition has moved it to. */
    public double calculateX() {
        return view.getTranslateX();
    }

    public double calculateCenterX() {
        return calculateX() + view.getFitWidth() / 2;
    }

    public int getRow() {
        return row;
    }

    public boolean isActive() {
        return active;
    }

    /** Stops it after a hit. */
    public void deactivate() {
        active = false;
        move.stop();
    }

    public ImageView getView() {
        return view;
    }
}
