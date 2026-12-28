package pvz;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * ADMIN form (a BorderPane): manage all users.
 *
 *   left  : ListView with every user (LIST)        click a user to load it into the boxes
 *   right : username / password / role boxes  ->  Add, Update, Delete, Reset stats, Clear
 *   top   : search box + Logout
 *
 * Every change goes to the ArrayList in UserManager and is saved to users.dat.
 */
public class AdminForm extends BorderPane {

    private final Admin admin;
    private final UserManager manager;

    private final ListView<User> lvUsers = new ListView<>();
    private final TextField tfSearch = new TextField();
    private final TextField tfUsername = new TextField();
    private final TextField tfPassword = new TextField();
    private final ComboBox<UserRole> cboRole = new ComboBox<>();
    private final Label lblStatus = new Label();

    public AdminForm(Admin admin, UserManager manager) {
        this.admin = admin;
        this.manager = manager;

        setStyle(PlantsVsZombies.FORM_STYLE);
        setPrefSize(PlantsVsZombies.FORM_W, PlantsVsZombies.FORM_H);
        setPadding(new Insets(15));

        // ---------- top: title, search, logout
        Label lblTitle = new Label("ADMIN: " + admin.getUsername());
        lblTitle.setStyle(PlantsVsZombies.TITLE_STYLE);
        tfSearch.setPromptText("search username");
        tfSearch.setPrefColumnCount(12);
        Button btSearch = new Button("Search");
        Button btLogout = new Button("Logout");
        btSearch.setOnAction(e -> search());
        tfSearch.setOnAction(e -> search());                     // Enter in the search box
        btLogout.setOnAction(e -> PlantsVsZombies.showWelcome());
        HBox top = new HBox(10, lblTitle, tfSearch, btSearch, btLogout);
        top.setAlignment(Pos.CENTER_LEFT);
        top.setPadding(new Insets(0, 0, 12, 0));
        setTop(top);

        // ---------- left: the list of all users
        lvUsers.setPrefWidth(430);
        lvUsers.setOnMouseClicked(e -> loadSelectedUser());      // MouseEvent (Lecture 10)
        setCenter(lvUsers);

        // ---------- right: the boxes and buttons
        cboRole.getItems().addAll(UserRole.values());
        cboRole.setValue(UserRole.PLAYER);
        tfPassword.setPromptText("empty = keep old");

        Button btAdd = new Button("Add");
        Button btUpdate = new Button("Update selected");
        Button btDelete = new Button("Delete selected");
        Button btReset = new Button("Reset player stats");
        Button btClear = new Button("Clear");
        btAdd.setOnAction(e -> addUser());
        btUpdate.setOnAction(e -> updateUser());
        btDelete.setOnAction(e -> deleteUser());
        btReset.setOnAction(e -> resetStats());
        btClear.setOnAction(e -> clearBoxes());
        for (Button b : new Button[]{btAdd, btUpdate, btDelete, btReset, btClear}) {
            b.setMaxWidth(Double.MAX_VALUE);
        }

        GridPane boxes = new GridPane();
        boxes.setHgap(8);
        boxes.setVgap(8);
        boxes.add(whiteLabel("Username:"), 0, 0);
        boxes.add(tfUsername, 1, 0);
        boxes.add(whiteLabel("Password:"), 0, 1);
        boxes.add(tfPassword, 1, 1);
        boxes.add(whiteLabel("Role:"), 0, 2);
        boxes.add(cboRole, 1, 2);
        tfUsername.setPrefColumnCount(11);
        tfPassword.setPrefColumnCount(11);

        VBox right = new VBox(10, boxes, btAdd, btUpdate, btDelete, btReset, btClear);
        right.setPadding(new Insets(0, 0, 0, 15));
        setRight(right);

        // ---------- bottom: status line
        lblStatus.setStyle(PlantsVsZombies.TEXT_STYLE);
        lblStatus.setPadding(new Insets(10, 0, 0, 0));
        setBottom(lblStatus);

        refreshList();
    }

    private Label whiteLabel(String text) {
        Label label = new Label(text);
        label.setStyle(PlantsVsZombies.TEXT_STYLE);
        return label;
    }

