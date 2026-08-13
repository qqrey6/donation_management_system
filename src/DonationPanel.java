import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class DonationPanel extends JPanel {

    // GUI 变量定义 (严格按照 Naming Specification)
    private JTextField txtDonorName;
    private JComboBox<String> cmbCategory;
    private JTextField txtAmount;
    private JTextField txtQuantity;
    private JRadioButton rdoRealName;
    private JRadioButton rdoAnonymous;
    private ButtonGroup bgDonorType;
    private JButton btnSubmit;
    private JButton btnClear;

    // 日期格式化标准: dd/MM/yyyy
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public DonationPanel() {
        initComponents();
        layoutComponents();
        initEventHandlers();
    }

    // 初始化 GUI 组件
    private void initComponents() {
        txtDonorName = new JTextField(15);

        // 分类选项统一: "Food", "Fund", "Supplies"
        String[] categories = {"Food", "Fund", "Supplies"};
        cmbCategory = new JComboBox<>(categories);

        txtAmount = new JTextField(15);
        txtQuantity = new JTextField(15);

        rdoRealName = new JRadioButton("Real Name", true);
        rdoAnonymous = new JRadioButton("Anonymous");
        bgDonorType = new ButtonGroup();
        bgDonorType.add(rdoRealName);
        bgDonorType.add(rdoAnonymous);

        btnSubmit = new JButton("Submit");
        btnClear = new JButton("Clear");
    }

    // 界面布局设计 (GridBagLayout)
    private void layoutComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Donation Management",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("SansSerif", Font.BOLD, 14)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        // Row 0: Donor Type (Radio Buttons)
        gbc.gridx = 0; gbc.gridy = 0;
        pnlForm.add(new JLabel("Donor Type:"), gbc);
        gbc.gridx = 1;
        JPanel pnlRadio = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pnlRadio.add(rdoRealName);
        pnlRadio.add(rdoAnonymous);
        pnlForm.add(pnlRadio, gbc);

        // Row 1: Donor Name
        gbc.gridx = 0; gbc.gridy = 1;
        pnlForm.add(new JLabel("Donor Name:"), gbc);
        gbc.gridx = 1;
        pnlForm.add(txtDonorName, gbc);

        // Row 2: Category (ComboBox)
        gbc.gridx = 0; gbc.gridy = 2;
        pnlForm.add(new JLabel("Category:"), gbc);
        gbc.gridx = 1;
        pnlForm.add(cmbCategory, gbc);

        // Row 3: Amount
        gbc.gridx = 0; gbc.gridy = 3;
        pnlForm.add(new JLabel("Amount ($):"), gbc);
        gbc.gridx = 1;
        pnlForm.add(txtAmount, gbc);

        // Row 4: Quantity
        gbc.gridx = 0; gbc.gridy = 4;
        pnlForm.add(new JLabel("Quantity:"), gbc);
        gbc.gridx = 1;
        pnlForm.add(txtQuantity, gbc);

        // Row 5: Action Buttons
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        pnlButtons.add(btnSubmit);
        pnlButtons.add(btnClear);
        pnlForm.add(pnlButtons, gbc);

        add(pnlForm, BorderLayout.CENTER);
    }

    // 事件响应绑定 (严格使用 Lambda 与标准方法命名)
    private void initEventHandlers() {
        rdoAnonymous.addActionListener(e -> {
            txtDonorName.setEnabled(false);
            txtDonorName.setText("Anonymous");
        });

        rdoRealName.addActionListener(e -> {
            txtDonorName.setEnabled(true);
            txtDonorName.setText("");
        });

        btnClear.addActionListener(e -> clearForm());
        btnSubmit.addActionListener(e -> addDonation());
    }

    // 核心功能: 添加捐赠记录
    private void addDonation() {
        if (!validateDonationInput()) {
            return;
        }

        String donorName = rdoAnonymous.isSelected() ? "Anonymous" : txtDonorName.getText().trim();
        String category = (String) cmbCategory.getSelectedItem();
        
        double amount = 0.0;
        int quantity = 0;

        // Exception Handling: 捕获 NumberFormatException
        try {
            String amountText = txtAmount.getText().trim();
            amount = amountText.isEmpty() ? 0.0 : Double.parseDouble(amountText);

            String quantityText = txtQuantity.getText().trim();
            quantity = quantityText.isEmpty() ? 0 : Integer.parseInt(quantityText);

            if (amount < 0 || quantity < 0) {
                showErrorMessage("Amount and Quantity cannot be negative.");
                return;
            }
            if (amount == 0 && quantity == 0) {
                showErrorMessage("Please enter either a valid Amount or Quantity.");
                return;
            }

        } catch (NumberFormatException e) {
            showErrorMessage("Invalid numerical input. Please enter valid numbers for Amount and Quantity.");
            return;
        }

        // 自动生成 ID (格式如: D001, D002)
        String donationID = generateDonationID();
        String currentDate = LocalDate.now().format(DATE_FORMAT);

        // 创建对象并同步存入全组共享的数据中心 DataManager
        Donation donation = new Donation(donationID, donorName, category, amount, quantity, currentDate);
        DataManager.donationList.add(donation);

        showSuccessMessage("Donation added successfully! ID: " + donationID);
        clearForm();
    }

    // Validation Method (规范 22)
    private boolean validateDonationInput() {
        if (rdoRealName.isSelected() && txtDonorName.getText().trim().isEmpty()) {
            showErrorMessage("Please enter donor name or select Anonymous.");
            return false;
        }
        if (txtAmount.getText().trim().isEmpty() && txtQuantity.getText().trim().isEmpty()) {
            showErrorMessage("Please provide either Amount or Quantity.");
            return false;
        }
        return true;
    }

    // 自动递增生成 ID (例如 D001, D002)
    private String generateDonationID() {
        int nextNum = DataManager.donationList.size() + 1;
        return String.format("D%03d", nextNum);
    }

    // 清空表单 (规范 26: clearForm)
    private void clearForm() {
        rdoRealName.setSelected(true);
        txtDonorName.setEnabled(true);
        txtDonorName.setText("");
        cmbCategory.setSelectedIndex(0);
        txtAmount.setText("");
        txtQuantity.setText("");
    }

    // 标准化消息弹窗 (规范 26: showErrorMessage / showSuccessMessage)
    private void showErrorMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Input Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccessMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}