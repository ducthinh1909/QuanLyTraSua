package com.trasua.view;

import javax.swing.*;
import java.awt.*;
import com.trasua.dao.DataDAO;
import com.trasua.view.ModernComponents.*;

public class DangKyUI extends JFrame {

    private RoundedTextField txtFullname, txtUser;
    private RoundedPasswordField txtPass, txtConfirm;
    private PurpleButton btnRegister;
    private JLabel lblLogin;

    public DangKyUI() {
        setTitle("GOOD TEA - Đăng ký");
        setSize(1000, 800); // Cao hơn xíu vì nhiều ô hơn
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        GradientPanel mainPanel = new GradientPanel();
        mainPanel.setLayout(new GridBagLayout());
        setContentPane(mainPanel);

        WhiteRoundedPanel card = new WhiteRoundedPanel();
        card.setPreferredSize(new Dimension(450, 700));
        card.setLayout(null);

        // Header
        JLabel lblTitle = new JLabel("Đăng ký tài khoản");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitle.setBounds(40, 30, 300, 30);
        card.add(lblTitle);

        int y = 80;
        
        // Họ tên
        card.add(createLabel("Họ và tên", y));
        txtFullname = new RoundedTextField();
        txtFullname.setBounds(40, y + 25, 370, 45);
        card.add(txtFullname);
        y += 85;

        // User
        card.add(createLabel("Tên đăng nhập", y));
        txtUser = new RoundedTextField();
        txtUser.setBounds(40, y + 25, 370, 45);
        card.add(txtUser);
        y += 85;

        // Pass
        card.add(createLabel("Mật khẩu", y));
        txtPass = new RoundedPasswordField();
        txtPass.setBounds(40, y + 25, 370, 45);
        card.add(txtPass);
        y += 85;

        // Confirm Pass
        card.add(createLabel("Nhập lại mật khẩu", y));
        txtConfirm = new RoundedPasswordField();
        txtConfirm.setBounds(40, y + 25, 370, 45);
        card.add(txtConfirm);
        y += 90;

        // Button
        btnRegister = new PurpleButton("Tạo tài khoản");
        btnRegister.setBounds(40, y, 370, 50);
        card.add(btnRegister);
        y += 70;

        // Footer
        JPanel pnlLogin = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pnlLogin.setBackground(Color.WHITE);
        pnlLogin.setBounds(0, y, 450, 40);
        
        pnlLogin.add(new JLabel("Đã có tài khoản?"));
        lblLogin = new JLabel("Đăng nhập ngay");
        lblLogin.setFont(new Font("Arial", Font.BOLD, 13));
        lblLogin.setForeground(new Color(110, 60, 245));
        lblLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        pnlLogin.add(lblLogin);
        
        card.add(pnlLogin);

        mainPanel.add(card);

        // Event
        btnRegister.addActionListener(e -> xuLyDangKy());
        lblLogin.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                dispose(); // Đóng form đăng ký để hiện lại form đăng nhập (nếu đang mở)
            }
        });
    }

    private JLabel createLabel(String text, int y) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Arial", Font.BOLD, 12));
        lbl.setForeground(new Color(100, 100, 100));
        lbl.setBounds(40, y, 200, 20);
        return lbl;
    }

    private void xuLyDangKy() {
        String name = txtFullname.getText();
        String u = txtUser.getText();
        String p = new String(txtPass.getPassword());
        String cp = new String(txtConfirm.getPassword());
        
        DataDAO dao = new DataDAO();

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

        if (dao.themTaiKhoan(u, p, name)) {
            JOptionPane.showMessageDialog(this, "Đăng ký thành công! Hãy đăng nhập ngay.");
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Đăng ký thất bại.");
        }
    }
}