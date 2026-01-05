package com.akil.cafeteria;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

/**
 * واجهة عرض وإدارة قائمة الطعام
 */
public class FoodMenu extends AccessDatabase {
    
    public static void display() {
        try {
            Connection conn = getAccess();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM menu");

            Vector<String> columnNames = new Vector<>();
            columnNames.add("رقم الصنف");
            columnNames.add("الفئة");
            columnNames.add("اسم الطعام");
            columnNames.add("السعر");

            Vector<Vector<Object>> data = new Vector<>();
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("ItemNo"));
                row.add(rs.getString("Category"));
                row.add(rs.getString("FoodName"));
                row.add(String.format("%.2f ريال", rs.getDouble("Price")));
                data.add(row);
            }

            JTable menuTable = new JTable(new DefaultTableModel(data, columnNames) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            });
            UIHelper.styleTable(menuTable);

            JFrame menuFrame = new JFrame("قائمة الطعام والمشروبات");
            menuFrame.setSize(900, 700);
            menuFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            menuFrame.setResizable(true);
            menuFrame.setLayout(new BorderLayout());
            menuFrame.getContentPane().setBackground(DesignSystem.BACKGROUND_COLOR);
            menuFrame.applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);

            JPanel headerPanel = UIHelper.createHeaderPanel(
                DesignSystem.ICON_MENU + " قائمة المأكولات والمشروبات",
                "جميع الأصناف المتاحة"
            );
            menuFrame.add(headerPanel, BorderLayout.NORTH);

            JScrollPane scrollPane = new JScrollPane(menuTable);
            scrollPane.setBorder(new EmptyBorder(20, 20, 20, 20));
            scrollPane.getViewport().setBackground(Color.WHITE);
            menuFrame.add(scrollPane, BorderLayout.CENTER);

            JPanel footerPanel = new JPanel(new BorderLayout());
            footerPanel.setBackground(DesignSystem.BACKGROUND_COLOR);
            footerPanel.setBorder(new EmptyBorder(10, 20, 20, 20));

            JLabel countLabel = new JLabel("إجمالي الأصناف: " + data.size());
            UIHelper.styleLabel(countLabel, false);

            JButton closeButton = new JButton("إغلاق");
            UIHelper.styleButton(closeButton, DesignSystem.PRIMARY_COLOR, Color.WHITE);
            closeButton.setPreferredSize(new Dimension(150, 40));
            closeButton.addActionListener(e -> menuFrame.dispose());

            footerPanel.add(countLabel, BorderLayout.WEST);
            footerPanel.add(closeButton, BorderLayout.EAST);
            menuFrame.add(footerPanel, BorderLayout.SOUTH);

            menuFrame.setLocationRelativeTo(null);
            menuFrame.setVisible(true);

            rs.close();
            stmt.close();
            conn.close();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "خطأ في تحميل القائمة: " + ex.getMessage(), "خطأ", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void manageMenu() {
        JFrame manageMenuFrame = new JFrame("إدارة قائمة الطعام");
        manageMenuFrame.setSize(700, 650);
        manageMenuFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        manageMenuFrame.setResizable(true);
        manageMenuFrame.setLayout(new BorderLayout());
        manageMenuFrame.getContentPane().setBackground(DesignSystem.BACKGROUND_COLOR);
        manageMenuFrame.applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);

        JPanel headerPanel = UIHelper.createHeaderPanel(
            DesignSystem.ICON_ADD + " إضافة صنف جديد",
            "أضف منتجات جديدة إلى القائمة"
        );
        manageMenuFrame.add(headerPanel, BorderLayout.NORTH);

        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new BoxLayout(inputPanel, BoxLayout.Y_AXIS));
        inputPanel.setBorder(new EmptyBorder(40, 50, 40, 50));
        inputPanel.setBackground(DesignSystem.BACKGROUND_COLOR);

        String[] categories = {"Burger", "Pizza", "Noodles & Pasta", "Sandwich", "Fry Items", "Cakes", "Refreshment"};
        JComboBox<String> categoryComboBox = new JComboBox<>(categories);
        UIHelper.styleComboBox(categoryComboBox);
        inputPanel.add(UIHelper.createInputRow("🏷️ الفئة", categoryComboBox));
        inputPanel.add(Box.createVerticalStrut(20));

        JTextField foodNameField = new JTextField();
        UIHelper.styleTextField(foodNameField);
        inputPanel.add(UIHelper.createInputRow("🍽️ اسم الطعام", foodNameField));
        inputPanel.add(Box.createVerticalStrut(20));

        JTextField priceField = new JTextField();
        UIHelper.styleTextField(priceField);
        inputPanel.add(UIHelper.createInputRow("💰 السعر (ريال)", priceField));

        JScrollPane scrollPane = new JScrollPane(inputPanel);
        scrollPane.setBorder(null);
        manageMenuFrame.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        buttonPanel.setBorder(new EmptyBorder(20, 50, 40, 50));
        buttonPanel.setBackground(DesignSystem.BACKGROUND_COLOR);

        JButton addButton = new JButton(DesignSystem.ICON_ADD + " إضافة إلى القائمة");
        UIHelper.styleButton(addButton, DesignSystem.ACCENT_COLOR, Color.WHITE);

        JButton cancelButton = new JButton("✕ إلغاء");
        UIHelper.styleButton(cancelButton, DesignSystem.ERROR_COLOR, Color.WHITE);

        buttonPanel.add(addButton);
        buttonPanel.add(cancelButton);
        manageMenuFrame.add(buttonPanel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> {
            try {
                String name = foodNameField.getText().trim();
                String priceText = priceField.getText().trim();

                if (name.isEmpty() || priceText.isEmpty()) {
                    JOptionPane.showMessageDialog(manageMenuFrame, "يرجى ملء جميع الحقول", "تنبيه", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                double price = Double.parseDouble(priceText);
                if (price <= 0) {
                    JOptionPane.showMessageDialog(manageMenuFrame, "يرجى إدخال سعر موجب", "خطأ", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (addMenuItem((String) categoryComboBox.getSelectedItem(), name, price)) {
                    JOptionPane.showMessageDialog(manageMenuFrame, "✓ تمت إضافة الصنف بنجاح!", "نجاح", JOptionPane.INFORMATION_MESSAGE);
                    foodNameField.setText("");
                    priceField.setText("");
                    categoryComboBox.setSelectedIndex(0);
                } else {
                    JOptionPane.showMessageDialog(manageMenuFrame, "حدث خطأ أثناء الإضافة", "خطأ", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(manageMenuFrame, "يرجى إدخال سعر صحيح", "خطأ", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelButton.addActionListener(e -> manageMenuFrame.dispose());

        manageMenuFrame.setLocationRelativeTo(null);
        manageMenuFrame.setVisible(true);
    }

    public static boolean addMenuItem(String category, String foodName, double price) {
        try (Connection conn = getAccess();
             PreparedStatement pst = conn.prepareStatement("INSERT INTO menu(Category, FoodName, Price) VALUES (?,?,?)")) {
            pst.setString(1, category);
            pst.setString(2, foodName);
            pst.setDouble(3, price);
            return pst.executeUpdate() > 0;
        } catch (Exception ex) {
            return false;
        }
    }
}
