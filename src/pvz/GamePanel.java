package pvz;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import javafx.animation.AnimationTimer;
import javafx.animation.PauseTransition;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

/**
 * The game screen (a JavaFX Pane). It holds the lawn and everything on it.
 *
 *  - Moving:  zombies, projectiles and suns move by themselves with TranslateTransitions.
 *  - Rules:   an AnimationTimer runs updateGame() 60 times per second: plants act,
 *             zombies eat, hits are checked, dead things are removed, win/lose is checked.
 *  - Events:  click a seed card, then a lawn square to plant; click suns to collect them;
 *             right click cancels the card; "Menu" and "Back to menu" buttons.
 */
public class GamePanel extends Pane {

    // ---- layout: the lawn picture is shown at 1100 x 771 ----
    public static final int WIDTH = 1100;
    public static final int HEIGHT = 771;
    public static final int ROWS = 5;
    public static final int COLS = 9;
    public static final int LAWN_X = 188;   // where the grass squares start on the lawn picture
    public static final int LAWN_Y = 95;
    public static final int CELL_W = 100;
    public static final int CELL_H = 129;

    // ---- rules ----
    private static final int START_SUN = 150;
    private static final int TOTAL_ZOMBIES = 30;         // was 25
    private static final int FIRST_ZOMBIE_TICK = 900;    // 15 s to set up first (was 20 s)
    private static final int POINTS_PER_ZOMBIE = 150;    // was 100
    private static final int WIN_BONUS = 2000;           // was 1000
    private static final long TICK_NANOS = 1_000_000_000L / 60;
    private static final long MAX_CATCH_UP = TICK_NANOS * 6;      // at most 0.1 s of game steps in one go

    // IMAGE: lawn.png
    // What it is: the daytime front yard — house on the left, fence at the top and the
    // striped lawn of 9 columns x 5 rows. Any size with the same shape as 2464x1728;
    // it is stretched to 1100x771.
    private static final Image LAWN_IMAGE = ImageLoader.load("lawn.png");

    private final Player player;
    private final UserManager manager;
    private final Random random = new Random();
    private final AnimationTimer loop;

    private final Plant[][] grid = new Plant[ROWS][COLS];
    private final ArrayList<Zombie> zombies = new ArrayList<>();
    private final ArrayList<Projectile> projectiles = new ArrayList<>();
    private final ArrayList<Sun> suns = new ArrayList<>();
    private final ArrayList<SeedCard> cards = new ArrayList<>();
    private final LawnMower[] mowers = new LawnMower[ROWS];      // one per row

    // IMAGE: zombie_burnt.gif
    // What it is: a zombie burnt black by Omar's explosion, crumbling into a pile of ash,
    // 419x577, 29 frames, about 2.7 s, transparent background.
    private static final String ASH_FILE = "zombie_burnt.gif";
    private static final double ASH_SECONDS = 2.74;              // how long zombie_burnt.gif lasts

    private final Label sunLabel = new Label();
    private final Label infoLabel = new Label();
    private SeedCard selectedCard;
    private int sunAmount = START_SUN;
    private int tick;
    private int nextSkySunTick = 300;
    private int nextZombieTick = FIRST_ZOMBIE_TICK;
    private int zombiesSpawned;
    private int zombiesKilled;
    private GameState state = GameState.PLAYING;

    public GamePanel(Player player, UserManager manager) {
        this.player = player;
        this.manager = manager;
        setPrefSize(WIDTH, HEIGHT);

        // the lawn: clicking it plants the selected card
        ImageView lawn = new ImageView(LAWN_IMAGE);
        lawn.setFitWidth(WIDTH);
        lawn.setFitHeight(HEIGHT);
        lawn.setOnMouseClicked(e -> handleLawnClick(e));
        getChildren().add(lawn);

        // a lawn mower at the house end of every row
        for (int r = 0; r < ROWS; r++) {
            mowers[r] = new LawnMower(r);
            getChildren().add(mowers[r].getView());
        }

        buildTopBar();

        // the game loop: AnimationTimer calls handle() every frame; we run 60 game steps per second
        loop = new AnimationTimer() {
            private long last = -1;
            private long saved;

            @Override
            public void handle(long now) {
                if (last < 0) {
                    last = now;
                    return;
                }
                saved += now - last;
                last = now;
                if (saved > MAX_CATCH_UP) {
                    saved = TICK_NANOS;   // after a pause (e.g. loading a big GIF) do not rush to catch up
                }
                while (saved >= TICK_NANOS && state == GameState.PLAYING) {
                    updateGame();
                    saved -= TICK_NANOS;
                }
            }
        };
    }

