/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.akil.cafeteria;

import java.sql.*;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.logging.Level;
import java.util.logging.Logger;

public abstract class AccessDatabase {
    private static volatile Connection connection = null;
    private static final Lock connectionLock = new ReentrantLock();
    private static final Logger logger = Logger.getLogger(AccessDatabase.class.getName());

    // إعدادات الاتصال
    private static final String DB_URL = "jdbc:mysql://localhost/cafeteria_controlling_system?useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    // طريقة متزامنة للحصول على اتصال
    protected static synchronized Connection getAccess() throws SQLException, ClassNotFoundException {
        if (connection == null || connection.isClosed()) {
            connectionLock.lock();
            try {
                // تحميل تصريح JDBC
                Class.forName("com.mysql.cj.jdbc.Driver");
                
                // إنشاء اتصال جديد
                connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                
                // تكوين الاتصال
                connection.setAutoCommit(true);
                connection.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            } catch (SQLException | ClassNotFoundException ex) {
                logger.log(Level.SEVERE, "خطأ في إنشاء اتصال قاعدة البيانات", ex);
                throw ex;
            } finally {
                connectionLock.unlock();
            }
        }
        return connection;
    }

    // طريقة آمنة لإغلاق الموارد
    protected static void closeResources(Connection conn, Statement stmt, ResultSet rs) {
        try {
            if (rs != null) {
                rs.close();
            }
            if (stmt != null) {
                stmt.close();
            }
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } catch (SQLException ex) {
            logger.log(Level.SEVERE, "خطأ في إغلاق موارد قاعدة البيانات", ex);
        }
    }

    // طريقة لإجراء استعلام SELECT
    protected static ResultSet executeQuery(String sql, Object... params) throws SQLException, ClassNotFoundException {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = getAccess();
            pstmt = conn.prepareStatement(sql);
            
            // تعيين المعاملات
            for (int i = 0; i < params.length; i++) {
                pstmt.setObject(i + 1, params[i]);
            }
            
            return pstmt.executeQuery();
        } catch (SQLException | ClassNotFoundException ex) {
            closeResources(conn, pstmt, null);
            logger.log(Level.SEVERE, "خطأ في تنفيذ استعلام SELECT", ex);
            throw ex;
        }
    }

    // طريقة لإجراء استعلامات INSERT, UPDATE, DELETE
    protected static int executeUpdate(String sql, Object... params) throws SQLException, ClassNotFoundException {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = getAccess();
            pstmt = conn.prepareStatement(sql);
            
            // تعيين المعاملات
            for (int i = 0; i < params.length; i++) {
                pstmt.setObject(i + 1, params[i]);
            }
            
            return pstmt.executeUpdate();
        } catch (SQLException | ClassNotFoundException ex) {
            logger.log(Level.SEVERE, "خطأ في تنفيذ استعلام UPDATE", ex);
            throw ex;
        } finally {
            closeResources(conn, pstmt, null);
        }
    }

    // طريقة للتحقق من وجود سجل
    protected static boolean checkExists(String sql, Object... params) throws SQLException, ClassNotFoundException {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = getAccess();
            pstmt = conn.prepareStatement(sql);
            
            // تعيين المعاملات
            for (int i = 0; i < params.length; i++) {
                pstmt.setObject(i + 1, params[i]);
            }
            
            rs = pstmt.executeQuery();
            return rs.next();
        } catch (SQLException | ClassNotFoundException ex) {
            logger.log(Level.SEVERE, "خطأ في التحقق من وجود السجل", ex);
            throw ex;
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }

    // طريقة لإعادة تعيين الاتصال
    protected static synchronized void resetConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException ex) {
            logger.log(Level.SEVERE, "خطأ في إعادة تعيين الاتصال", ex);
        } finally {
            connection = null;
        }
    }
}