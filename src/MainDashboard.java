import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Main window of the Donate Management System.
 * Member A - Dashboard & Navigation module.
 *
 * All member modules are loaded here as panels and switched with a CardLayout:
 *   Member B - DonationPanel
 *   Member C - RequestPanel
 *   Member D - SearchPanel, HistoryPanel
 */
public class MainDashboard extends JFrame {

    private static final String CARD_DASHBOARD = "Dashboard";
    private static final String CARD_DONATION = "Donation";
    private static final String CARD_REQUEST = "Request";
    private static final String CARD_SEARCH = "Search";
    private static final String CARD_HISTORY = "History";

    private final User currentUser;

    private CardLayout cardLayout;
    private JPanel mainPanel;

    private JPanel pnlDashboard;
    private JPanel pnlDonation;
    private JPanel pnlRequest;
    private JPanel pnlSearch;
    private JPanel pnlHistory;

    private JButton btnDashboard;
    private JButton btnDonation;
    private JButton btnRequest;
    private JButton btnSearch;
    private JButton btnHistory;
    private JButton btnRefresh;
    private JButton btnLogout;

    private JLabel lblWelcome;
    private JLabel lblTotalUsers;
    private JLabel lblTotalDonations;
    private JLabel lblTotalRequests;
    private JLabel lblPendingRequests;

