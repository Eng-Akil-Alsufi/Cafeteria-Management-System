/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.akil.cafeteria;

import javax.swing.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Login extends AccessDatabase {
    // إضافة طريقتين جديدتين لتتوافق مع الواجهة الرئيسية
    public static boolean checkCredentials(String username, String password) {
        try {
            Connection localCon = getAccess();
            PreparedStatement localPreSt = localCon.prepareStatement("SELECT * FROM login WHERE Username=? AND Password=?");
            localPreSt.setString(1, username);
            localPreSt.setString(2, password);
            ResultSet localRs = localPreSt.executeQuery();
            
            boolean isValid = localRs.next();
            
            // إغلاق الموارد
            localRs.close();
            localPreSt.close();
            localCon.close();
            
            return isValid;
        } catch (SQLException | ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null, "خطأ في التحقق: " + e.getMessage());
            return false;
        }
    }

    public static boolean createAccount(String username, String password) {
        try {
            Connection localCon = getAccess();
            
            // التحقق أولاً من عدم وجود المستخدم مسبقاً
            PreparedStatement checkStmt = localCon.prepareStatement("SELECT * FROM login WHERE Username=?");
            checkStmt.setString(1, username);
            ResultSet checkRs = checkStmt.executeQuery();
            
            if (checkRs.next()) {
                JOptionPane.showMessageDialog(null, "اسم المستخدم موجود بالفعل");
                checkRs.close();
                checkStmt.close();
                localCon.close();
                return false;
            }
            
            // إدراج المستخدم الجديد
            PreparedStatement insertStmt = localCon.prepareStatement("INSERT INTO login (Username, Password) VALUES (?, ?)");
            insertStmt.setString(1, username);
            insertStmt.setString(2, password);
            
            int rowsAffected = insertStmt.executeUpdate();
            
            // إغلاق الموارد
            insertStmt.close();
            localCon.close();
            
            return rowsAffected > 0;
        } catch (SQLException | ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null, "خطأ في إنشاء الحساب: " + e.getMessage());
            return false;
        }
    }

    // الاحتفاظ بالطرق الأصلية الموجودة
    static boolean checkPW() {
        // الكود الموجود سابقاً
        return false;
    }

    static void changePW() {
        // الكود الموجود سابقاً
    }
}