package pvz;

/**
 * CONCRETE CLASS (inherits User): the person who plays.
 * Keeps a high score and game statistics, which are saved in the binary file users.dat.
 */
public class Player extends User {

    private static final long serialVersionUID = 1L;

    private int highScore;
    private int gamesPlayed;
    private int gamesWon;

    /** New player with no games yet. */
    public Player(int id, String username, String password) {
        this(id, username, password, 0, 0, 0);
    }

    /** Player with saved statistics. */
    public Player(int id, String username, String password, int highScore, int gamesPlayed, int gamesWon) {
        super(id, username, password);
        this.highScore = highScore;
        this.gamesPlayed = gamesPlayed;
        this.gamesWon = gamesWon;
    }

    @Override
    public UserRole identifyRole() {
        return UserRole.PLAYER;
    }

    /** Opens the Player form. */
    @Override
    public void openHomeScreen() {
        PlantsVsZombies.showPlayerForm(this);
    }

    /** Records one finished game (called when the player leaves the end screen). */
    public void recordGame(boolean won, int score) {
        gamesPlayed++;
        if (won) {
            gamesWon++;
        }
        if (score > highScore) {
            highScore = score;
        }
    }

    public void resetStats() {
        highScore = 0;
        gamesPlayed = 0;
        gamesWon = 0;
    }

    public int getHighScore() {
        return highScore;
    }

    public int getGamesPlayed() {
        return gamesPlayed;
    }

    public int getGamesWon() {
        return gamesWon;
    }

    @Override
    public String toString() {
        return super.toString() + "\thigh score: " + highScore + "\tplayed: " + gamesPlayed + "\twon: " + gamesWon;
    }
}
