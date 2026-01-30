package com.trasua.connect;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnect {
    
    // Kết nối vào trasua_db vừa tạo
    private static String DB_URL = "jdbc:mysql://localhost:3306/trasua_db?useSSL=false&characterEncoding=UTF-8&allowPublicKeyRetrieval=true";
    private static String USER_NAME = "root"; 
    private static String PASSWORD = ""; 

    public static Connection getConnection() {
        Connection conn = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(DB_URL, USER_NAME, PASSWORD);
        } catch (Exception ex) {
            System.out.println("Kết nối thất bại: " + ex.getMessage());
        }
        return conn;
    }
}