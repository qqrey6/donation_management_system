import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Member C - Request & Distribution module.
 * 原本用 JavaFX 写的，为了跟全组的 Swing 界面整合，转成 Swing 版本，
 * 方法名、验证逻辑与异常处理保持不变。
 */
public class RequestPanel extends JPanel {

    // GUI Variables 严格遵守命名规范
    private JTextField txtRecipientName;
    private JTextField txtItemNeeded;
    private JTextField txtQuantity;
    private JComboBox<String> cmbStatus;

    private JButton btnAdd;
    private JButton btnUpdate;
    private JButton btnClear;

    private JTable tblRequest;
    private JScrollPane scrollRequest;
    private DefaultTableModel requestTableModel;

    // 日期格式统一规定
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public RequestPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ================= 1. 左侧表单 (Form Layout) =================
        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Request Details",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("SansSerif", Font.BOLD, 14)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        pnlForm.add(new JLabel("Recipient Name:"), gbc);
        gbc.gridx = 1;
        txtRecipientName = new JTextField(14);
        pnlForm.add(txtRecipientName, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        pnlForm.add(new JLabel("Item Needed:"), gbc);
        gbc.gridx = 1;
        txtItemNeeded = new JTextField(14);
        pnlForm.add(txtItemNeeded, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        pnlForm.add(new JLabel("Quantity:"), gbc);
        gbc.gridx = 1;
        txtQuantity = new JTextField(14);
        pnlForm.add(txtQuantity, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        pnlForm.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1;
        cmbStatus = new JComboBox<>(new String[] { "Pending", "Approved", "Completed" });
        cmbStatus.setSelectedItem("Pending"); // 默认选中 Pending
        pnlForm.add(cmbStatus, gbc);

        // 按钮区域
        btnAdd = new JButton("Add Request");
        btnUpdate = new JButton("Update Status");
        btnClear = new JButton("Clear Form");

        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlButtons.add(btnAdd);
        pnlButtons.add(btnUpdate);
        pnlButtons.add(btnClear);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        pnlForm.add(pnlButtons, gbc);

        JPanel pnlLeft = new JPanel(new BorderLayout());
        pnlLeft.add(pnlForm, BorderLayout.NORTH);

        // ================= 2. 右侧表格 (Table Layout) =================
        String[] columnNames = { "Request ID", "Recipient Name", "Item Needed", "Quantity", "Status", "Date" };
        requestTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // 表格只用来显示，修改要用左边的表单
            }
        };
        tblRequest = new JTable(requestTableModel);
        tblRequest.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        scrollRequest = new JScrollPane(tblRequest);
        scrollRequest.setBorder(BorderFactory.createTitledBorder("Request Records"));

        add(pnlLeft, BorderLayout.WEST);
        add(scrollRequest, BorderLayout.CENTER);

        // ================= 3. 事件处理 (Event Handling) =================
        btnAdd.addActionListener(e -> addRequest());
        btnUpdate.addActionListener(e -> updateRequest());
        btnClear.addActionListener(e -> clearForm());

        // 点击表格自动填充数据到表单，方便更新
        tblRequest.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblRequest.getSelectedRow() != -1) {
                fillFormFromTable(DataManager.requestList.get(tblRequest.getSelectedRow()));
            }
        });

        refreshTable();
    }

    // ================= 核心方法 (Methods) =================

    private void addRequest() {
        if (!validateInput()) {
            return; // 验证失败，停止执行
        }

        // 自动生成 ID (例如：R001)
        String requestID = String.format("R%03d", DataManager.requestList.size() + 1);
        String recipientName = txtRecipientName.getText().trim();
        String itemNeeded = txtItemNeeded.getText().trim();
        int quantity = Integer.parseInt(txtQuantity.getText().trim());
        String status = (String) cmbStatus.getSelectedItem();
        String date = LocalDate.now().format(DATE_FORMAT);

        // 创建对象并加入共享列表
        Request newRequest = new Request(requestID, recipientName, itemNeeded, quantity, status, date);
        DataManager.requestList.add(newRequest);

        showSuccessMessage("Request Added Successfully!");
        clearForm();
        refreshTable();
    }

    private void updateRequest() {
        int selectedRow = tblRequest.getSelectedRow();

        if (selectedRow == -1) {
            showErrorMessage("Please select a request from the table to update.");
            return;
        }

        if (!validateInput()) {
            return;
        }

        // 更新选中的记录
        Request selectedRequest = DataManager.requestList.get(selectedRow);
        selectedRequest.setRecipientName(txtRecipientName.getText().trim());
        selectedRequest.setItemNeeded(txtItemNeeded.getText().trim());
        selectedRequest.setQuantity(Integer.parseInt(txtQuantity.getText().trim()));
        selectedRequest.setStatus((String) cmbStatus.getSelectedItem());

        showSuccessMessage("Request Updated Successfully!");
        clearForm();
        refreshTable();
    }

    private void clearForm() {
        txtRecipientName.setText("");
        txtItemNeeded.setText("");
        txtQuantity.setText("");
        cmbStatus.setSelectedItem("Pending");
        tblRequest.clearSelection();
    }

    /**
     * 清空现有的表格数据，然后从 DataManager 重新读取并添加。
     * public 是为了让 MainDashboard 切换到这个页面时可以刷新。
     */
    public void refreshTable() {
        requestTableModel.setRowCount(0);
        for (Request request : DataManager.requestList) {
            requestTableModel.addRow(new Object[] {
                    request.getRequestID(),
                    request.getRecipientName(),
                    request.getItemNeeded(),
                    request.getQuantity(),
                    request.getStatus(),
                    request.getDate()
            });
        }
    }

    private void fillFormFromTable(Request req) {
        txtRecipientName.setText(req.getRecipientName());
        txtItemNeeded.setText(req.getItemNeeded());
        txtQuantity.setText(String.valueOf(req.getQuantity()));
        cmbStatus.setSelectedItem(req.getStatus());
    }

    // ================= 异常处理与验证 (Exception Handling & Validation) =================

    private boolean validateInput() {
        // 1. 验证空字段 (Empty Field Validation)
        if (txtRecipientName.getText().trim().isEmpty() ||
            txtItemNeeded.getText().trim().isEmpty() ||
            txtQuantity.getText().trim().isEmpty()) {
            showErrorMessage("All fields must be filled out.");
            return false;
        }

        // 2. 验证数字输入 (NumberFormatException)
        try {
            int qty = Integer.parseInt(txtQuantity.getText().trim());
            if (qty <= 0) {
                showErrorMessage("Quantity must be greater than 0.");
                return false;
            }
        } catch (NumberFormatException e) {
            showErrorMessage("Quantity must be a valid number.");
            return false; // 捕捉到字母输入，阻止程序崩溃
        }

        return true;
    }

    private void showErrorMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Input Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccessMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}
