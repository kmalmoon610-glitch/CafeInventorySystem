
// File: InventoryApp.java
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class InventoryApp extends JFrame {
    private InventoryController controller;
    private JTable dashboardTable;
    private JTable alarmTable;
    private DefaultTableModel dashboardModel;
    private DefaultTableModel alarmModel;
    private JTextField updateIdField;
    private JTextField updateQtyField;
    private JTextField deleteIdField;
    private JTextField updateThresholdField;

    public InventoryApp() {
        controller = new InventoryController();
        setTitle("نظام إنذار مخزون المقاهي - إشراف عزام عيسى");
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();

        tabbedPane.addTab("لوحة المراقبة (Dashboard)", createDashboardPanel());
        tabbedPane.addTab("إدارة المخزون (Management)", createManagementPanel());
        tabbedPane.addTab("تحديث الكمية", createUpdatePanel());
        tabbedPane.addTab("حذف صنف", createDeletePanel());
        tabbedPane.addTab("مركز الإنذارات (Alarm Hub)", createAlarmPanel());

        add(tabbedPane);
        refreshData();
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        dashboardModel = new DefaultTableModel(new Object[] { "ID", "اسم المادة", "الكمية الحالية", "حد الأمان" }, 0);
        dashboardTable = new JTable(dashboardModel);

        dashboardTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                int qty = (int) table.getValueAt(row, 2);
                int threshold = (int) table.getValueAt(row, 3);

                if (qty <= threshold) {
                    c.setBackground(new Color(255, 200, 200));
                    c.setForeground(Color.RED);
                } else {
                    c.setBackground(new Color(200, 255, 200));
                    c.setForeground(new Color(0, 100, 0));
                }
                return c;
            }
        });

        panel.add(new JScrollPane(dashboardTable), BorderLayout.CENTER);

        JButton refreshBtn = new JButton("تحديث البيانات");
        refreshBtn.addActionListener(e -> refreshData());
        panel.add(refreshBtn, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createManagementPanel() {
        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField qtyField = new JTextField();
        JTextField thresholdField = new JTextField();
        JButton addButton = new JButton("إضافة صنف جديد");

        panel.add(new JLabel("معرف الصنف (ID):"));
        panel.add(idField);
        panel.add(new JLabel("اسم المادة:"));
        panel.add(nameField);
        panel.add(new JLabel("الكمية المتوفرة:"));
        panel.add(qtyField);
        panel.add(new JLabel("حد الأمان (الإنذار):"));
        panel.add(thresholdField);
        panel.add(new JLabel(""));
        panel.add(addButton);

        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        addButton.addActionListener(e -> {
            String msg = controller.addNewItem(idField.getText(), nameField.getText(), qtyField.getText(),
                    thresholdField.getText());
            JOptionPane.showMessageDialog(this, msg);
            refreshData();
            idField.setText("");
            nameField.setText("");
            qtyField.setText("");
            thresholdField.setText("");
        });

        return panel;
    }

    private JPanel createUpdatePanel() {
        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        updateIdField = new JTextField();
        updateQtyField = new JTextField();
        updateThresholdField = new JTextField();
        JButton updateQtyButton = new JButton("تحديث الكمية");
        JButton updateThresholdButton = new JButton("تحديث حد الأمان");
        JButton searchButton = new JButton("بحث عن صنف");

        JTextArea infoArea = new JTextArea(3, 30);
        infoArea.setEditable(false);

        // الترتيب الصحيح: ID أولاً، ثم الكمية
        panel.add(new JLabel("معرف الصنف (ID):"));
        panel.add(updateIdField);
        panel.add(new JLabel("الكمية الجديدة:"));
        panel.add(updateQtyField);
        panel.add(new JLabel(""));
        panel.add(updateQtyButton);
        panel.add(new JLabel("حد الأمان الجديد:"));
        panel.add(updateThresholdField);
        panel.add(new JLabel(""));
        panel.add(updateThresholdButton);
        panel.add(new JLabel(""));
        panel.add(searchButton);

        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // زر تحديث الكمية
        updateQtyButton.addActionListener(e -> {
            String id = updateIdField.getText().trim();
            String qtyText = updateQtyField.getText().trim();

            if (id.isEmpty()) {
                JOptionPane.showMessageDialog(InventoryApp.this, "الرجاء إدخال معرف الصنف (ID)");
                return;
            }

            if (qtyText.isEmpty()) {
                JOptionPane.showMessageDialog(InventoryApp.this, "الرجاء إدخال الكمية الجديدة");
                return;
            }

            int qtyNumber;
            try {
                qtyNumber = Integer.parseInt(qtyText);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(InventoryApp.this,
                        "خطأ: الكمية يجب أن تكون رقماً صحيحاً.\nمثال: 5 أو 10 أو 2");
                return;
            }

            // تنفيذ التحديث
            String result = controller.updateStockQuantity(id, String.valueOf(qtyNumber));
            JOptionPane.showMessageDialog(InventoryApp.this, result);

            if (result.contains("نجاح")) {
                refreshData();
                updateQtyField.setText("");
                // تحديث معلومات البحث
                InventoryItem updatedItem = controller.findItem(id);
                if (updatedItem != null) {
                    infoArea.setText("✓ تم التحديث بنجاح\nالاسم: " + updatedItem.getName() +
                            "\nالكمية الجديدة: " + updatedItem.getCurrentQuantity() +
                            "\nحد الأمان: " + updatedItem.getSafeThreshold());
                }
            }
        });

        updateThresholdButton.addActionListener(e -> {
            String id = updateIdField.getText().trim();
            String thresholdText = updateThresholdField.getText().trim();

            if (id.isEmpty() || thresholdText.isEmpty()) {
                JOptionPane.showMessageDialog(InventoryApp.this, "الرجاء إدخال ID وحد الأمان الجديد");
                return;
            }

            try {
                Integer.parseInt(thresholdText);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(InventoryApp.this, "خطأ: الرجاء إدخال رقم صحيح");
                return;
            }

            String msg = controller.updateSafeThreshold(id, thresholdText);
            JOptionPane.showMessageDialog(InventoryApp.this, msg);
            if (msg.contains("نجاح")) {
                refreshData();
                updateThresholdField.setText("");
            }
        });

        searchButton.addActionListener(e -> {
            String id = updateIdField.getText().trim();
            if (id.isEmpty()) {
                JOptionPane.showMessageDialog(InventoryApp.this, "الرجاء إدخال ID للبحث");
                return;
            }
            InventoryItem item = controller.findItem(id);
            if (item != null) {
                infoArea.setText("✓ تم العثور على الصنف\nالاسم: " + item.getName()
                        + "\nالكمية الحالية: " + item.getCurrentQuantity()
                        + "\nحد الأمان: " + item.getSafeThreshold()
                        + "\nالحالة: " + (item.isCritical() ? "🔴 حرجة (تحتاج طلب)" : "🟢 آمنة"));
            } else {
                infoArea.setText("❌ لم يتم العثور على صنف بالمعرف: " + id);
            }
        });

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(new JLabel("معلومات الصنف:"), BorderLayout.NORTH);
        bottomPanel.add(new JScrollPane(infoArea), BorderLayout.CENTER);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(panel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        return mainPanel;
    }

    private JPanel createDeletePanel() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        deleteIdField = new JTextField();
        JButton deleteButton = new JButton("حذف صنف");
        JButton searchButton = new JButton("بحث قبل الحذف");

        JTextArea infoArea = new JTextArea(3, 30);
        infoArea.setEditable(false);

        panel.add(new JLabel("معرف الصنف (ID) المراد حذفه:"));
        panel.add(deleteIdField);
        panel.add(new JLabel(""));
        panel.add(searchButton);
        panel.add(new JLabel(""));
        panel.add(deleteButton);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        searchButton.addActionListener(e -> {
            String id = deleteIdField.getText();
            if (id.isEmpty()) {
                JOptionPane.showMessageDialog(this, "الرجاء إدخال ID");
                return;
            }
            InventoryItem item = controller.findItem(id);
            if (item != null) {
                infoArea.setText("اسم المادة: " + item.getName() + "\nالكمية: " + item.getCurrentQuantity()
                        + "\nحد الأمان: " + item.getSafeThreshold());
            } else {
                infoArea.setText("⚠️ لا يوجد صنف بهذا المعرف");
            }
        });

        deleteButton.addActionListener(e -> {
            String id = deleteIdField.getText();
            if (id.isEmpty()) {
                JOptionPane.showMessageDialog(this, "الرجاء إدخال ID الصنف المراد حذفه");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this, "هل أنت متأكد من حذف هذا الصنف؟", "تأكيد الحذف",
                    JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                String msg = controller.deleteItem(id);
                JOptionPane.showMessageDialog(this, msg);
                refreshData();
                deleteIdField.setText("");
                infoArea.setText("");
            }
        });

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(panel, BorderLayout.CENTER);
        mainPanel.add(new JScrollPane(infoArea), BorderLayout.SOUTH);

        return mainPanel;
    }

    private JPanel createAlarmPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        alarmModel = new DefaultTableModel(new Object[] { "معرف الصنف", "اسم المادة", "الكمية المتبقية", "حد الأمان" },
                0);
        alarmTable = new JTable(alarmModel);
        alarmTable.setForeground(Color.RED);
        alarmTable.setFont(new Font("Arial", Font.BOLD, 14));

        alarmTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setBackground(new Color(255, 200, 200));
                c.setForeground(Color.RED);
                return c;
            }
        });

        JLabel headerLabel = new JLabel("⚠️ قائمة النواقص التي تحتاج طلب توريد فوري", SwingConstants.CENTER);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        headerLabel.setForeground(Color.RED);

        panel.add(headerLabel, BorderLayout.NORTH);
        panel.add(new JScrollPane(alarmTable), BorderLayout.CENTER);

        JButton refreshBtn = new JButton("تحديث قائمة الإنذارات");
        refreshBtn.addActionListener(e -> refreshData());
        panel.add(refreshBtn, BorderLayout.SOUTH);

        return panel;
    }

    private void refreshData() {
        dashboardModel.setRowCount(0);
        for (InventoryItem item : controller.getDashboardData()) {
            dashboardModel.addRow(
                    new Object[] { item.getId(), item.getName(), item.getCurrentQuantity(), item.getSafeThreshold() });
        }

        alarmModel.setRowCount(0);
        for (InventoryItem item : controller.getAlarmData()) {
            alarmModel.addRow(
                    new Object[] { item.getId(), item.getName(), item.getCurrentQuantity(), item.getSafeThreshold() });
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new InventoryApp().setVisible(true);
        });
    }
}