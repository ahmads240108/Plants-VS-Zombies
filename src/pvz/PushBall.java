package pvz;

import javafx.scene.image.Image;

/**
 * CONCRETE CLASS (inherits Projectile): the ball Fares throws.
 * 10 damage and pushes the zombie back one square (80 px).
 */
public class PushBall extends Projectile {

    public static final int DAMAGE = 10;
    public static final int PUSH_PIXELS = 80;

    // IMAGE: ball.png
    // What it is: the red MIU bean bag Fares throws, flying to the RIGHT with speed
    // lines behind it, transparent background, wide (about 160x99), shown about 52x32.
    private static final Image IMAGE = ImageLoader.load("ball.png");

    public PushBall(double x, int row) {
        super(x, row, 300, 52, 34);   // 300 pixels per second, fits in 52x34
    }

    @Override
    public void onHit(Zombie zombie) {
        zombie.takeDamage(DAMAGE);
        zombie.pushBack(PUSH_PIXELS);
    }

    @Override
    public Image chooseImage() {
        return IMAGE;
    }
}