    /** LIST: shows every user (id, username, role, and stats for players). */
    private void refreshList() {
        lvUsers.getItems().setAll(manager.getUsers());
        lblStatus.setText("Users: " + manager.size() + "    (saved in users.dat)");
    }

    private void loadSelectedUser() {
        User user = lvUsers.getSelectionModel().getSelectedItem();
        if (user != null) {
            tfUsername.setText(user.getUsername());
            tfPassword.clear();
            cboRole.setValue(user.identifyRole());
            cboRole.setDisable(true);          // an Admin cannot turn into a Player (different classes)
        }
    }

    private void clearBoxes() {
        lvUsers.getSelectionModel().clearSelection();
        tfUsername.clear();
        tfPassword.clear();
        cboRole.setDisable(false);
        cboRole.setValue(UserRole.PLAYER);
    }

    /** ADD a new Admin or Player. */
    private void addUser() {
        String username = tfUsername.getText().trim();
        String password = tfPassword.getText();
        try {
            InputValidator.checkUsername(username);
            InputValidator.checkFreeUsername(manager, username, null);
            InputValidator.checkPassword(password);

            int id = manager.nextId();
            User user;
            if (cboRole.getValue() == UserRole.ADMIN) {
                user = new Admin(id, username, password);
            } else {
                user = new Player(id, username, password);
            }
            manager.addUser(user);
            refreshList();
            clearBoxes();
            lblStatus.setText("Added: " + user);
        } catch (InvalidInputException ex) {
            PlantsVsZombies.showError(ex.getMessage());
        }
    }

    /** EDIT the selected user's username and/or password. */
    private void updateUser() {
        User user = lvUsers.getSelectionModel().getSelectedItem();
        String username = tfUsername.getText().trim();
        String password = tfPassword.getText();
        try {
            if (user == null) {
                throw new InvalidInputException("Click a user in the list first.");
            }
            InputValidator.checkUsername(username);
            InputValidator.checkFreeUsername(manager, username, user);
            String newPassword = null;
            if (!password.isEmpty()) {            // empty password box = keep the old password
                InputValidator.checkPassword(password);
                newPassword = password;
            }
            manager.editUser(user.getId(), username, newPassword);
            refreshList();
            clearBoxes();
            lblStatus.setText("Updated: " + user);
        } catch (InvalidInputException ex) {
            PlantsVsZombies.showError(ex.getMessage());
        }
    }

    /** DELETE the selected user (after asking). */
    private void deleteUser() {
        User user = lvUsers.getSelectionModel().getSelectedItem();
        try {
            if (user == null) {
                throw new InvalidInputException("Click a user in the list first.");
            }
            if (user == admin) {
                throw new InvalidInputException("You cannot delete yourself while signed in.");
            }
            if (PlantsVsZombies.confirm("Delete " + user.getUsername() + "? This cannot be undone.")) {
                manager.deleteUser(user.getId());
                refreshList();
                clearBoxes();
                lblStatus.setText("Deleted: " + user.getUsername());
            }
        } catch (InvalidInputException ex) {
            PlantsVsZombies.showError(ex.getMessage());
        }
    }

    /** Sets the selected player's high score and games back to 0. */
    private void resetStats() {
        User user = lvUsers.getSelectionModel().getSelectedItem();
        try {
            if (!(user instanceof Player)) {
                throw new InvalidInputException("Click a PLAYER in the list first.");
            }
            ((Player) user).resetStats();         // typecast to reach the Player method
            manager.saveToFile();
            refreshList();
            lblStatus.setText("Stats reset: " + user.getUsername());
        } catch (InvalidInputException ex) {
            PlantsVsZombies.showError(ex.getMessage());
        }
    }

    /** SEARCH: selects the user with this username in the list. */
    private void search() {
        String username = tfSearch.getText().trim();
        try {
            InputValidator.checkNotEmpty(username, "username to search for");
            User user = manager.findByUsername(username);
            if (user == null) {
                throw new InvalidInputException("No user called \"" + username + "\".");
            }
            lvUsers.getSelectionModel().select(user);
            lvUsers.scrollTo(user);
            loadSelectedUser();
            lblStatus.setText("Found: " + user);
        } catch (InvalidInputException ex) {
            PlantsVsZombies.showError(ex.getMessage());
        }
    }
}
