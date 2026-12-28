package pvz;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Control;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputControl;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;

/**
 * SIGN IN form (a Pane): the sign-in tombstone picture on the garden background.
 * The username and password boxes sit on the two empty stone slots, and an invisible
 * button sits on the SIGN IN and BACK stones (same idea as WelcomeScreen).
 * The Sign In button uses an INNER CLASS event handler (Lecture 10).
 * If the details are right, the user opens their own home screen (polymorphism):
 * an Admin gets the AdminForm, a Player gets the PlayerForm.
 */
public class SignInForm extends Pane {

    // the picture is shown 700 px wide in the middle of the 800x598 window
    private static final double PICTURE_W = 700;
    private static final double PICTURE_X = (PlantsVsZombies.FORM_W - PICTURE_W) / 2;
    private static final double SCALE = PICTURE_W / 1554;          // signin.png is 1554x1130
    private static final double PICTURE_Y = (PlantsVsZombies.FORM_H - 1130 * SCALE) / 2;

    private static final String BOX_STYLE = "-fx-background-color: transparent; -fx-text-fill: white;"
            + " -fx-font-size: 20px; -fx-font-weight: bold; -fx-prompt-text-fill: rgba(255,255,255,0.55);";
    private static final String NORMAL = "-fx-background-color: transparent; -fx-cursor: hand;";
    private static final String HOVER = "-fx-background-color: rgba(255,255,255,0.18); -fx-cursor: hand;"
            + " -fx-background-radius: 8;";

    private final UserManager manager;
    private final TextField tfUsername = new TextField();
    private final PasswordField pfPassword = new PasswordField();

    public SignInForm(UserManager manager) {
        this.manager = manager;
        setPrefSize(PlantsVsZombies.FORM_W, PlantsVsZombies.FORM_H);

        // IMAGE: signin_background.jpg
        // What it is: a sunny back garden — wooden fence, trees, a checkered lawn, stone path
        // and the house corner with sunflowers. 1100x822, fills the whole 800x598 window.
        ImageView background = new ImageView(ImageLoader.load(ImageLoader.SIGNIN_BACKGROUND));
        background.setFitWidth(PlantsVsZombies.FORM_W);
        background.setFitHeight(PlantsVsZombies.FORM_H);
        getChildren().add(background);

        // IMAGE: signin.png
        // What it is: a grey-purple tombstone with a skull on top, two empty stone slots
        // (username, password) and two stone buttons: SIGN IN and BACK. Transparent background.
        ImageView picture = new ImageView(ImageLoader.load(ImageLoader.SIGNIN_IMAGE));
        picture.setFitWidth(PICTURE_W);
        picture.setPreserveRatio(true);
        picture.setLayoutX(PICTURE_X);
        picture.setLayoutY(PICTURE_Y);
        getChildren().add(picture);

        // the two boxes, on the two empty slots (numbers = pixels on signin.png)
        setupBox(tfUsername, "USERNAME");
        setupBox(pfPassword, "PASSWORD");
        placeOnPicture(tfUsername, 238, 327, 1047, 187);
        placeOnPicture(pfPassword, 248, 572, 1046, 189);

        // invisible buttons on the SIGN IN and BACK stones
        Button btSignIn = createStoneButton();
        Button btBack = createStoneButton();
        placeOnPicture(btSignIn, 280, 875, 460, 165);
        placeOnPicture(btBack, 797, 875, 462, 165);
        btSignIn.setDefaultButton(true);                          // Enter key presses Sign In
        btSignIn.setOnAction(new SignInHandler());                // inner class handler
        btBack.setOnAction(e -> PlantsVsZombies.showWelcome());   // lambda handler

        getChildren().addAll(tfUsername, pfPassword, btSignIn, btBack);
    }

    private void setupBox(TextInputControl box, String hint) {
        box.setPromptText(hint);
        box.setStyle(BOX_STYLE);
    }

    /** A see-through button that lights up when the mouse is over it (MouseEvent, Lecture 10). */
    private Button createStoneButton() {
        Button button = new Button();
        button.setStyle(NORMAL);
        button.setOnMouseEntered(e -> button.setStyle(HOVER));
        button.setOnMouseExited(e -> button.setStyle(NORMAL));
        return button;
    }

    /** Puts a box or button over a part of the picture (x, y, w, h are pixels on signin.png). */
    private void placeOnPicture(Node node, double x, double y, double w, double h) {
        node.setLayoutX(PICTURE_X + x * SCALE + 12);
        node.setLayoutY(PICTURE_Y + y * SCALE + 12);
        if (node instanceof Control) {
            ((Control) node).setPrefSize(w * SCALE - 24, h * SCALE - 24);
        }
    }

    /** INNER CLASS that handles the Sign In button (Lecture 10). */
    class SignInHandler implements EventHandler<ActionEvent> {

        @Override
        public void handle(ActionEvent e) {
            signIn();
        }
    }

    private void signIn() {
        String username = tfUsername.getText().trim();
        String password = pfPassword.getText();
        try {
            InputValidator.checkNotEmpty(username, "username");
            InputValidator.checkNotEmpty(password, "password");
            User user = manager.login(username, password);
            if (user == null) {
                throw new InvalidInputException("Wrong username or password.");
            }
            user.openHomeScreen();     // Admin -> AdminForm, Player -> PlayerForm
        } catch (InvalidInputException ex) {
            PlantsVsZombies.showError(ex.getMessage());
            pfPassword.clear();
        }
    }
}
