package com.trasua.view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import com.trasua.dao.DataDAO;

public class DangNhapUI extends JFrame {
    private JTextField txtUser;
    private JPasswordField txtPass;
    private JButton btnLogin, btnRegister; // Thêm biến nút Đăng ký

    public DangNhapUI() {
        setTitle("Đăng Nhập Hệ Thống");
        setSize(400, 300); // Tăng chiều cao lên 300 để chứa đủ 2 nút
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Căn giữa màn hình
        setLayout(null); // Layout tự do

        // Tiêu đề (Căn giữa đẹp hơn)
        JLabel lblTitle = new JLabel("LOGIN", JLabel.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitle.setBounds(0, 10, 380, 30); // Width 380 để căn giữa khung 400
        add(lblTitle);

        // Username
        JLabel lblUser = new JLabel("Username:");
        lblUser.setBounds(40, 60, 80, 25);
        add(lblUser);

        txtUser = new JTextField();
        txtUser.setBounds(120, 60, 200, 25);
        add(txtUser);

        // Password
        JLabel lblPass = new JLabel("Password:");
        lblPass.setBounds(40, 100, 80, 25);
        add(lblPass);

        txtPass = new JPasswordField();
        txtPass.setBounds(120, 100, 200, 25);
        add(txtPass);

        // --- KHU VỰC CÁC NÚT BẤM ---
        
        // 1. Nút Đăng nhập
        btnLogin = new JButton("Đăng Nhập");
        btnLogin.setBounds(50, 160, 130, 35);
        btnLogin.setBackground(Color.BLUE);
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("Arial", Font.BOLD, 12));
        add(btnLogin);
        
        // 2. Nút Đăng ký (MỚI)
        btnRegister = new JButton("Đăng Ký");
        btnRegister.setBounds(200, 160, 130, 35);
        btnRegister.setBackground(new Color(255, 102, 0)); // Màu cam cho nổi bật
        btnRegister.setForeground(Color.WHITE);
        btnRegister.setFont(new Font("Arial", Font.BOLD, 12));
        add(btnRegister);

        // Thêm tính năng nhấn Enter để kích hoạt nút Đăng nhập
        getRootPane().setDefaultButton(btnLogin);

        // --- XỬ LÝ SỰ KIỆN ---

        // Sự kiện Đăng nhập
        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                xuLyDangNhap();
            }
        });

        // Sự kiện Đăng ký -> Mở form DangKyUI
        btnRegister.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Mở cửa sổ đăng ký
                new DangKyUI().setVisible(true);
            }
        });
    }

    // Hàm xử lý logic đăng nhập
    private void xuLyDangNhap() {
        String u = txtUser.getText();
        String p = new String(txtPass.getPassword());
        
        DataDAO dao = new DataDAO();
        if (dao.checkLogin(u, p)) {
            JOptionPane.showMessageDialog(this, "Đăng nhập thành công!");
            
            // Mở Dashboard chính
            new MainDashboard().setVisible(true); 
            
            // Đóng cửa sổ đăng nhập
            dispose(); 
        } else {
            JOptionPane.showMessageDialog(this, "Sai tài khoản hoặc mật khẩu!\n(Nếu chưa có tài khoản, hãy nhấn Đăng Ký)");
        }
    }
}