package pvz;

import java.util.List;
import java.util.Optional;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * MAIN CLASS (a JavaFX Application, Lecture 09).
 * It owns the one window (Stage) and switches what is shown in it:
 *
 *   WelcomeScreen -> SignInForm / SignUpForm
 *   Admin  -> AdminForm   (add, edit, delete, list, search users)
 *   Player -> PlayerForm  (statistics, leaderboard, change password, PLAY)
 *   PLAY   -> GamePanel   (the level)
 *
 * Users are kept in an ArrayList inside UserManager and saved in the binary file users.dat
 * (in the project folder when you run from NetBeans).
 * First run: sign in with  admin / admin123
 */
public class PlantsVsZombies extends Application {

    /** Shared look for the forms (white with dark text). */
    public static final String FORM_STYLE = "-fx-background-color: white; -fx-font-size: 15px;";
    public static final String TEXT_STYLE = "-fx-text-fill: #2b2b2b; -fx-font-weight: bold;";
    public static final String TITLE_STYLE = TEXT_STYLE + " -fx-font-size: 30px;";
    /** Forms with a picture behind them: only the font size (no white colour, or it would hide the picture). */
    public static final String PICTURE_FORM_STYLE = "-fx-font-size: 15px;";
    /** See-through white panel, so text stays readable on top of a picture. */
    public static final String PANEL_STYLE = "-fx-background-color: rgba(255,255,255,0.86); -fx-background-radius: 14;";
    public static final double FORM_W = 800;
    public static final double FORM_H = 598;

    private static Stage stage;
    private static UserManager manager;

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        stage.setTitle("Plants vs Zombies");
        stage.setResizable(false);
        manager = new UserManager();   // loads users.dat (or creates it with admin / admin123)

        // no picture = no run: the screens need their pictures (welcome, sign in, sign up, player page)
        List<String> missing = ImageLoader.findMissing(ImageLoader.WELCOME_IMAGE, ImageLoader.SIGNIN_IMAGE,
                ImageLoader.SIGNIN_BACKGROUND, ImageLoader.SIGNUP_BACKGROUND, ImageLoader.PLAYER_BACKGROUND);
        if (!missing.isEmpty()) {
            showMissingImages(missing);
            Platform.exit();
            return;
        }
        showWelcome();
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }

    // ---------------------------------------------------------------- switching screens

    /** Forms: a normal fixed-size window. */
    private static void show(Parent root) {
        stage.setMaximized(false);     // coming back from the game: back to normal size
        stage.setResizable(false);
        stage.setScene(new Scene(root));
        stage.sizeToScene();
        stage.centerOnScreen();
    }

    public static void showWelcome() {
        show(new WelcomeScreen());
    }

    public static void showSignIn() {
        show(new SignInForm(manager));
    }

    public static void showSignUp() {
        show(new SignUpForm(manager));
    }

    public static void showAdminForm(Admin admin) {
        show(new AdminForm(admin, manager));
    }

    public static void showPlayerForm(Player player) {
        show(new PlayerForm(player, manager));
    }

    /** Opens the level, but only if every game picture is there. */
    public static void showGame(Player player) {
        List<String> missing = ImageLoader.findMissing(ImageLoader.GAME_IMAGES);
        if (!missing.isEmpty()) {
            showMissingImages(missing);
            return;
        }
        GamePanel game = new GamePanel(player, manager);

        // the game sits in the middle of a black StackPane that fills the window
        StackPane holder = new StackPane(game);
        holder.setStyle("-fx-background-color: black;");
        game.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);   // the game itself stays 1100x771 inside

        // scale = how much the 1100x771 game must grow/shrink to fit the window (the smaller of the two),
        // bound to the window's size, so it keeps fitting when the window is maximized, restored or resized
        game.scaleXProperty().bind(Bindings.min(holder.widthProperty().divide(GamePanel.WIDTH),
                holder.heightProperty().divide(GamePanel.HEIGHT)));
        game.scaleYProperty().bind(game.scaleXProperty());

        stage.setScene(new Scene(holder, GamePanel.WIDTH, GamePanel.HEIGHT));
        stage.setResizable(true);      // minimize, maximize/restore and close buttons, like a normal app
        stage.setMaximized(true);      // start big: fills the screen
        game.start();
    }

    public static void exit() {
        manager.saveToFile();
        Platform.exit();
    }

    /** A picture that fills a whole form behind its controls (keeps its shape, cuts the edges if needed). */
    public static Background createBackground(String fileName) {
        BackgroundSize cover = new BackgroundSize(100, 100, true, true, false, true);
        BackgroundImage picture = new BackgroundImage(ImageLoader.load(fileName),
                BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, cover);
        return new Background(picture);
    }

    // ---------------------------------------------------------------- Alerts (Lecture 09)

    public static void showError(String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void showInfo(String title, String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /** Asks yes/no; returns true for OK. */
    public static boolean confirm(String message) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle("Are you sure?");
        alert.setHeaderText(null);
        alert.setContentText(message);
        Optional<ButtonType> answer = alert.showAndWait();
        return answer.isPresent() && answer.get() == ButtonType.OK;
    }

    private static void showMissingImages(List<String> missing) {
        StringBuilder text = new StringBuilder("These pictures are missing from src/pvz/images/:\n\n");
        for (String name : missing) {
            text.append("   ").append(name).append("\n");
        }
        text.append("\nAdd them (see images/IMAGES_NEEDED.txt), then Clean and Build.");
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Missing pictures");
        alert.setHeaderText("The game cannot start without its pictures");
        alert.setContentText(text.toString());
        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);   // show every line
        alert.setResizable(true);
        alert.showAndWait();
    }
}
