package com.trasua.view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import com.trasua.dao.DataDAO;

public class DangKyUI extends JFrame {
    private JTextField txtFullname, txtUser;
    private JPasswordField txtPass, txtConfirmPass;
    private JButton btnRegister, btnCancel;

    public DangKyUI() {
        setTitle("Đăng Ký Tài Khoản Mới");
        setSize(400, 350);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Chỉ đóng cửa sổ này, không tắt app
        setLocationRelativeTo(null);
        setLayout(null);

        JLabel lblTitle = new JLabel("REGISTER", JLabel.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitle.setBounds(0, 10, 400, 30);
        add(lblTitle);

        // Họ và tên
        addLabel("Họ và tên:", 60);
        txtFullname = new JTextField();
        txtFullname.setBounds(130, 60, 200, 25);
        add(txtFullname);

        // Username
        addLabel("Tài khoản:", 100);
        txtUser = new JTextField();
        txtUser.setBounds(130, 100, 200, 25);
        add(txtUser);

        // Password
        addLabel("Mật khẩu:", 140);
        txtPass = new JPasswordField();
        txtPass.setBounds(130, 140, 200, 25);
        add(txtPass);

        // Confirm Password
        addLabel("Nhập lại MK:", 180);
        txtConfirmPass = new JPasswordField();
        txtConfirmPass.setBounds(130, 180, 200, 25);
        add(txtConfirmPass);

        // Buttons
        btnRegister = new JButton("Đăng Ký");
        btnRegister.setBounds(80, 230, 100, 30);
        btnRegister.setBackground(new Color(0, 153, 76));
        btnRegister.setForeground(Color.WHITE);
        add(btnRegister);

        btnCancel = new JButton("Hủy");
        btnCancel.setBounds(200, 230, 100, 30);
        add(btnCancel);

        // Xử lý sự kiện
        btnRegister.addActionListener(e -> xuLyDangKy());
        btnCancel.addActionListener(e -> dispose());
    }

    private void addLabel(String text, int y) {
        JLabel lbl = new JLabel(text);
        lbl.setBounds(30, y, 100, 25);
        add(lbl);
    }

    private void xuLyDangKy() {
        String name = txtFullname.getText();
        String u = txtUser.getText();
        String p = new String(txtPass.getPassword());
        String cp = new String(txtConfirmPass.getPassword());
        
        DataDAO dao = new DataDAO();

        // Validate dữ liệu
        if (name.isEmpty() || u.isEmpty() || p.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin!");
            return;
        }
        if (!p.equals(cp)) {
            JOptionPane.showMessageDialog(this, "Mật khẩu nhập lại không khớp!");
            return;
        }
        if (dao.kiemTraTonTai(u)) {
            JOptionPane.showMessageDialog(this, "Tài khoản này đã tồn tại!");
            return;
        }

        // Gọi DAO để lưu
        if (dao.themTaiKhoan(u, p, name)) {
            JOptionPane.showMessageDialog(this, "Đăng ký thành công! Hãy đăng nhập ngay.");
            dispose(); // Đóng form đăng ký
        } else {
            JOptionPane.showMessageDialog(this, "Đăng ký thất bại, vui lòng thử lại.");
        }
    }
}