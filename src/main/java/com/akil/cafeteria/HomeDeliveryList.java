package com.akil.cafeteria;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

/**
 * واجهة خدمة التوصيل للمنازل
 */
public class HomeDeliveryList extends AccessDatabase {
    
    public static void newHomeDelivery() {
        JFrame deliveryFrame = new JFrame("خدمة التوصيل للمنازل");
        deliveryFrame.setSize(800, 900);
        deliveryFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        deliveryFrame.setResizable(true);
        deliveryFrame.setLayout(new BorderLayout());
        deliveryFrame.getContentPane().setBackground(DesignSystem.BACKGROUND_COLOR);
        deliveryFrame.applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);

        JPanel headerPanel = UIHelper.createHeaderPanel(
            DesignSystem.ICON_DELIVERY + " خدمة التوصيل السريع",
            "اطلب وجبتك وسيتم توصيلها إلى منزلك"
        );
        deliveryFrame.add(headerPanel, BorderLayout.NORTH);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(new EmptyBorder(30, 30, 30, 30));
        mainPanel.setBackground(DesignSystem.BACKGROUND_COLOR);

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(Color.WHITE);
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(DesignSystem.BORDER_COLOR, 1),
            new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel infoTitle = new JLabel("👤 بيانات العميل");
        UIHelper.styleLabel(infoTitle, true);
        infoTitle.setAlignmentX(Component.RIGHT_ALIGNMENT);
        infoPanel.add(infoTitle);
        infoPanel.add(Box.createVerticalStrut(20));

        JTextField nameField = new JTextField();
        UIHelper.styleTextField(nameField);
        infoPanel.add(UIHelper.createInputRow("الاسم", nameField));
        infoPanel.add(Box.createVerticalStrut(15));

        JTextField locationField = new JTextField();
        UIHelper.styleTextField(locationField);
        infoPanel.add(UIHelper.createInputRow("📍 العنوان", locationField));

        mainPanel.add(infoPanel);
        mainPanel.add(Box.createVerticalStrut(20));

        JPanel selectionPanel = new JPanel();
        selectionPanel.setLayout(new BoxLayout(selectionPanel, BoxLayout.Y_AXIS));
        selectionPanel.setBackground(Color.WHITE);
        selectionPanel.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(DesignSystem.BORDER_COLOR, 1),
            new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel selectionTitle = new JLabel("🍽️ اختر الوجبات");
        UIHelper.styleLabel(selectionTitle, true);
        selectionTitle.setAlignmentX(Component.RIGHT_ALIGNMENT);
        selectionPanel.add(selectionTitle);
        selectionPanel.add(Box.createVerticalStrut(20));

        JComboBox<String> menuItemsComboBox = new JComboBox<>();
        UIHelper.styleComboBox(menuItemsComboBox);
        selectionPanel.add(UIHelper.createInputRow("الوجبة", menuItemsComboBox));
        selectionPanel.add(Box.createVerticalStrut(15));

        JSpinner quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
        quantitySpinner.setPreferredSize(new Dimension(100, DesignSystem.INPUT_HEIGHT));
        quantitySpinner.setFont(DesignSystem.BODY_REGULAR);
        ((JSpinner.DefaultEditor) quantitySpinner.getEditor()).getTextField().setHorizontalAlignment(JTextField.RIGHT);
        selectionPanel.add(UIHelper.createInputRow("الكمية", quantitySpinner));

