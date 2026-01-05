package com.akil.cafeteria;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * فئة مساعدة لتطبيق التنسيق الموحد (UI Helper)
 */
public class UIHelper {

    public static void styleButton(JButton button, Color bg, Color fg) {
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFocusPainted(false);
        button.setBorder(new LineBorder(bg.darker(), 1));
        button.setFont(DesignSystem.BODY_BOLD);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bg.brighter());
            }
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bg);
            }
        });
    }

    public static void styleTextField(JTextField field) {
        field.setPreferredSize(new Dimension(300, DesignSystem.INPUT_HEIGHT));
        field.setFont(DesignSystem.BODY_REGULAR);
        field.setHorizontalAlignment(JTextField.RIGHT);
        field.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(DesignSystem.BORDER_COLOR, 1),
            new EmptyBorder(5, 10, 5, 10)
        ));
        field.setBackground(Color.WHITE);
    }

    public static void stylePasswordField(JPasswordField field) {
        field.setPreferredSize(new Dimension(300, DesignSystem.INPUT_HEIGHT));
        field.setFont(DesignSystem.BODY_REGULAR);
        field.setHorizontalAlignment(JPasswordField.RIGHT);
        field.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(DesignSystem.BORDER_COLOR, 1),
            new EmptyBorder(5, 10, 5, 10)
        ));
        field.setBackground(Color.WHITE);
    }

    public static void styleComboBox(JComboBox<?> comboBox) {
        comboBox.setPreferredSize(new Dimension(300, DesignSystem.INPUT_HEIGHT));
        comboBox.setFont(DesignSystem.BODY_REGULAR);
        comboBox.setBackground(Color.WHITE);
        comboBox.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        ((JLabel)comboBox.getRenderer()).setHorizontalAlignment(SwingConstants.RIGHT);
    }

    public static void styleLabel(JLabel label, boolean isBold) {
        label.setFont(isBold ? DesignSystem.BODY_BOLD : DesignSystem.BODY_REGULAR);
        label.setForeground(DesignSystem.TEXT_PRIMARY);
        label.setHorizontalAlignment(SwingConstants.RIGHT);
    }

    public static JPanel createInputRow(String labelText, JComponent input) {
        JPanel row = new JPanel(new BorderLayout(15, 0));
        row.setOpaque(false);
        row.applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);

        JLabel label = new JLabel(labelText);
        styleLabel(label, true);
        label.setPreferredSize(new Dimension(150, DesignSystem.INPUT_HEIGHT));

        row.add(label, BorderLayout.EAST);
        row.add(input, BorderLayout.CENTER);

        return row;
    }

    public static JPanel createHeaderPanel(String title, String subtitle) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(DesignSystem.PRIMARY_COLOR);
        header.setBorder(new EmptyBorder(25, 30, 25, 30));
        header.applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(DesignSystem.TITLE_MEDIUM);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        JLabel subLabel = new JLabel(subtitle);
        subLabel.setFont(DesignSystem.BODY_SMALL);
        subLabel.setForeground(new Color(255, 255, 255, 180));
        subLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        textPanel.setOpaque(false);
        textPanel.add(titleLabel);
        textPanel.add(subLabel);

        header.add(textPanel, BorderLayout.CENTER);
        return header;
    }

    public static void styleTable(JTable table) {
        table.setFont(DesignSystem.BODY_REGULAR);
        table.setRowHeight(45);
        table.setSelectionBackground(new Color(212, 175, 55, 40));
        table.setSelectionForeground(DesignSystem.PRIMARY_COLOR);
        table.setGridColor(DesignSystem.BORDER_COLOR);
        table.setShowVerticalLines(false);
        table.applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);

        JTableHeader header = table.getTableHeader();
        header.setBackground(DesignSystem.PRIMARY_COLOR);
        header.setForeground(Color.WHITE);
        header.setFont(DesignSystem.BODY_BOLD);
        header.setPreferredSize(new Dimension(0, 50));

        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(JLabel.RIGHT);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(rightRenderer);
        }
    }
}
