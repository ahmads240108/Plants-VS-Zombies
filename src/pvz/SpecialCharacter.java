package pvz;

/**
 * ABSTRACT CLASS (inherits Plant, implements SpecialAbility): what the five
 * special characters share — a name, the usual cost of 200 sun (Salma: 150), and "every tick, use the ability".
 */
public abstract class SpecialCharacter extends Plant implements SpecialAbility {

    public static final int COST = 200;
    public static final double VIEW_W = 100;    // bigger than the plants (90x110): about one lawn square
    public static final double VIEW_H = 125;

    private final String name;

    protected SpecialCharacter(String name, int row, int col, int health) {
        super(row, col, health);
        this.name = name;
        resizeView(VIEW_W, VIEW_H);
    }

    public String getName() {
        return name;
    }

    /** Every special character's turn is simply: use its ability. */
    @Override
    public void update(GamePanel game) {
        useAbility(game);
    }
}
