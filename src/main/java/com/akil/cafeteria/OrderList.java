package com.akil.cafeteria;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

/**
 * واجهة نظام طلب الوجبات وسجل الطلبات
 */
public class OrderList extends AccessDatabase {
    
    public static void order() {
        JFrame orderFrame = new JFrame("نظام طلب الوجبات");
        orderFrame.setSize(700, 700);
        orderFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        orderFrame.setResizable(true);
        orderFrame.setLayout(new BorderLayout());
        orderFrame.getContentPane().setBackground(DesignSystem.BACKGROUND_COLOR);
        orderFrame.applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);

        JPanel headerPanel = UIHelper.createHeaderPanel(
            DesignSystem.ICON_ORDERS + " إضافة طلب جديد",
            "قم بتسجيل طلب وجبة جديد"
        );
        orderFrame.add(headerPanel, BorderLayout.NORTH);

        JPanel mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setBorder(new EmptyBorder(40, 50, 40, 50));
        mainContent.setBackground(DesignSystem.BACKGROUND_COLOR);

        JTextField nameField = new JTextField();
        UIHelper.styleTextField(nameField);
        mainContent.add(UIHelper.createInputRow("👤 اسم العميل", nameField));
        mainContent.add(Box.createVerticalStrut(20));

        JComboBox<String> menuItemsComboBox = new JComboBox<>();
        UIHelper.styleComboBox(menuItemsComboBox);
        mainContent.add(UIHelper.createInputRow("🍽️ اختر الوجبة", menuItemsComboBox));
        mainContent.add(Box.createVerticalStrut(20));

        JSpinner quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
        quantitySpinner.setPreferredSize(new Dimension(300, DesignSystem.INPUT_HEIGHT));
        quantitySpinner.setFont(DesignSystem.BODY_REGULAR);
        ((JSpinner.DefaultEditor) quantitySpinner.getEditor()).getTextField().setHorizontalAlignment(JTextField.RIGHT);
        mainContent.add(UIHelper.createInputRow("📦 الكمية", quantitySpinner));

        try (Connection conn = getAccess();
             PreparedStatement stmt = conn.prepareStatement("SELECT FoodName FROM menu");
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                menuItemsComboBox.addItem(rs.getString("FoodName"));
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(orderFrame, "خطأ في تحميل قائمة الطعام: " + ex.getMessage(), "خطأ", JOptionPane.ERROR_MESSAGE);
        }

        JScrollPane scrollPane = new JScrollPane(mainContent);
        scrollPane.setBorder(null);
        orderFrame.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        buttonPanel.setBorder(new EmptyBorder(20, 50, 40, 50));
        buttonPanel.setBackground(DesignSystem.BACKGROUND_COLOR);

        JButton submitButton = new JButton("✓ تأكيد وإرسال الطلب");
        UIHelper.styleButton(submitButton, DesignSystem.ACCENT_COLOR, Color.WHITE);

        JButton cancelButton = new JButton("✕ إلغاء");
        UIHelper.styleButton(cancelButton, DesignSystem.ERROR_COLOR, Color.WHITE);

        buttonPanel.add(submitButton);
        buttonPanel.add(cancelButton);
        orderFrame.add(buttonPanel, BorderLayout.SOUTH);

        submitButton.addActionListener(e -> {
            String customerName = nameField.getText().trim();
            if (customerName.isEmpty()) {
                JOptionPane.showMessageDialog(orderFrame, "يرجى إدخال اسم العميل", "تنبيه", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try (Connection conn = getAccess()) {
                PreparedStatement ps = conn.prepareStatement("SELECT Price FROM menu WHERE FoodName = ?");
                ps.setString(1, (String) menuItemsComboBox.getSelectedItem());
                ResultSet rs = ps.executeQuery();
                double price = rs.next() ? rs.getDouble("Price") : 0;

                PreparedStatement orderStmt = conn.prepareStatement(
                    "INSERT INTO orderlist (date, CustomerName, ItemNo_Quantity, TotalPrice) VALUES (CURDATE(), ?, ?, ?)"
                );
                orderStmt.setString(1, customerName);
                orderStmt.setString(2, menuItemsComboBox.getSelectedItem() + " (عدد: " + quantitySpinner.getValue() + ")");
                orderStmt.setDouble(3, price * (int) quantitySpinner.getValue());

                if (orderStmt.executeUpdate() > 0) {
                    JOptionPane.showMessageDialog(orderFrame, "✓ تم تسجيل طلبك بنجاح!", "نجاح", JOptionPane.INFORMATION_MESSAGE);
                    orderFrame.dispose();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(orderFrame, "خطأ: " + ex.getMessage(), "خطأ", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelButton.addActionListener(e -> orderFrame.dispose());

        orderFrame.setLocationRelativeTo(null);
        orderFrame.setVisible(true);
    }

    public static void displayAll() {
        JFrame displayFrame = new JFrame("سجل الطلبات");
        displayFrame.setSize(1000, 700);
        displayFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        displayFrame.setResizable(true);
        displayFrame.setLayout(new BorderLayout());
        displayFrame.getContentPane().setBackground(DesignSystem.BACKGROUND_COLOR);
        displayFrame.applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);

        JPanel headerPanel = UIHelper.createHeaderPanel(
            DesignSystem.ICON_ORDERS + " سجل الطلبات",
            "جميع الطلبات المسجلة"
        );
        displayFrame.add(headerPanel, BorderLayout.NORTH);

        try (Connection conn = getAccess();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM orderlist")) {

            Vector<String> columnNames = new Vector<>();
            columnNames.add("التاريخ");
            columnNames.add("اسم العميل");
            columnNames.add("تفاصيل الطلب");
            columnNames.add("الإجمالي");

            Vector<Vector<Object>> data = new Vector<>();
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getDate("date"));
                row.add(rs.getString("CustomerName"));
                row.add(rs.getString("ItemNo_Quantity"));
                row.add(String.format("%.2f ريال", rs.getDouble("TotalPrice")));
                data.add(row);
            }

            JTable table = new JTable(data, columnNames) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            UIHelper.styleTable(table);

            JScrollPane scrollPane = new JScrollPane(table);
            scrollPane.setBorder(new EmptyBorder(20, 20, 20, 20));
            scrollPane.getViewport().setBackground(Color.WHITE);
            displayFrame.add(scrollPane, BorderLayout.CENTER);

            JPanel footerPanel = new JPanel(new BorderLayout());
            footerPanel.setBackground(DesignSystem.BACKGROUND_COLOR);
            footerPanel.setBorder(new EmptyBorder(10, 20, 20, 20));

            JLabel countLabel = new JLabel("إجمالي الطلبات: " + data.size());
            UIHelper.styleLabel(countLabel, false);

            JButton closeButton = new JButton("إغلاق");
            UIHelper.styleButton(closeButton, DesignSystem.PRIMARY_COLOR, Color.WHITE);
            closeButton.setPreferredSize(new Dimension(150, 40));
            closeButton.addActionListener(e -> displayFrame.dispose());

            footerPanel.add(countLabel, BorderLayout.WEST);
            footerPanel.add(closeButton, BorderLayout.EAST);
            displayFrame.add(footerPanel, BorderLayout.SOUTH);

            displayFrame.setLocationRelativeTo(null);
            displayFrame.setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "خطأ: " + ex.getMessage(), "خطأ", JOptionPane.ERROR_MESSAGE);
        }
    }
}
