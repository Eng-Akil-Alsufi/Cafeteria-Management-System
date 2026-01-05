package com.akil.cafeteria;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * واجهة تسجيل الدخول والقائمة الرئيسية لنظام إدارة الكافتيريا
 */
public class cafeteria_controlling_system1 {
    private static JFrame frame;
    private static JTextField usernameField;
    private static JPasswordField passwordField;

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        frame = new JFrame("كافتيريا المذاق - تسجيل الدخول");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(600, 700);
        frame.setResizable(true);
        frame.getContentPane().setBackground(DesignSystem.BACKGROUND_COLOR);
        frame.applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(DesignSystem.BACKGROUND_COLOR);

        JPanel cardPanel = new JPanel(new BorderLayout());
        cardPanel.setBackground(Color.WHITE);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
            new EmptyBorder(40, 40, 40, 40),
            BorderFactory.createLineBorder(DesignSystem.BORDER_COLOR, 1, true)
        ));

        JPanel headerPanel = createLoginHeader();
        JPanel formPanel = createLoginForm();
        
        JButton loginButton = new JButton("دخول");
        UIHelper.styleButton(loginButton, DesignSystem.ACCENT_COLOR, Color.WHITE);
        loginButton.setPreferredSize(new Dimension(0, 55));

        cardPanel.add(headerPanel, BorderLayout.NORTH);
        cardPanel.add(formPanel, BorderLayout.CENTER);
        cardPanel.add(loginButton, BorderLayout.SOUTH);

        mainPanel.add(cardPanel, BorderLayout.CENTER);
        
        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setBorder(null);
        frame.add(scrollPane);
        
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        loginButton.addActionListener(e -> handleLogin());
    }

    private static JPanel createLoginHeader() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(new EmptyBorder(30, 0, 30, 0));

        JLabel iconLabel = new JLabel(DesignSystem.ICON_MENU, SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 80));

        JLabel titleLabel = new JLabel("مرحباً بك", SwingConstants.CENTER);
        titleLabel.setFont(DesignSystem.TITLE_LARGE);
        titleLabel.setForeground(DesignSystem.PRIMARY_COLOR);

        JLabel subtitleLabel = new JLabel("نظام إدارة الكافتيريا المتكامل", SwingConstants.CENTER);
        subtitleLabel.setFont(DesignSystem.BODY_SMALL);
        subtitleLabel.setForeground(DesignSystem.TEXT_SECONDARY);

        JPanel textPanel = new JPanel(new GridLayout(3, 1, 0, 10));
        textPanel.setOpaque(false);
        textPanel.add(iconLabel);
        textPanel.add(titleLabel);
        textPanel.add(subtitleLabel);

        headerPanel.add(textPanel, BorderLayout.CENTER);
        return headerPanel;
    }

    private static JPanel createLoginForm() {
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(Color.WHITE);
        formPanel.applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        
        usernameField = new JTextField();
        UIHelper.styleTextField(usernameField);
        formPanel.add(UIHelper.createInputRow(DesignSystem.ICON_ACCOUNT + " اسم المستخدم", usernameField));
        
        formPanel.add(Box.createVerticalStrut(20));

        passwordField = new JPasswordField();
        UIHelper.stylePasswordField(passwordField);
        formPanel.add(UIHelper.createInputRow("🔐 كلمة المرور", passwordField));

        return formPanel;
    }

    private static void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "يرجى إدخال اسم المستخدم وكلمة المرور", "تنبيه", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (Login.checkCredentials(username, password)) {
            frame.dispose();
            showMainMenu();
        } else {
            JOptionPane.showMessageDialog(frame, "اسم المستخدم أو كلمة المرور غير صحيحة", "خطأ", JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
        }
    }

    private static void showMainMenu() {
        JFrame mainMenuFrame = new JFrame("كافتيريا المذاق - لوحة التحكم");
        mainMenuFrame.setSize(700, 850);
        mainMenuFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainMenuFrame.setResizable(true);
        mainMenuFrame.setLayout(new BorderLayout());
        mainMenuFrame.getContentPane().setBackground(DesignSystem.BACKGROUND_COLOR);
        mainMenuFrame.applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);

        JPanel headerPanel = UIHelper.createHeaderPanel("لوحة التحكم", "نظام إدارة الكافتيريا المتكامل");
        mainMenuFrame.add(headerPanel, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel(new GridLayout(0, 2, 20, 20));
        contentPanel.setBorder(new EmptyBorder(40, 40, 40, 40));
        contentPanel.setBackground(DesignSystem.BACKGROUND_COLOR);

        String[][] buttonData = {
            {"👤 إنشاء حساب جديد", "0"},
            {"🍴 عرض قائمة الطعام", "1"},
            {"📝 تسجيل طلب وجبة", "2"},
            {"⭐ مراجعات العملاء", "3"},
            {"⚙️ إدارة النظام", "4"},
            {"🚚 طلب توصيل للمنازل", "5"}
        };

        JButton[] buttons = new JButton[buttonData.length];
        
        for (int i = 0; i < buttonData.length; i++) {
            buttons[i] = new JButton(buttonData[i][0]);
            UIHelper.styleButton(buttons[i], Color.WHITE, DesignSystem.PRIMARY_COLOR);
            buttons[i].setBorder(BorderFactory.createLineBorder(DesignSystem.BORDER_COLOR, 2, true));
            buttons[i].setFont(DesignSystem.BODY_BOLD);
            
            final int index = i;
            buttons[i].addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    buttons[index].setBackground(DesignSystem.ACCENT_COLOR);
                    buttons[index].setForeground(Color.WHITE);
                }

                public void mouseExited(java.awt.event.MouseEvent evt) {
                    buttons[index].setBackground(Color.WHITE);
                    buttons[index].setForeground(DesignSystem.PRIMARY_COLOR);
                }
            });

            contentPanel.add(buttons[i]);
        }

        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        mainMenuFrame.add(scrollPane, BorderLayout.CENTER);
        
        mainMenuFrame.setLocationRelativeTo(null);
        mainMenuFrame.setVisible(true);

        buttons[0].addActionListener(e -> showCreateAccountDialog(mainMenuFrame));
        buttons[1].addActionListener(e -> FoodMenu.display());
        buttons[2].addActionListener(e -> OrderList.order());
        buttons[3].addActionListener(e -> CustomersReview.display());
        buttons[4].addActionListener(e -> FoodMenu.manageMenu());
        buttons[5].addActionListener(e -> HomeDeliveryList.newHomeDelivery());
    }

    private static void showCreateAccountDialog(JFrame parent) {
        JDialog dialog = new JDialog(parent, "إنشاء حساب جديد", true);
        dialog.setSize(600, 500);
        dialog.setResizable(true);
        dialog.setLayout(new BorderLayout());
        dialog.applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        dialog.getContentPane().setBackground(DesignSystem.BACKGROUND_COLOR);

        JPanel headerPanel = UIHelper.createHeaderPanel("حساب جديد", "أنشئ حسابك الآن");
        dialog.add(headerPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBorder(new EmptyBorder(40, 40, 40, 40));
        formPanel.setBackground(DesignSystem.BACKGROUND_COLOR);

        JTextField newUsernameField = new JTextField();
        UIHelper.styleTextField(newUsernameField);
        formPanel.add(UIHelper.createInputRow("👤 اسم المستخدم", newUsernameField));
        
        formPanel.add(Box.createVerticalStrut(20));

        JPasswordField newPasswordField = new JPasswordField();
        UIHelper.stylePasswordField(newPasswordField);
        formPanel.add(UIHelper.createInputRow("🔐 كلمة المرور", newPasswordField));

        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(null);
        dialog.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        buttonPanel.setBorder(new EmptyBorder(20, 40, 40, 40));
        buttonPanel.setBackground(DesignSystem.BACKGROUND_COLOR);

        JButton createButton = new JButton("✓ إنشاء الحساب");
        UIHelper.styleButton(createButton, DesignSystem.ACCENT_COLOR, Color.WHITE);

        JButton cancelButton = new JButton("✕ إلغاء");
        UIHelper.styleButton(cancelButton, DesignSystem.ERROR_COLOR, Color.WHITE);

        buttonPanel.add(createButton);
        buttonPanel.add(cancelButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        createButton.addActionListener(e -> {
            String username = newUsernameField.getText().trim();
            String password = new String(newPasswordField.getPassword()).trim();

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "يرجى ملء جميع الحقول", "تنبيه", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (Login.createAccount(username, password)) {
                JOptionPane.showMessageDialog(dialog, "تم إنشاء الحساب بنجاح!", "نجاح", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }
}
