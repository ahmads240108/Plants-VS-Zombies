package pvz;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

/**
 * CONCRETE CLASS: a clickable seed card in the top bar, used to pick what to plant.
 * It knows its plant's name, price (sun), recharge time and card picture,
 * and it creates the plant when the player plants it.
 * It has its own ImageView in the top bar; GamePanel makes it see-through when it
 * costs too much or is still recharging, and handles clicks on it.
 */
public class SeedCard {

    public static final int W = 60;
    public static final int H = 74;

    private final PlantType type;
    private final int x;
    private final int y;
    private final String name;
    private final int cost;
    private final int cooldownTicks;   // recharge time (60 ticks = 1 s)
    private final Image image;
    private int cooldown;              // recharge time left
    private final ImageView view;

    public SeedCard(PlantType type, int x, int y) {
        this.type = type;
        this.x = x;
        this.y = y;

        // each plant's name, price (sun), recharge time (ticks) and card picture
        switch (type) {
            case SUNFLOWER:
                name = "Sunflower";
                cost = 50;
                cooldownTicks = 450;
                // IMAGE: card_sunflower.png
                // What it is: the Sunflower seed card, price 50, fitted into 60x74 (keeps its shape).
                image = ImageLoader.load("card_sunflower.png");
                break;
            case PEASHOOTER:
                name = "Peashooter";
                cost = 100;
                cooldownTicks = 450;
                // IMAGE: card_peashooter.png
                // What it is: the Peashooter seed card, price 100, fitted into 60x74 (keeps its shape).
                image = ImageLoader.load("card_peashooter.png");
                break;
            case WALLNUT:
                name = "Wall-nut";
                cost = 50;
                cooldownTicks = 1800;
                // IMAGE: card_wallnut.png
                // What it is: the Wall-nut seed card, price 50, fitted into 60x74 (keeps its shape).
                image = ImageLoader.load("card_wallnut.png");
                break;
            case KHALID:
                name = "Khalid";
                cost = SpecialCharacter.COST;
                cooldownTicks = 1800;
                // IMAGE: card_khalid.png
                // What it is: the Khalid seed card, price 200, fitted into 60x74 (keeps its shape).
                image = ImageLoader.load("card_khalid.png");
                break;
            case SAL7A:
                name = "Sal7a";
                cost = SpecialCharacter.COST;
                cooldownTicks = 900;
                // IMAGE: card_sal7a.png
                // What it is: the Sal7a seed card, price 200, fitted into 60x74 (keeps its shape).
                image = ImageLoader.load("card_sal7a.png");
                break;
            case OMAR:
                name = "Omar";
                cost = SpecialCharacter.COST;
                cooldownTicks = 2400;
                // IMAGE: card_omar.png
                // What it is: the Omar seed card, price 200, fitted into 60x74 (keeps its shape).
                image = ImageLoader.load("card_omar.png");
                break;
            case FARES:
                name = "Fares";
                cost = SpecialCharacter.COST;
                cooldownTicks = 900;
                // IMAGE: card_fares.png
                // What it is: the Fares seed card, price 200, fitted into 60x74 (keeps its shape).
                image = ImageLoader.load("card_fares.png");
                break;
            default: // SALMA
                name = "Salma";
                cost = Salma.COST;
                cooldownTicks = 2400;
                // IMAGE: card_salma.png
                // What it is: the Salma seed card (pixel art, her face red and fire in her hands),
                // price 150, 120x180, fitted into 60x74 (keeps its shape).
                image = ImageLoader.load("card_salma.png");
                break;
        }
        view = new ImageView(image);
        view.setFitWidth(W);
        view.setFitHeight(H);
        view.setPreserveRatio(true);    // cards have different shapes: fit inside 60x74 without stretching
        view.setLayoutX(x);
        view.setLayoutY(y);
    }

    /** Creates the plant this card sells, in the given lawn square. */
    public Plant createPlant(int row, int col) {
        switch (type) {
            case SUNFLOWER:
                return new Sunflower(row, col);
            case PEASHOOTER:
                return new Peashooter(row, col);
            case WALLNUT:
                return new WallNut(row, col);
            case KHALID:
                return new Khalid(row, col);
            case SAL7A:
                return new Sal7a(row, col);
            case OMAR:
                return new Omar(row, col);
            case FARES:
                return new Fares(row, col);
            default: // SALMA
                return new Salma(row, col);
        }
    }

    public void update() {
        if (cooldown > 0) {
            cooldown--;
        }
    }

    public void startCooldown() {
        cooldown = cooldownTicks;
    }

    public boolean isReady() {
        return cooldown == 0;
    }

    /** 1.0 = just used, 0.0 = ready (GamePanel uses it to draw the shrinking dark part). */
    public double calculateCooldownFraction() {
        return (double) cooldown / cooldownTicks;
    }


    public PlantType getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public int getCost() {
        return cost;
    }

    public int getCooldownTicks() {
        return cooldownTicks;
    }

    public Image getImage() {
        return image;
    }

    public ImageView getView() {
        return view;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }
}
