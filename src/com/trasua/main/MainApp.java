package com.trasua.main;

import javax.swing.SwingUtilities;
import com.trasua.view.DangNhapUI;

public class MainApp {
    public static void main(String[] args) {
        // Sử dụng SwingUtilities để chạy giao diện trên luồng sự kiện (Chuẩn Java Swing)
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                // Chạy màn hình đăng nhập đầu tiên
                new DangNhapUI().setVisible(true);
            }
        });
    }
}