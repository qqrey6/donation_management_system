/**
 * User model class.
 * Member A - Authentication & Navigation.
 *
 * Role values are fixed for the whole group: "Admin", "Donor", "Recipient".
 */
public class User {

    private String userID;
    private String username;
    private String password;
    private String role;

    public User() {
    }

    public User(String userID, String username, String password, String role) {
        this.userID = userID;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public String getUserID() {
        return userID;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }

    public void setUserID(String userID) {
        this.userID = userID;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setRole(String role) {
        this.role = role;
    }

    /**
     * CSV line for FileHandler.saveUsers() (Member D).
     * Format: userID,username,password,role
     */
    public String toCsvLine() {
        return userID + "," + username + "," + password + "," + role;
    }

    @Override
    public String toString() {
        return userID + " - " + username + " (" + role + ")";
    }
}
