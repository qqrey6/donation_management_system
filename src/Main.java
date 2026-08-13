import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point of the Donate Management System.
 * Member A - system start up.
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // Not a fatal error, the default look and feel is used instead.
                System.out.println("Default look and feel is used.");
            }

            loadAllData();

            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }

    /**
     * Loads every record from the CSV files (Member D - FileHandler)
     * into the shared lists of DataManager.
     */
    private static void loadAllData() {
        DataManager.userList = FileHandler.loadUsers();
        DataManager.donationList = FileHandler.loadDonations();
        DataManager.requestList = FileHandler.loadRequests();

        // First time the system runs there is no users.csv yet,
        // so three default accounts are created for the demonstration.
        if (DataManager.userList.isEmpty()) {
            DataManager.userList.add(new User("U001", "admin", "admin123", "Admin"));
            DataManager.userList.add(new User("U002", "donor1", "donor123", "Donor"));
            DataManager.userList.add(new User("U003", "recipient1", "recipient123", "Recipient"));
            FileHandler.saveUsers(DataManager.userList);
        }
    }
}
