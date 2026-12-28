package pvz;

import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

/**
 * ABSTRACT CLASS: everything that is planted in a lawn square.
 * Each plant has its own ImageView (its picture on the screen) and says WHICH picture
 * to show with chooseImage(); GamePanel adds the ImageView to the game screen.
 */
public abstract class Plant {

    public static final double VIEW_W = 90;
    public static final double VIEW_H = 110;

    protected int row;
    protected int col;
    protected int health;
    protected ImageView view;

    protected Plant(int row, int col, int health) {
        this.row = row;
        this.col = col;
        this.health = health;
        view = new ImageView();
        view.setFitWidth(VIEW_W);
        view.setFitHeight(VIEW_H);
        view.setPreserveRatio(true);
    }

    /** Changes the box the picture is fitted into (special characters are bigger). */
    protected void resizeView(double width, double height) {
        view.setFitWidth(width);
        view.setFitHeight(height);
    }

    /** Shows only this part of the picture (x, y, w, h in the GIF's pixels): cuts the empty space around a character. */
    protected void showPart(double x, double y, double w, double h) {
        view.setViewport(new Rectangle2D(x, y, w, h));
    }

    /** Called 60 times per second by the game. */
    public abstract void update(GamePanel game);

    /** The picture to show for this plant right now. */
    public abstract Image chooseImage();

    /** Puts the right picture in the ImageView (a Wall-nut changes when it cracks). */
    public void refreshImage() {
        Image image = chooseImage();
        if (view.getImage() != image) {
            view.setImage(image);
            placeInSquare();
        }
    }

    /** Stands the picture on the bottom of its square, in the middle (pictures have different shapes). */
    private void placeInSquare() {
        double w = view.getBoundsInLocal().getWidth();
        double h = view.getBoundsInLocal().getHeight();
        view.setLayoutX(calculateX() + (GamePanel.CELL_W - w) / 2);
        view.setLayoutY(calculateY() + GamePanel.CELL_H - h - 4);
    }

    public void takeDamage(int amount) {
        health -= amount;
    }

    public boolean isDead() {
        return health <= 0;
    }

    public int getHealth() {
        return health;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public ImageView getView() {
        return view;
    }

    /** Left edge of this plant's square in pixels. */
    public int calculateX() {
        return GamePanel.LAWN_X + col * GamePanel.CELL_W;
    }

    /** Top edge of this plant's square in pixels. */
    public int calculateY() {
        return GamePanel.LAWN_Y + row * GamePanel.CELL_H;
    }
}
