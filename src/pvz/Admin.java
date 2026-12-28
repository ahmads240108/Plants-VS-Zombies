package pvz;

/**
 * CONCRETE CLASS (inherits User): the admin manages all users.
 * Its home screen is the AdminForm: Add, Edit, Delete, List and Search users.
 */
public class Admin extends User {

    private static final long serialVersionUID = 1L;

    public Admin(int id, String username, String password) {
        super(id, username, password);
    }

    @Override
    public UserRole identifyRole() {
        return UserRole.ADMIN;
    }

    /** Opens the Admin form. */
    @Override
    public void openHomeScreen() {
        PlantsVsZombies.showAdminForm(this);
    }

    @Override
    public String toString() {
        return super.toString() + "  (manages users)";
    }
}
