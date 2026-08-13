import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class HistoryPanel extends JPanel {

    private JComboBox<String> cmbHistoryType;
    private JComboBox<String> cmbHistoryStatus;

    private JButton btnRefresh;
    private JButton btnClear;

    private JTable tblHistory;
    private DefaultTableModel historyTableModel;

    public HistoryPanel() {

        setLayout(new BorderLayout(10, 10));
        setBorder(
                BorderFactory.createEmptyBorder(
                        15, 15, 15, 15
                )
        );

        JLabel lblTitle =
                new JLabel(
                        "Donation & Request History"
                );

        lblTitle.setFont(
                new Font("Arial", Font.BOLD, 22)
        );

        lblTitle.setHorizontalAlignment(
                SwingConstants.CENTER
        );

        JPanel pnlTop = new JPanel(new BorderLayout(5, 5));
        pnlTop.add(lblTitle, BorderLayout.NORTH);

        // Controls
        JPanel pnlControl =
                new JPanel(new FlowLayout());

        pnlControl.add(
                new JLabel("Record Type:")
        );

        cmbHistoryType =
                new JComboBox<>(
                        new String[]{
                                "Donation",
                                "Request"
                        }
                );

        pnlControl.add(cmbHistoryType);

        pnlControl.add(
                new JLabel("Status:")
        );

        cmbHistoryStatus =
                new JComboBox<>(
                        new String[]{
                                "All",
                                "Pending",
                                "Approved",
                                "Completed"
                        }
                );

        cmbHistoryStatus.setEnabled(false);

        pnlControl.add(cmbHistoryStatus);

        btnRefresh =
                new JButton("Refresh");

        btnClear =
                new JButton("Clear");

        pnlControl.add(btnRefresh);
        pnlControl.add(btnClear);

        pnlTop.add(pnlControl, BorderLayout.CENTER);

        add(pnlTop, BorderLayout.NORTH);

        // Table
        historyTableModel =
                new DefaultTableModel();

        tblHistory =
                new JTable(historyTableModel);

        tblHistory.setRowHeight(25);
        tblHistory.setAutoCreateRowSorter(true);

        add(
                new JScrollPane(tblHistory),
                BorderLayout.CENTER
        );

        setupDonationTable();

        // Refresh
        btnRefresh.addActionListener(
                e -> refreshHistory()
        );

        // Clear
        btnClear.addActionListener(
                e -> clearHistory()
        );

        // Change record type
        cmbHistoryType.addActionListener(
                e -> updateHistoryType()
        );

        // Change status
        cmbHistoryStatus.addActionListener(
                e -> refreshHistory()
        );

        refreshHistory();
    }

    public void refreshHistory() {

        String type =
                cmbHistoryType
                        .getSelectedItem()
                        .toString();

        if (type.equals("Donation")) {

            loadDonationHistory();

        } else {

            String status =
                    cmbHistoryStatus
                            .getSelectedItem()
                            .toString();

            loadRequestHistory(status);
        }
    }

    private void loadDonationHistory() {

        setupDonationTable();

        for (Donation donation :
                DataManager.donationList) {

            historyTableModel.addRow(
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
    }

    private void loadRequestHistory(
            String selectedStatus) {

        setupRequestTable();

        for (Request request :
                DataManager.requestList) {

            boolean statusMatch =
                    selectedStatus.equals("All")
                    ||
                    request.getStatus()
                            .equalsIgnoreCase(
                                    selectedStatus
                            );

            if (statusMatch) {

                historyTableModel.addRow(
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

        historyTableModel.setRowCount(0);

        historyTableModel.setColumnIdentifiers(
                new String[]{
                        "Donation ID",
                        "Donor Name",
                        "Category",
                        "Amount",
                        "Quantity",
                        "Date"
                }
        );

        cmbHistoryStatus.setEnabled(false);
    }

    private void setupRequestTable() {

        historyTableModel.setRowCount(0);

        historyTableModel.setColumnIdentifiers(
                new String[]{
                        "Request ID",
                        "Recipient Name",
                        "Item Needed",
                        "Quantity",
                        "Status",
                        "Date"
                }
        );

        cmbHistoryStatus.setEnabled(true);
    }

    private void updateHistoryType() {

        String type =
                cmbHistoryType
                        .getSelectedItem()
                        .toString();

        if (type.equals("Donation")) {

            cmbHistoryStatus.setEnabled(false);

            loadDonationHistory();

        } else {

            cmbHistoryStatus.setEnabled(true);

            loadRequestHistory(
                    cmbHistoryStatus
                            .getSelectedItem()
                            .toString()
            );
        }
    }

    private void clearHistory() {

        cmbHistoryType.setSelectedItem(
                "Donation"
        );

        cmbHistoryStatus.setSelectedItem(
                "All"
        );

        cmbHistoryStatus.setEnabled(false);

        historyTableModel.setRowCount(0);

        setupDonationTable();
    }
}
