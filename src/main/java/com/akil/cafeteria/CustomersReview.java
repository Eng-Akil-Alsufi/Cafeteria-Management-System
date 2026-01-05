package com.akil.cafeteria;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

/**
 * واجهة مراجعات العملاء وإدارتها
 */
public class CustomersReview extends AccessDatabase {
    
    public static void display() {
        JFrame reviewFrame = new JFrame("آراء ومراجعات العملاء");
        reviewFrame.setSize(900, 850);
        reviewFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        reviewFrame.setResizable(true);
        reviewFrame.setLayout(new BorderLayout());
        reviewFrame.getContentPane().setBackground(DesignSystem.BACKGROUND_COLOR);
        reviewFrame.applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);

        JPanel headerPanel = UIHelper.createHeaderPanel(
            DesignSystem.ICON_REVIEWS + " آراء ومراجعات العملاء",
            "شارك رأيك وتقييمك معنا"
        );
        reviewFrame.add(headerPanel, BorderLayout.NORTH);

        JPanel mainContainer = new JPanel(new BorderLayout(0, 20));
        mainContainer.setBackground(DesignSystem.BACKGROUND_COLOR);
        mainContainer.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel reviewsPanel = new JPanel(new BorderLayout());
        reviewsPanel.setBackground(Color.WHITE);
        reviewsPanel.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(DesignSystem.BORDER_COLOR, 1),
            new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel reviewsTitle = new JLabel("⭐ المراجعات السابقة");
        reviewsTitle.setFont(DesignSystem.TITLE_SMALL);
        reviewsTitle.setForeground(DesignSystem.PRIMARY_COLOR);
        reviewsPanel.add(reviewsTitle, BorderLayout.NORTH);
        reviewsTitle.applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);

        Vector<String> columnNames = new Vector<>();
        columnNames.add("اسم العميل");
        columnNames.add("المراجعة والتعليق");

        Vector<Vector<Object>> data = new Vector<>();
        try (Connection conn = getAccess();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM review")) {
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getString("CustomerName"));
                row.add(rs.getString("Review"));
                data.add(row);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(reviewFrame, "خطأ في تحميل المراجعات: " + ex.getMessage(), "خطأ", JOptionPane.ERROR_MESSAGE);
        }

        JTable reviewTable = new JTable(new DefaultTableModel(data, columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        reviewTable.applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        UIHelper.styleTable(reviewTable);

        JScrollPane tableScroll = new JScrollPane(reviewTable);
        tableScroll.setBorder(new EmptyBorder(10, 0, 0, 0));
        tableScroll.getViewport().setBackground(Color.WHITE);
        reviewsPanel.add(tableScroll, BorderLayout.CENTER);

        mainContainer.add(reviewsPanel, BorderLayout.CENTER);

        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new BoxLayout(inputPanel, BoxLayout.Y_AXIS));
        inputPanel.setBackground(Color.WHITE);
        inputPanel.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(DesignSystem.BORDER_COLOR, 1),
            new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel addReviewTitle = new JLabel("✍️ أضف مراجعتك الخاصة");
        addReviewTitle.setFont(DesignSystem.TITLE_SMALL);
        addReviewTitle.setForeground(DesignSystem.PRIMARY_COLOR);
        addReviewTitle.setAlignmentX(Component.RIGHT_ALIGNMENT);
        inputPanel.add(addReviewTitle);
        inputPanel.add(Box.createVerticalStrut(20));

        JTextField nameField = new JTextField();
        UIHelper.styleTextField(nameField);
        inputPanel.add(UIHelper.createInputRow("👤 اسمك", nameField));
        inputPanel.add(Box.createVerticalStrut(20));

        JTextArea reviewArea = new JTextArea(4, 30);
        reviewArea.setFont(DesignSystem.BODY_REGULAR);
        reviewArea.setLineWrap(true);
        reviewArea.setWrapStyleWord(true);
        reviewArea.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        reviewArea.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(DesignSystem.BORDER_COLOR, 1),
            new EmptyBorder(8, 10, 8, 10)
        ));

        JScrollPane reviewScroll = new JScrollPane(reviewArea);
        reviewScroll.setPreferredSize(new Dimension(0, 120));
        inputPanel.add(UIHelper.createInputRow("💬 مراجعتك", reviewScroll));

        mainContainer.add(inputPanel, BorderLayout.SOUTH);

        JScrollPane mainScroll = new JScrollPane(mainContainer);
        mainScroll.setBorder(null);
        reviewFrame.add(mainScroll, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        buttonPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        buttonPanel.setBackground(DesignSystem.BACKGROUND_COLOR);

        JButton submitButton = new JButton("✓ نشر المراجعة");
        UIHelper.styleButton(submitButton, DesignSystem.ACCENT_COLOR, Color.WHITE);

        JButton cancelButton = new JButton("✕ إغلاق");
        UIHelper.styleButton(cancelButton, DesignSystem.ERROR_COLOR, Color.WHITE);

        buttonPanel.add(submitButton);
        buttonPanel.add(cancelButton);
        reviewFrame.add(buttonPanel, BorderLayout.SOUTH);

        submitButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            String review = reviewArea.getText().trim();

            if (name.isEmpty() || review.isEmpty()) {
                JOptionPane.showMessageDialog(reviewFrame, "يرجى ملء جميع الحقول", "تنبيه", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (addReview(name, review)) {
                JOptionPane.showMessageDialog(reviewFrame, "✓ شكراً لمشاركتك رأيك!", "نجاح", JOptionPane.INFORMATION_MESSAGE);
                reviewFrame.dispose();
                display();
            }
        });

        cancelButton.addActionListener(e -> reviewFrame.dispose());

        reviewFrame.setLocationRelativeTo(null);
        reviewFrame.setVisible(true);
    }

    public static boolean addReview(String name, String review) {
        try (Connection conn = getAccess();
             PreparedStatement pst = conn.prepareStatement("INSERT INTO review (CustomerName, Review) VALUES (?, ?)")) {
            pst.setString(1, name);
            pst.setString(2, review);
            return pst.executeUpdate() > 0;
        } catch (Exception ex) {
            return false;
        }
    }

    public static void manageReviews() {
        JFrame manageFrame = new JFrame("إدارة مراجعات العملاء");
        manageFrame.setSize(1000, 700);
        manageFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        manageFrame.setResizable(true);
        manageFrame.setLayout(new BorderLayout());
        manageFrame.getContentPane().setBackground(DesignSystem.BACKGROUND_COLOR);
        manageFrame.applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);

        JPanel headerPanel = UIHelper.createHeaderPanel("⚙️ إدارة المراجعات", "حذف أو تعديل المراجعات");
        manageFrame.add(headerPanel, BorderLayout.NORTH);

        Vector<String> columnNames = new Vector<>();
        columnNames.add("رقم");
        columnNames.add("اسم العميل");
        columnNames.add("المراجعة");

        Vector<Vector<Object>> data = new Vector<>();
        try (Connection conn = getAccess();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM review")) {
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("ReviewID"));
                row.add(rs.getString("CustomerName"));
                row.add(rs.getString("Review"));
                data.add(row);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(manageFrame, "خطأ: " + ex.getMessage(), "خطأ", JOptionPane.ERROR_MESSAGE);
        }

        JTable table = new JTable(new DefaultTableModel(data, columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        table.applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        UIHelper.styleTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(new EmptyBorder(20, 20, 20, 20));
        scrollPane.getViewport().setBackground(Color.WHITE);
        manageFrame.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        buttonPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        buttonPanel.setBackground(DesignSystem.BACKGROUND_COLOR);

        JButton deleteButton = new JButton(DesignSystem.ICON_DELETE + " حذف المراجعة المحددة");
        UIHelper.styleButton(deleteButton, DesignSystem.ERROR_COLOR, Color.WHITE);

        JButton closeButton = new JButton("✕ إغلاق");
        UIHelper.styleButton(closeButton, DesignSystem.PRIMARY_COLOR, Color.WHITE);

        buttonPanel.add(deleteButton);
        buttonPanel.add(closeButton);
        manageFrame.add(buttonPanel, BorderLayout.SOUTH);

        deleteButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(manageFrame, "يرجى تحديد مراجعة للحذف", "تنبيه", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (JOptionPane.showConfirmDialog(manageFrame, "هل أنت متأكد من حذف هذه المراجعة؟", "تأكيد الحذف", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try (Connection c = getAccess();
                     PreparedStatement p = c.prepareStatement("DELETE FROM review WHERE ReviewID = ?")) {
                    p.setInt(1, (int) table.getValueAt(row, 0));
                    if (p.executeUpdate() > 0) {
                        JOptionPane.showMessageDialog(manageFrame, "✓ تم حذف المراجعة بنجاح", "نجاح", JOptionPane.INFORMATION_MESSAGE);
                        manageFrame.dispose();
                        manageReviews();
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(manageFrame, "خطأ: " + ex.getMessage(), "خطأ", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        closeButton.addActionListener(e -> manageFrame.dispose());

        manageFrame.setLocationRelativeTo(null);
        manageFrame.setVisible(true);
    }
}
