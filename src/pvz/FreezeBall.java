package pvz;

import javafx.scene.image.Image;

/**
 * CONCRETE CLASS (inherits Projectile): Sal7a's freeze ball.
 * 20 damage and the zombie walks at half speed for 3 seconds.
 */
public class FreezeBall extends Projectile {

    public static final int DAMAGE = 20;
    public static final int SLOW_TICKS = 180; // 3 s

    // IMAGE: freeze_ball.png
    // What it is: Sal7a's ice fist flying to the RIGHT with an icy trail behind it,
    // transparent background, wide (about 172x99), shown about 56x32.
    private static final Image IMAGE = ImageLoader.load("freeze_ball.png");

    public FreezeBall(double x, int row) {
        super(x, row, 360, 56, 34);   // 360 pixels per second, fits in 56x34
    }

    @Override
    public void onHit(Zombie zombie) {
        zombie.takeDamage(DAMAGE);
        zombie.slowDown(SLOW_TICKS);
    }

    @Override
    public Image chooseImage() {
        return IMAGE;
    }
}
