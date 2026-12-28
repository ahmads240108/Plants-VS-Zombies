package pvz;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;

/**
 * SIGN UP form (a GridPane) on the garden-at-dusk picture: creates a new Player.
 * Everything typed is checked by InputValidator before the player is saved.
 */
public class SignUpForm extends GridPane {

    private final UserManager manager;
    private final TextField tfUsername = new TextField();
    private final PasswordField pfPassword = new PasswordField();
    private final PasswordField pfConfirm = new PasswordField();

    public SignUpForm(UserManager manager) {
        this.manager = manager;

        // IMAGE: signup_background.jpg
        // What it is: the back garden at dusk — fireflies, a wooden gate, a lit window,
        // stone path and flowers. 1100x822, fills the whole window.
        setBackground(PlantsVsZombies.createBackground(ImageLoader.SIGNUP_BACKGROUND));
        setStyle(PlantsVsZombies.PICTURE_FORM_STYLE);
        setPrefSize(PlantsVsZombies.FORM_W, PlantsVsZombies.FORM_H);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(20));
        setHgap(10);
        setVgap(14);

        Label lblTitle = new Label("SIGN UP");
        lblTitle.setStyle(PlantsVsZombies.TITLE_STYLE);

        Label lblUsername = new Label("Username:");
        Label lblPassword = new Label("Password:");
        Label lblConfirm = new Label("Confirm password:");
        Label lblRules = new Label("Username: " + InputValidator.MIN_NAME + "-" + InputValidator.MAX_NAME
                + " letters/digits/_    Password: at least " + InputValidator.MIN_PASSWORD + ", no spaces");
        lblUsername.setStyle(PlantsVsZombies.TEXT_STYLE);
        lblPassword.setStyle(PlantsVsZombies.TEXT_STYLE);
        lblConfirm.setStyle(PlantsVsZombies.TEXT_STYLE);
        lblRules.setStyle("-fx-text-fill: #555555; -fx-font-size: 12px;");
        tfUsername.setPrefColumnCount(16);

        Button btCreate = new Button("Create account");
        Button btBack = new Button("Back");
        btCreate.setDefaultButton(true);
        btCreate.setOnAction(e -> signUp());
        btBack.setOnAction(e -> PlantsVsZombies.showWelcome());

        HBox buttons = new HBox(10, btCreate, btBack);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        // see-through white panel behind all the boxes (covers rows 0-5, both columns, plus a border)
        Region panel = new Region();
        panel.setStyle(PlantsVsZombies.PANEL_STYLE);
        add(panel, 0, 0, 2, 6);
        setMargin(panel, new Insets(-20, -24, -20, -24));

        add(lblTitle, 0, 0, 2, 1);
        add(lblUsername, 0, 1);
        add(tfUsername, 1, 1);
        add(lblPassword, 0, 2);
        add(pfPassword, 1, 2);
        add(lblConfirm, 0, 3);
        add(pfConfirm, 1, 3);
        add(lblRules, 0, 4, 2, 1);
        add(buttons, 1, 5);
    }

    private void signUp() {
        String username = tfUsername.getText().trim();
        String password = pfPassword.getText();
        try {
            InputValidator.checkUsername(username);
            InputValidator.checkFreeUsername(manager, username, null);
            InputValidator.checkPassword(password);
            InputValidator.checkMatch(password, pfConfirm.getText());

            Player player = new Player(manager.nextId(), username, password);
            manager.addUser(player);      // added to the ArrayList and saved to users.dat
            PlantsVsZombies.showInfo("Welcome", "Account created. Welcome, " + username + "!");
            player.openHomeScreen();
        } catch (InvalidInputException ex) {
            PlantsVsZombies.showError(ex.getMessage());
        }
    }
}