        try (Connection conn = getAccess();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT FoodName FROM menu")) {
            while (rs.next()) {
                menuItemsComboBox.addItem(rs.getString("FoodName"));
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(deliveryFrame, "خطأ في تحميل القائمة: " + ex.getMessage(), "خطأ", JOptionPane.ERROR_MESSAGE);
        }

        JButton addItemButton = new JButton(DesignSystem.ICON_ADD + " إضافة للطلب");
        UIHelper.styleButton(addItemButton, DesignSystem.ACCENT_COLOR, Color.WHITE);
        addItemButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        selectionPanel.add(Box.createVerticalStrut(20));
        selectionPanel.add(addItemButton);

        Vector<String> selectedItems = new Vector<>();
        DefaultListModel<String> listModel = new DefaultListModel<>();
        JList<String> itemsList = new JList<>(listModel);
        itemsList.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        itemsList.setFont(DesignSystem.BODY_REGULAR);
        itemsList.setBackground(new Color(248, 249, 250));
        itemsList.setBorder(new LineBorder(DesignSystem.BORDER_COLOR, 1));
        JScrollPane listScroll = new JScrollPane(itemsList);
        listScroll.setPreferredSize(new Dimension(0, 150));
        listScroll.setBorder(new EmptyBorder(10, 0, 0, 0));

        JLabel selectedLabel = new JLabel("📋 الوجبات المختارة:");
        UIHelper.styleLabel(selectedLabel, true);
        selectionPanel.add(Box.createVerticalStrut(20));
        selectionPanel.add(selectedLabel);
        selectionPanel.add(listScroll);

        JButton removeButton = new JButton(DesignSystem.ICON_DELETE + " حذف العنصر المحدد");
        UIHelper.styleButton(removeButton, DesignSystem.ERROR_COLOR, Color.WHITE);
        removeButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        selectionPanel.add(Box.createVerticalStrut(15));
        selectionPanel.add(removeButton);

        addItemButton.addActionListener(e -> {
            String item = menuItemsComboBox.getSelectedItem() + " (عدد: " + quantitySpinner.getValue() + ")";
            selectedItems.add(item);
            listModel.addElement(item);
        });

        removeButton.addActionListener(e -> {
            int index = itemsList.getSelectedIndex();
            if (index != -1) {
                selectedItems.remove(index);
                listModel.remove(index);
            }
        });

        mainPanel.add(selectionPanel);
        mainPanel.add(Box.createVerticalStrut(20));

        JScrollPane mainScroll = new JScrollPane(mainPanel);
        mainScroll.setBorder(BorderFactory.createEmptyBorder());
        mainScroll.getViewport().setBackground(DesignSystem.BACKGROUND_COLOR);
        deliveryFrame.add(mainScroll, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        buttonPanel.setBorder(new EmptyBorder(20, 30, 30, 30));
        buttonPanel.setBackground(DesignSystem.BACKGROUND_COLOR);

        JButton submitButton = new JButton("✓ تأكيد وإرسال الطلب");
        UIHelper.styleButton(submitButton, DesignSystem.ACCENT_COLOR, Color.WHITE);

        JButton cancelButton = new JButton("✕ إلغاء");
        UIHelper.styleButton(cancelButton, DesignSystem.ERROR_COLOR, Color.WHITE);

        buttonPanel.add(submitButton);
        buttonPanel.add(cancelButton);
        deliveryFrame.add(buttonPanel, BorderLayout.SOUTH);

        submitButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            String location = locationField.getText().trim();

            if (name.isEmpty() || location.isEmpty() || selectedItems.isEmpty()) {
                JOptionPane.showMessageDialog(deliveryFrame, "يرجى إدخال البيانات واختيار وجبة واحدة على الأقل", "تنبيه", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try (Connection conn = getAccess();
                 PreparedStatement pstmt = conn.prepareStatement(
                     "INSERT INTO homedeliverylist (CustomerName, ItemNo_Quantity, Location, TotalPrice, date) VALUES (?, ?, ?, ?, NOW())"
                 )) {
                pstmt.setString(1, name);
                pstmt.setString(2, String.join(", ", selectedItems));
                pstmt.setString(3, location);
                pstmt.setDouble(4, selectedItems.size() * 20.0);

                if (pstmt.executeUpdate() > 0) {
                    JOptionPane.showMessageDialog(deliveryFrame, "✓ تم استلام طلب التوصيل بنجاح!\nسيتم توصيل طلبك قريباً", "نجاح", JOptionPane.INFORMATION_MESSAGE);
                    deliveryFrame.dispose();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(deliveryFrame, "خطأ: " + ex.getMessage(), "خطأ", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelButton.addActionListener(e -> deliveryFrame.dispose());

        deliveryFrame.setLocationRelativeTo(null);
        deliveryFrame.setVisible(true);
    }
}
