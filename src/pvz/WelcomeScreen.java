package pvz;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * The first screen (a JavaFX Pane): the tombstone picture with an invisible
 * button over each stone. Moving the mouse over a stone lights it up.
 *
 *   WELCOME -> how to play      SIGN IN -> SignInForm
 *   SIGN UP -> SignUpForm       EXIT    -> closes the game
 */
public class WelcomeScreen extends Pane {

    private static final String NORMAL = "-fx-background-color: transparent; -fx-cursor: hand;";
    private static final String HOVER = "-fx-background-color: rgba(255,255,255,0.18); -fx-cursor: hand;"
            + " -fx-background-radius: 12;";

    public WelcomeScreen() {
        // IMAGE: welcome.png
        // What it is: the tombstone main menu, 800x598 — a wooden "WELCOME BACK." sign on the
        // left and a gravestone on the right with 4 stones: WELCOME, SIGN IN, SIGN UP, EXIT.
        ImageView background = new ImageView(ImageLoader.load(ImageLoader.WELCOME_IMAGE));
        background.setFitWidth(PlantsVsZombies.FORM_W);
        background.setFitHeight(PlantsVsZombies.FORM_H);
        getChildren().add(background);

        // text on the empty plank under "WELCOME BACK."
        Label title = new Label("Plants vs Zombies");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        title.setStyle("-fx-text-fill: #f3e2b0;");
        title.setLayoutX(70);
        title.setLayoutY(139);
        getChildren().add(title);

        // one invisible button over each stone (x, y, width, height on the picture)
        Button btWelcome = createStoneButton(410, 95, 320, 95);
        Button btSignIn = createStoneButton(410, 190, 305, 72);
        Button btSignUp = createStoneButton(412, 264, 283, 66);
        Button btExit = createStoneButton(418, 334, 262, 72);

        // event handling with lambda expressions (Lecture 10)
        btWelcome.setOnAction(e -> PlantsVsZombies.showInfo("How to play",
                "1. Sign up (or sign in), then press PLAY.\n"
                + "2. Click the falling suns to collect them.\n"
                + "3. Click a seed card, then a lawn square to plant it (right click cancels).\n"
                + "4. Sunflowers make sun, Peashooters shoot, Wall-nuts block.\n"
                + "5. Khalid burns, Sal7a freezes, Omar explodes, Fares pushes back (200 sun each).\n"
                + "6. Stop all 25 zombies before they reach your house!"));
        btSignIn.setOnAction(e -> PlantsVsZombies.showSignIn());
        btSignUp.setOnAction(e -> PlantsVsZombies.showSignUp());
        btExit.setOnAction(e -> PlantsVsZombies.exit());

        getChildren().addAll(btWelcome, btSignIn, btSignUp, btExit);
        setPrefSize(PlantsVsZombies.FORM_W, PlantsVsZombies.FORM_H);
    }

    /** A see-through button that lights up when the mouse is over it (MouseEvent, Lecture 10). */
    private Button createStoneButton(double x, double y, double w, double h) {
        Button button = new Button();
        button.setLayoutX(x);
        button.setLayoutY(y);
        button.setPrefSize(w, h);
        button.setStyle(NORMAL);
        button.setOnMouseEntered(e -> button.setStyle(HOVER));
        button.setOnMouseExited(e -> button.setStyle(NORMAL));
        return button;
    }
}