    public MainDashboard(User currentUser) {
        this.currentUser = currentUser;

        setTitle("Donate Management System - Main Dashboard");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        // Wide enough for the Search / History control rows not to be cut off.
        setSize(1050, 620);
        setMinimumSize(new Dimension(1000, 560));
        setLocationRelativeTo(null);

        // Save all records before the system is closed.
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                saveAllData();
                System.exit(0);
            }
        });

        add(createHeaderPanel(), BorderLayout.NORTH);
        add(createMenuPanel(), BorderLayout.WEST);
        add(createMainPanel(), BorderLayout.CENTER);

        applyRoleAccess();
        refreshDashboard();
    }

    private JPanel createHeaderPanel() {
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(new Color(0, 102, 153));
        pnlHeader.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel lblSystemName = new JLabel("Donate Management System");
        lblSystemName.setFont(new Font("Arial", Font.BOLD, 20));
        lblSystemName.setForeground(Color.WHITE);

        JLabel lblUserInfo = new JLabel("Login as : " + currentUser.getUsername()
                + "  |  Role : " + currentUser.getRole());
        lblUserInfo.setForeground(Color.WHITE);

        pnlHeader.add(lblSystemName, BorderLayout.WEST);
        pnlHeader.add(lblUserInfo, BorderLayout.EAST);
        return pnlHeader;
    }

    private JPanel createMenuPanel() {
        JPanel pnlMenu = new JPanel();
        pnlMenu.setLayout(new BoxLayout(pnlMenu, BoxLayout.Y_AXIS));
        pnlMenu.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));
        pnlMenu.setBackground(new Color(230, 240, 245));

        btnDashboard = createMenuButton("Dashboard");
        btnDonation = createMenuButton("Donation");
        btnRequest = createMenuButton("Request");
        btnSearch = createMenuButton("Search");
        btnHistory = createMenuButton("History");
        btnLogout = createMenuButton("Logout");

        // Event handling: each menu button switches to one module.
        btnDashboard.addActionListener(e -> showDashboardPanel());
        btnDonation.addActionListener(e -> showDonationPanel());
        btnRequest.addActionListener(e -> showRequestPanel());
        btnSearch.addActionListener(e -> showSearchPanel());
        btnHistory.addActionListener(e -> showHistoryPanel());
        btnLogout.addActionListener(e -> logout());

        pnlMenu.add(btnDashboard);
        pnlMenu.add(Box.createVerticalStrut(10));
        pnlMenu.add(btnDonation);
        pnlMenu.add(Box.createVerticalStrut(10));
        pnlMenu.add(btnRequest);
        pnlMenu.add(Box.createVerticalStrut(10));
        pnlMenu.add(btnSearch);
        pnlMenu.add(Box.createVerticalStrut(10));
        pnlMenu.add(btnHistory);
        pnlMenu.add(Box.createVerticalGlue());
        pnlMenu.add(btnLogout);

        return pnlMenu;
    }

    private JButton createMenuButton(String text) {
        JButton button = new JButton(text);
        button.setMaximumSize(new Dimension(150, 40));
        button.setPreferredSize(new Dimension(150, 40));
        button.setAlignmentX(CENTER_ALIGNMENT);
        button.setFocusPainted(false);
        return button;
    }

    private JPanel createMainPanel() {
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        pnlDashboard = createDashboardPanel();
        pnlDonation = new DonationPanel();
        pnlRequest = new RequestPanel();
        pnlSearch = new SearchPanel();
        pnlHistory = new HistoryPanel();

        mainPanel.add(pnlDashboard, CARD_DASHBOARD);
        mainPanel.add(pnlDonation, CARD_DONATION);
        mainPanel.add(pnlRequest, CARD_REQUEST);
        mainPanel.add(pnlSearch, CARD_SEARCH);
        mainPanel.add(pnlHistory, CARD_HISTORY);

        return mainPanel;
    }

    /**
     * Home screen: welcome message + summary of all records.
     */
    private JPanel createDashboardPanel() {
        JPanel pnlHome = new JPanel(new BorderLayout());
        pnlHome.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        lblWelcome = new JLabel();
        lblWelcome.setFont(new Font("Arial", Font.BOLD, 18));

        JPanel pnlSummary = new JPanel(new GridLayout(2, 2, 15, 15));
        pnlSummary.setBorder(BorderFactory.createTitledBorder("System Summary"));

        lblTotalUsers = createSummaryLabel();
        lblTotalDonations = createSummaryLabel();
        lblTotalRequests = createSummaryLabel();
        lblPendingRequests = createSummaryLabel();

        pnlSummary.add(lblTotalUsers);
        pnlSummary.add(lblTotalDonations);
        pnlSummary.add(lblTotalRequests);
        pnlSummary.add(lblPendingRequests);

        btnRefresh = new JButton("Refresh Summary");
        btnRefresh.addActionListener(e -> refreshDashboard());

        JPanel pnlBottom = new JPanel();
        pnlBottom.add(btnRefresh);

        pnlHome.add(lblWelcome, BorderLayout.NORTH);
        pnlHome.add(pnlSummary, BorderLayout.CENTER);
        pnlHome.add(pnlBottom, BorderLayout.SOUTH);
        return pnlHome;
    }

    private JLabel createSummaryLabel() {
        JLabel label = new JLabel("", SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.PLAIN, 15));
        label.setOpaque(true);
        label.setBackground(new Color(240, 246, 250));
        label.setBorder(BorderFactory.createLineBorder(new Color(200, 210, 220)));
        return label;
    }

    /**
     * Reads the shared lists in DataManager and updates the summary labels.
     */
    private void refreshDashboard() {
        int pendingCount = 0;
        for (Request request : DataManager.requestList) {
            if ("Pending".equalsIgnoreCase(request.getStatus())) {
                pendingCount++;
            }
        }

        lblWelcome.setText("Welcome, " + currentUser.getUsername()
                + "  (" + currentUser.getUserID() + " - " + currentUser.getRole() + ")");
        lblTotalUsers.setText("Registered Users : " + DataManager.userList.size());
        lblTotalDonations.setText("Total Donations : " + DataManager.donationList.size());
        lblTotalRequests.setText("Total Requests : " + DataManager.requestList.size());
        lblPendingRequests.setText("Pending Requests : " + pendingCount);
    }

    /**
     * Simple role based access: a Donor cannot open the Request module and
     * a Recipient cannot open the Donation module.
     */
    private void applyRoleAccess() {
        if ("Donor".equals(currentUser.getRole())) {
            btnRequest.setEnabled(false);
            btnRequest.setToolTipText("Only Admin and Recipient can access this module.");
        } else if ("Recipient".equals(currentUser.getRole())) {
            btnDonation.setEnabled(false);
            btnDonation.setToolTipText("Only Admin and Donor can access this module.");
        }
    }

    private void showDashboardPanel() {
        refreshDashboard();
        cardLayout.show(mainPanel, CARD_DASHBOARD);
    }

    private void showDonationPanel() {
        cardLayout.show(mainPanel, CARD_DONATION);
    }

    private void showRequestPanel() {
        // Reload the table so records from users.csv / other members are shown.
        ((RequestPanel) pnlRequest).refreshTable();
        cardLayout.show(mainPanel, CARD_REQUEST);
    }

    private void showSearchPanel() {
        ((SearchPanel) pnlSearch).displayAllRecords();
        cardLayout.show(mainPanel, CARD_SEARCH);
    }

    private void showHistoryPanel() {
        ((HistoryPanel) pnlHistory).refreshHistory();
        cardLayout.show(mainPanel, CARD_HISTORY);
    }

    /**
     * Closes the dashboard and goes back to the login screen.
     */
    private void logout() {
        int option = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
        if (option == JOptionPane.YES_OPTION) {
            saveAllData();
            dispose();
            new LoginFrame().setVisible(true);
        }
    }

    /**
     * Writes the shared lists back into the CSV files
     * so that nothing is lost when the user logs out or closes the system.
     */
    private void saveAllData() {
        FileHandler.saveUsers(DataManager.userList);
        FileHandler.saveDonations(DataManager.donationList);
        FileHandler.saveRequests(DataManager.requestList);
    }
}
