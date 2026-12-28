package pvz;

import javafx.scene.image.Image;

/**
 * CONCRETE CLASS (inherits Zombie): wears a traffic cone that gives extra health.
 * When the cone is destroyed it looks and acts like a normal zombie.
 */
public class ConeheadZombie extends Zombie {

    private static final int NORMAL_HEALTH = 200;
    private static final int CONE_HEALTH = 360;

    // IMAGE: conehead_walk.gif
    // What it is: the animated zombie with an orange traffic cone on its head,
    // WALKING to the LEFT. Same size as zombie_walk.gif.
    private static final Image CONE_WALK_IMAGE = ImageLoader.load("conehead_walk.gif");

    // IMAGE: conehead_eat.gif
    // What it is: the cone zombie standing still and EATING toward the LEFT.
    // Same size as zombie_walk.gif.
    private static final Image CONE_EAT_IMAGE = ImageLoader.load("conehead_eat.gif");

    public ConeheadZombie(int row) {
        super(row, NORMAL_HEALTH + CONE_HEALTH, GamePanel.WIDTH);
    }

    public boolean hasCone() {
        return health > NORMAL_HEALTH;
    }

    @Override
    protected Image chooseWalkImage() {
        return hasCone() ? CONE_WALK_IMAGE : super.chooseWalkImage();
    }

    /** With the cone: the cone eating picture (there is no burning picture with a cone yet). */
    @Override
    protected Image chooseEatImage() {
        return hasCone() ? CONE_EAT_IMAGE : super.chooseEatImage();
    }
}
