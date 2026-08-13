import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class SearchPanel extends JPanel {

    private JComboBox<String> cmbSearchType;
    private JTextField txtSearchKeyword;
    private JComboBox<String> cmbCategory;

    private JButton btnSearch;
    private JButton btnClear;
    private JButton btnViewAll;

    private JTable tblSearchResult;
    private DefaultTableModel searchTableModel;

    public SearchPanel() {

        setLayout(new BorderLayout(10, 10));
        setBorder(
                BorderFactory.createEmptyBorder(
                        15, 15, 15, 15
                )
        );

        JLabel lblTitle =
                new JLabel("Donation & Request Search");

        lblTitle.setFont(
                new Font("Arial", Font.BOLD, 22)
        );

        lblTitle.setHorizontalAlignment(
                SwingConstants.CENTER
        );

        JPanel pnlTop = new JPanel(new BorderLayout(5, 5));
        pnlTop.add(lblTitle, BorderLayout.NORTH);

        // Search controls
        JPanel pnlSearch =
                new JPanel(new FlowLayout());

        pnlSearch.add(
                new JLabel("Search Type:")
        );

        cmbSearchType =
                new JComboBox<>(
                        new String[]{
                                "Donation",
                                "Request"
                        }
                );

        pnlSearch.add(cmbSearchType);

        pnlSearch.add(
                new JLabel("Keyword:")
        );

        txtSearchKeyword =
                new JTextField(15);

        pnlSearch.add(txtSearchKeyword);

        pnlSearch.add(
                new JLabel("Category:")
        );

        cmbCategory =
                new JComboBox<>(
                        new String[]{
                                "All",
                                "Food",
                                "Fund",
                                "Supplies"
                        }
                );

        pnlSearch.add(cmbCategory);

        btnSearch =
                new JButton("Search");

        btnViewAll =
                new JButton("View All");

        btnClear =
                new JButton("Clear");

        pnlSearch.add(btnSearch);
        pnlSearch.add(btnViewAll);
        pnlSearch.add(btnClear);

        pnlTop.add(pnlSearch, BorderLayout.CENTER);

        add(pnlTop, BorderLayout.NORTH);

        // Table
        searchTableModel =
                new DefaultTableModel();

        tblSearchResult =
                new JTable(searchTableModel);

        tblSearchResult.setRowHeight(25);
        tblSearchResult.setAutoCreateRowSorter(true);

        add(
                new JScrollPane(tblSearchResult),
                BorderLayout.CENTER
        );

        setupDonationTable();

        // Search button
        btnSearch.addActionListener(
                e -> searchRecords()
        );

        // View all button
        btnViewAll.addActionListener(
                e -> displayAllRecords()
        );

        // Clear button
        btnClear.addActionListener(
                e -> clearSearch()
        );

        // Change search type
        cmbSearchType.addActionListener(
                e -> updateSearchType()
        );

        displayAllRecords();
    }

    private void searchRecords() {

        String searchType =
                cmbSearchType
                        .getSelectedItem()
                        .toString();

        String searchKeyword =
                txtSearchKeyword
                        .getText()
                        .trim();

        if (searchKeyword.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a search keyword."
            );

            return;
        }

        if (searchType.equals("Donation")) {

            searchDonations(searchKeyword);

        } else {

            searchRequests(searchKeyword);
        }
    }

    private void searchDonations(
            String searchKeyword) {

        setupDonationTable();

        String category =
                cmbCategory
                        .getSelectedItem()
                        .toString();

        boolean found = false;

        for (Donation donation :
                DataManager.donationList) {

            boolean keywordMatch =
                    donation.getDonationID()
                            .toLowerCase()
                            .contains(
                                    searchKeyword.toLowerCase()
                            )
                    ||
                    donation.getDonorName()
                            .toLowerCase()
                            .contains(
                                    searchKeyword.toLowerCase()
                            )
                    ||
                    donation.getCategory()
                            .toLowerCase()
                            .contains(
                                    searchKeyword.toLowerCase()
                            );

            boolean categoryMatch =
                    category.equals("All")
                    ||
                    donation.getCategory()
                            .equalsIgnoreCase(category);

            if (keywordMatch && categoryMatch) {

                searchTableModel.addRow(
                        new Object[]{
                                donation.getDonationID(),
                                donation.getDonorName(),
                                donation.getCategory(),
                                donation.getAmount(),
                                donation.getQuantity(),
                                donation.getDate()
                        }
                );

                found = true;
            }
        }

        if (!found) {
            showNoResultMessage();
        }
    }

    private void searchRequests(
            String searchKeyword) {

        setupRequestTable();

        boolean found = false;

        for (Request request :
                DataManager.requestList) {

            boolean match =
                    request.getRequestID()
                            .toLowerCase()
                            .contains(
                                    searchKeyword.toLowerCase()
                            )
                    ||
                    request.getRecipientName()
                            .toLowerCase()
                            .contains(
                                    searchKeyword.toLowerCase()
                            )
                    ||
                    request.getItemNeeded()
                            .toLowerCase()
                            .contains(
                                    searchKeyword.toLowerCase()
                            )
                    ||
                    request.getStatus()
                            .toLowerCase()
                            .contains(
                                    searchKeyword.toLowerCase()
                            );

            if (match) {

                searchTableModel.addRow(
                        new Object[]{
                                request.getRequestID(),
                                request.getRecipientName(),
                                request.getItemNeeded(),
                                request.getQuantity(),
                                request.getStatus(),
                                request.getDate()
                        }
                );

                found = true;
            }
        }

        if (!found) {
            showNoResultMessage();
        }
    }

    public void displayAllRecords() {

        String searchType =
                cmbSearchType
                        .getSelectedItem()
                        .toString();

        if (searchType.equals("Donation")) {

            setupDonationTable();

            for (Donation donation :
                    DataManager.donationList) {

                searchTableModel.addRow(
                        new Object[]{
                                donation.getDonationID(),
                                donation.getDonorName(),
                                donation.getCategory(),
                                donation.getAmount(),
                                donation.getQuantity(),
                                donation.getDate()
                        }
                );
            }

        } else {

            setupRequestTable();

            for (Request request :
                    DataManager.requestList) {

                searchTableModel.addRow(
                        new Object[]{
                                request.getRequestID(),
                                request.getRecipientName(),
                                request.getItemNeeded(),
                                request.getQuantity(),
                                request.getStatus(),
                                request.getDate()
                        }
                );
            }
        }
    }

    private void setupDonationTable() {

        searchTableModel.setRowCount(0);

        searchTableModel.setColumnIdentifiers(
                new String[]{
                        "Donation ID",
                        "Donor Name",
                        "Category",
                        "Amount",
                        "Quantity",
                        "Date"
                }
        );
    }

    private void setupRequestTable() {

        searchTableModel.setRowCount(0);

        searchTableModel.setColumnIdentifiers(
                new String[]{
                        "Request ID",
                        "Recipient Name",
                        "Item Needed",
                        "Quantity",
                        "Status",
                        "Date"
                }
        );
    }

    private void updateSearchType() {

        String searchType =
                cmbSearchType
                        .getSelectedItem()
                        .toString();

        txtSearchKeyword.setText("");

        if (searchType.equals("Donation")) {

            cmbCategory.setEnabled(true);
            setupDonationTable();

        } else {

            cmbCategory.setSelectedItem("All");
            cmbCategory.setEnabled(false);
            setupRequestTable();
        }
    }

    private void clearSearch() {

        txtSearchKeyword.setText("");

        cmbSearchType.setSelectedItem(
                "Donation"
        );

        cmbCategory.setSelectedItem(
                "All"
        );

        cmbCategory.setEnabled(true);

        setupDonationTable();
    }

    private void showNoResultMessage() {

        JOptionPane.showMessageDialog(
                this,
                "No matching record found."
        );
    }
}
