package pvz;

import javafx.scene.image.Image;

/**
 * CONCRETE CLASS (inherits Projectile): the Peashooter's pea. 20 damage.
 */
public class Pea extends Projectile {

    public static final int DAMAGE = 20;

    // IMAGE: pea.png
    // What it is: a small shiny green pea, about 20x20 px, transparent background.
    private static final Image IMAGE = ImageLoader.load("pea.png");

    public Pea(double x, int row) {
        super(x, row, 360, 26, 26);   // 360 pixels per second, shown 26x26
    }

    @Override
    public void onHit(Zombie zombie) {
        zombie.takeDamage(DAMAGE);
    }

    @Override
    public Image chooseImage() {
        return IMAGE;
    }
}
