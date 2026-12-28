package pvz;

import java.util.ArrayList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * PLAYER form (a BorderPane) on the sunny garden picture: the player's home screen.
 *
 *   center : statistics + PLAY button + change-password boxes
 *   right  : leaderboard (players sorted by high score with selection sort)
 *   top    : title + Logout
 */
public class PlayerForm extends BorderPane {

    private final Player player;
    private final UserManager manager;

    private final PasswordField pfOld = new PasswordField();
    private final PasswordField pfNew = new PasswordField();
    private final PasswordField pfConfirm = new PasswordField();

    public PlayerForm(Player player, UserManager manager) {
        this.player = player;
        this.manager = manager;

        // IMAGE: player_background.jpg
        // What it is: the sunny back garden — wooden fence, trees, checkered lawn, stone path
        // and the house corner with sunflowers. 1100x822, fills the whole window.
        setBackground(PlantsVsZombies.createBackground(ImageLoader.PLAYER_BACKGROUND));
        setStyle(PlantsVsZombies.PICTURE_FORM_STYLE);
        setPrefSize(PlantsVsZombies.FORM_W, PlantsVsZombies.FORM_H);
        setPadding(new Insets(15));

        // ---------- top
        Label lblTitle = new Label("Welcome, " + player.getUsername() + "!");
        lblTitle.setStyle(PlantsVsZombies.TITLE_STYLE);
        Button btLogout = new Button("Logout");
        btLogout.setOnAction(e -> PlantsVsZombies.showWelcome());
        HBox top = new HBox(20, lblTitle, btLogout);
        top.setAlignment(Pos.CENTER_LEFT);
        top.setStyle(PlantsVsZombies.PANEL_STYLE);
        top.setPadding(new Insets(8, 16, 8, 16));
        top.setMaxWidth(Region.USE_PREF_SIZE);          // only as wide as its content: the garden shows beside it
        setTop(top);

        // ---------- center: stats, PLAY, change password
        Label lblStats = new Label("High score:  " + player.getHighScore()
                + "\nGames played:  " + player.getGamesPlayed()
                + "\nGames won:  " + player.getGamesWon());
        lblStats.setStyle(PlantsVsZombies.TEXT_STYLE + " -fx-font-size: 18px;");

        Button btPlay = new Button("PLAY");
        btPlay.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-base: #f0c419;");
        btPlay.setPrefWidth(220);
        btPlay.setOnAction(e -> PlantsVsZombies.showGame(player));

        Label lblChange = new Label("Change password");
        lblChange.setStyle(PlantsVsZombies.TEXT_STYLE + " -fx-font-size: 17px;");
        GridPane passwordBoxes = new GridPane();
        passwordBoxes.setHgap(8);
        passwordBoxes.setVgap(8);
        passwordBoxes.add(whiteLabel("Old password:"), 0, 0);
        passwordBoxes.add(pfOld, 1, 0);
        passwordBoxes.add(whiteLabel("New password:"), 0, 1);
        passwordBoxes.add(pfNew, 1, 1);
        passwordBoxes.add(whiteLabel("Confirm new:"), 0, 2);
        passwordBoxes.add(pfConfirm, 1, 2);
        Button btChange = new Button("Change password");
        btChange.setOnAction(e -> changePassword());
        passwordBoxes.add(btChange, 1, 3);

        VBox center = new VBox(22, lblStats, btPlay, lblChange, passwordBoxes);
        center.setPadding(new Insets(18));
        center.setStyle(PlantsVsZombies.PANEL_STYLE);
        setMargin(center, new Insets(12, 12, 0, 0));
        center.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);   // only as big as its content
        setAlignment(center, Pos.TOP_LEFT);
        setCenter(center);

        // ---------- right: leaderboard
        Label lblBoard = new Label("LEADERBOARD");
        lblBoard.setStyle(PlantsVsZombies.TEXT_STYLE + " -fx-font-size: 18px;");
        ListView<String> lvLeaderboard = new ListView<>();
        lvLeaderboard.setPrefWidth(300);
        lvLeaderboard.setPrefHeight(260);
        // monospace font: every letter has the same width, so the padded columns line up
        lvLeaderboard.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 15px;");
        ArrayList<Player> ranking = manager.findLeaderboard();
        for (int i = 0; i < ranking.size(); i++) {
            Player p = ranking.get(i);
            lvLeaderboard.getItems().add(padRight((i + 1) + ".", 4) + padRight(p.getUsername(), 17) + p.getHighScore());
        }
        VBox right = new VBox(8, lblBoard, lvLeaderboard);
        right.setPadding(new Insets(18));
        right.setStyle(PlantsVsZombies.PANEL_STYLE);
        setMargin(right, new Insets(12, 0, 0, 0));
        right.setMaxHeight(Region.USE_PREF_SIZE);
        setAlignment(right, Pos.TOP_RIGHT);
        setRight(right);
    }

    /** Adds spaces after the text until it is `width` characters long (so the next column starts at the same place). */
    private String padRight(String text, int width) {
        String result = text;
        while (result.length() < width) {
            result = result + " ";
        }
        return result;
    }

    private Label whiteLabel(String text) {
        Label label = new Label(text);
        label.setStyle(PlantsVsZombies.TEXT_STYLE);
        return label;
    }

    private void changePassword() {
        try {
            if (!player.checkPassword(pfOld.getText())) {
                throw new InvalidInputException("The old password is wrong.");
            }
            InputValidator.checkPassword(pfNew.getText());
            InputValidator.checkMatch(pfNew.getText(), pfConfirm.getText());
            manager.editUser(player.getId(), null, pfNew.getText());   // saved to users.dat
            PlantsVsZombies.showInfo("Done", "Password changed.");
        } catch (InvalidInputException ex) {
            PlantsVsZombies.showError(ex.getMessage());
        } finally {
            pfOld.clear();
            pfNew.clear();
            pfConfirm.clear();
        }
    }
}