    /** Starts the game loop. */
    public void start() {
        loop.start();
    }

    // =====================================================================
    // Top bar: sun counter, 7 seed cards, zombie count / score, Menu button
    // =====================================================================

    private void buildTopBar() {
        ImageView sunIcon = new ImageView(Sun.getImage());
        sunIcon.setFitWidth(44);
        sunIcon.setFitHeight(44);
        sunLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        VBox counter = new VBox(0, sunIcon, sunLabel);
        counter.setAlignment(Pos.CENTER);
        counter.setLayoutX(110);
        counter.setLayoutY(8);
        counter.setPrefSize(70, 74);
        counter.setStyle("-fx-background-color: rgba(235,220,170,0.9); -fx-background-radius: 10;");
        getChildren().add(counter);

        PlantType[] types = PlantType.values();
        for (int i = 0; i < types.length; i++) {
            SeedCard card = new SeedCard(types[i], 190 + i * (SeedCard.W + 6), 8);
            card.getView().setOnMouseClicked(e -> selectCard(card));
            cards.add(card);
            getChildren().add(card.getView());
        }

        infoLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        infoLabel.setTextFill(Color.WHITE);
        infoLabel.setStyle("-fx-background-color: rgba(0,0,0,0.55); -fx-padding: 6; -fx-background-radius: 8;");
        infoLabel.setLayoutX(740);     // after the 8 seed cards
        infoLabel.setLayoutY(12);
        getChildren().add(infoLabel);

        Button menu = new Button("Menu");
        menu.setLayoutX(1020);
        menu.setLayoutY(14);
        menu.setOnAction(e -> quitToMenu());
        getChildren().add(menu);

        refreshTopBar();
    }

    private void refreshTopBar() {
        sunLabel.setText(String.valueOf(sunAmount));
        infoLabel.setText("Zombies: " + zombiesSpawned + "/" + TOTAL_ZOMBIES + "    Score: " + calculateScore());
        for (SeedCard card : cards) {
            boolean usable = card.isReady() && sunAmount >= card.getCost();
            card.getView().setOpacity(usable ? 1.0 : 0.45);
            card.getView().setScaleX(card == selectedCard ? 1.08 : 1.0);
            card.getView().setScaleY(card == selectedCard ? 1.08 : 1.0);
        }
    }

    // =====================================================================
    // Game loop
    // =====================================================================

    /** One step of the game (1/60 of a second). */
    public void updateGame() {
        tick++;
        for (SeedCard card : cards) {
            card.update();
        }

        // a sun falls from the sky every 10-15 seconds
        if (tick >= nextSkySunTick) {
            spawnSkySun();
            nextSkySunTick = tick + 600 + random.nextInt(300);
        }

        // zombies come faster as the level goes on
        if (zombiesSpawned < TOTAL_ZOMBIES && tick >= nextZombieTick) {
            spawnZombie();
            // gap between zombies: starts at 13 s and shrinks to 3 s (was 15 s down to 4 s)
            nextZombieTick = tick + Math.max(180, 780 - zombiesSpawned * 30) + random.nextInt(120);
        }

        // every plant does its own thing (polymorphism)
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (grid[r][c] != null) {
                    grid[r][c].update(this);
                    grid[r][c].refreshImage();
                }
            }
        }

        for (Zombie zombie : zombies) {
            zombie.update(this);
        }

        // lawn mowers: a zombie that reaches a waiting mower starts it; a running mower mows its row
        for (LawnMower mower : mowers) {
            if (mower.isReady()) {
                for (Zombie zombie : zombies) {
                    if (!zombie.isDead() && mower.touches(zombie)) {
                        mower.start();
                        break;
                    }
                }
            }
            mower.update(this);
            if (mower.isUsed()) {
                getChildren().remove(mower.getView());   // it drove off the screen
            }
        }

        // hits: a projectile touching a zombie's body
        for (Projectile p : projectiles) {
            if (!p.isActive()) {
                continue;
            }
            for (Zombie zombie : zombies) {
                if (!zombie.isDead() && zombie.isHitBy(p)) {
                    p.onHit(zombie);            // Pea, FreezeBall or PushBall decides what happens
                    p.deactivate();
                    break;
                }
            }
        }

        for (Sun sun : suns) {
            sun.update();
        }

        removeFinishedObjects();

        // win / lose
        for (Zombie zombie : zombies) {
            if (zombie.hasReachedHouse()) {
                finishGame(false);
                return;
            }
        }
        if (zombiesSpawned == TOTAL_ZOMBIES && zombies.isEmpty()) {
            finishGame(true);
            return;
        }
        refreshTopBar();
    }

    /** Removes used projectiles, dead zombies, old suns and eaten plants (with an Iterator, Lecture 07). */
    private void removeFinishedObjects() {
        Iterator<Projectile> pi = projectiles.iterator();
        while (pi.hasNext()) {
            Projectile p = pi.next();
            if (!p.isActive()) {
                getChildren().remove(p.getView());
                pi.remove();
            }
        }
        Iterator<Zombie> zi = zombies.iterator();
        while (zi.hasNext()) {
            Zombie z = zi.next();
            if (z.isDead()) {
                zombiesKilled++;
                z.stopMoving();
                getChildren().remove(z.getView());
                zi.remove();
            }
        }
        Iterator<Sun> si = suns.iterator();
        while (si.hasNext()) {
            Sun s = si.next();
            if (s.isExpired()) {
                getChildren().remove(s.getView());
                si.remove();
            }
        }
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (grid[r][c] != null && grid[r][c].isDead()) {
                    getChildren().remove(grid[r][c].getView());
                    grid[r][c] = null;
                }
            }
        }
    }

    private void spawnSkySun() {
        int x = LAWN_X + random.nextInt(COLS * CELL_W - Sun.SIZE);
        int targetY = LAWN_Y + random.nextInt(ROWS * CELL_H - Sun.SIZE);
        addSun(new Sun(x, LAWN_Y - Sun.SIZE, targetY));
    }

    private void spawnZombie() {
        int row = random.nextInt(ROWS);
        boolean conehead = zombiesSpawned >= 5 && random.nextInt(100) < 45;   // was: from the 9th, 35%
        addZombie(conehead ? new ConeheadZombie(row) : new Zombie(row));
        zombiesSpawned++;
    }

    public int calculateScore() {
        return zombiesKilled * POINTS_PER_ZOMBIE + (state == GameState.WON ? WIN_BONUS : 0);
    }

    // =====================================================================
    // Methods the plants, zombies and tests call
    // =====================================================================

    public void addProjectile(Projectile p) {
        projectiles.add(p);
        getChildren().add(p.getView());
        p.launch();
    }

    public void addSun(Sun sun) {
        suns.add(sun);
        getChildren().add(sun.getView());
        sun.getView().setOnMouseClicked(e -> collectSun(sun));   // event: click to collect
        sun.startFalling();
    }

    public void addZombie(Zombie zombie) {
        zombies.add(zombie);
        getChildren().add(zombie.getView());
        zombie.startWalking();
    }

    /** Puts a plant in its square. Returns false if the square is taken. */
    public boolean placePlant(Plant plant) {
        if (grid[plant.getRow()][plant.getCol()] != null) {
            return false;
        }
        grid[plant.getRow()][plant.getCol()] = plant;
        plant.refreshImage();
        getChildren().add(plant.getView());
        return true;
    }

    /** True if a zombie that has entered the screen is in this row, to the right of x. */
    public boolean hasZombieAhead(int row, int x) {
        for (Zombie zombie : zombies) {
            if (zombie.getRow() == row && zombie.calculateX() > x - 20 && zombie.calculateX() < WIDTH - 40) {
                return true;
            }
        }
        return false;
    }

    /** The plant whose square contains pixel x in this row, or null. */
    public Plant findPlantAt(int row, int x) {
        if (x < LAWN_X || x >= LAWN_X + COLS * CELL_W) {
            return null;
        }
        return grid[row][(x - LAWN_X) / CELL_W];
    }

    /** Omar's explosion: damages every zombie within `radius` squares of (row, col). */
    public void damageZombiesInArea(int row, int col, int radius, int damage) {
        double left = LAWN_X + (col - radius) * CELL_W;
        double right = LAWN_X + (col + radius + 1) * CELL_W;
        for (Zombie zombie : zombies) {
            boolean rowInRange = Math.abs(zombie.getRow() - row) <= radius;
            boolean xInRange = zombie.calculateBodyRight() >= left && zombie.calculateBodyLeft() <= right;
            if (rowInRange && xInRange && !zombie.isDead()) {
                zombie.takeDamage(damage);
                if (zombie.isDead()) {
                    showAshes(zombie);       // burnt by the explosion
                }
            }
        }
    }

    /** Shows a burnt zombie crumbling to ash where this zombie was, then removes it. */
    private void showAshes(Zombie zombie) {
        ImageView ash = new ImageView(ImageLoader.load(ASH_FILE));   // a new copy starts from its first frame
        ash.setFitWidth(Zombie.VIEW_W);
        ash.setFitHeight(Zombie.VIEW_H);
        ash.setPreserveRatio(true);
        ash.setLayoutX(zombie.calculateX());
        ash.setLayoutY(LAWN_Y + (zombie.getRow() + 1) * CELL_H - ash.getBoundsInLocal().getHeight() - 5);
        getChildren().add(ash);

        PauseTransition wait = new PauseTransition(Duration.seconds(ASH_SECONDS));   // Lecture 10 animation
        wait.setOnFinished(e -> getChildren().remove(ash));                          // event: the GIF is over
        wait.play();
    }

    public List<Zombie> getZombies() {
        return zombies;
    }

    public List<Projectile> getProjectiles() {
        return projectiles;
    }

    public List<Sun> getSuns() {
        return suns;
    }

    public int getSunAmount() {
        return sunAmount;
    }

    public GameState getState() {
        return state;
    }

    // =====================================================================
    // Mouse events
    // =====================================================================

    private void collectSun(Sun sun) {
        if (state != GameState.PLAYING || !suns.contains(sun)) {
            return;
        }
        sunAmount += Sun.VALUE;
        sun.stopFalling();
        suns.remove(sun);
        getChildren().remove(sun.getView());
        refreshTopBar();
    }

    private void selectCard(SeedCard card) {
        if (state != GameState.PLAYING) {
            return;
        }
        if (card.isReady() && sunAmount >= card.getCost()) {
            selectedCard = (selectedCard == card) ? null : card;
        }
        refreshTopBar();
    }

    private void handleLawnClick(MouseEvent e) {
        if (state != GameState.PLAYING) {
            return;
        }
        if (e.getButton() == MouseButton.SECONDARY) {      // right click: cancel the card
            selectedCard = null;
            refreshTopBar();
            return;
        }
        double mx = e.getX();
        double my = e.getY();
        boolean onLawn = mx >= LAWN_X && mx < LAWN_X + COLS * CELL_W && my >= LAWN_Y && my < LAWN_Y + ROWS * CELL_H;
        if (selectedCard != null && onLawn) {
            int col = (int) ((mx - LAWN_X) / CELL_W);
            int row = (int) ((my - LAWN_Y) / CELL_H);
            if (placePlant(selectedCard.createPlant(row, col))) {
                sunAmount -= selectedCard.getCost();
                selectedCard.startCooldown();
                selectedCard = null;
            }
            refreshTopBar();
        }
    }

    // =====================================================================
    // End of the game
    // =====================================================================

    /** Ends the level: stops everything and shows the result with a "Back to menu" button. */
    private void finishGame(boolean won) {
        state = won ? GameState.WON : GameState.LOST;
        stopEverything();
        refreshTopBar();

        Rectangle dim = new Rectangle(WIDTH, HEIGHT, Color.rgb(0, 0, 0, 0.6));
        Label title = new Label(won ? "YOU WIN!" : "THE ZOMBIES ATE YOUR BRAINS!");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 46));
        title.setTextFill(won ? Color.GOLD : Color.LIMEGREEN);
        Label score = new Label("Score: " + calculateScore());
        score.setFont(Font.font("Arial", FontWeight.BOLD, 26));
        score.setTextFill(Color.WHITE);
        Button back = new Button("Back to menu");
        back.setFont(Font.font(18));
        back.setOnAction(e -> {
            player.recordGame(won, calculateScore());   // the score goes to the player
            manager.saveToFile();                       // and into the binary file
            PlantsVsZombies.showPlayerForm(player);
        });
        VBox box = new VBox(20, title, score, back);
        box.setAlignment(Pos.CENTER);
        box.setPrefSize(WIDTH, HEIGHT);
        getChildren().addAll(dim, box);
    }

    /** The "Menu" button during the game: leave without counting the game. */
    private void quitToMenu() {
        if (state == GameState.PLAYING) {
            stopEverything();
            PlantsVsZombies.showPlayerForm(player);
        }
    }

    /** Stops the loop and every TranslateTransition. */
    private void stopEverything() {
        loop.stop();
        for (Zombie z : zombies) {
            z.stopMoving();
        }
        for (Projectile p : projectiles) {
            p.deactivate();
        }
        for (Sun s : suns) {
            s.stopFalling();
        }
        for (LawnMower m : mowers) {
            m.stopMoving();
        }
    }
}
