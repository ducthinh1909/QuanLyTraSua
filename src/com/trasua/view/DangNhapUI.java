package com.trasua.view;

import javax.swing.*;
import java.awt.*;
import com.trasua.dao.DataDAO;
import com.trasua.view.ModernComponents.*; // Import các component đẹp

public class DangNhapUI extends JFrame {

    private RoundedTextField txtUser;
    private RoundedPasswordField txtPass;
    private PurpleButton btnLogin;
    private JLabel lblRegister;

    public DangNhapUI() {
        setTitle("GOOD TEA - Đăng nhập");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // 1. NỀN GRADIENT TÍM
        GradientPanel mainPanel = new GradientPanel();
        mainPanel.setLayout(new GridBagLayout()); // Dùng GridBag để căn giữa Card
        setContentPane(mainPanel);

        // 2. CARD TRẮNG (Chứa form)
        WhiteRoundedPanel card = new WhiteRoundedPanel();
        card.setPreferredSize(new Dimension(450, 580));
        card.setLayout(null); // Dùng Absolute Layout trong Card để dễ chỉnh vị trí pixel

        // --- CÁC THÀNH PHẦN TRONG CARD ---

        // Logo Icon (Giả lập bằng ký tự nếu không có ảnh)
        JLabel lblIcon = new JLabel("☕", JLabel.CENTER);
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 50));
        lblIcon.setForeground(new Color(110, 60, 245));
        lblIcon.setBounds(0, 30, 450, 60);
        card.add(lblIcon);

        // Tên Quán
        JLabel lblBrand = new JLabel("GOOD TEA", JLabel.CENTER);
        lblBrand.setFont(new Font("Arial", Font.BOLD, 28));
        lblBrand.setForeground(Color.WHITE); // Trong hình chữ trắng nằm trên nền tím? 
        // À trong hình chữ GOOD TEA nằm trên nền tím, còn form nằm dưới.
        // Để đơn giản ta đưa hết vào Card hoặc chỉnh lại chút.
        // Theo hình mẫu: Logo GOOD TEA ở trên nền tím, Form ở dưới.
        
        // Sửa lại: Card chỉ chứa form "Đăng nhập"
        // Ta thêm Logo vào mainPanel trước
        
        // -- HEADER (LOGO + TEXT TRÊN NỀN TÍM) --
        // Do GridBagLayout khó chỉnh vị trí tự do, ta sẽ add vào Card luôn cho đẹp và gọn
        lblBrand.setForeground(new Color(50, 50, 50)); // Chữ đen trong card trắng
        lblBrand.setBounds(0, 80, 450, 40);
        card.add(lblBrand);

        JLabel lblSlogan = new JLabel("Hệ thống quản lý quán trà sữa", JLabel.CENTER);
        lblSlogan.setFont(new Font("Arial", Font.PLAIN, 14));
        lblSlogan.setForeground(Color.GRAY);
        lblSlogan.setBounds(0, 115, 450, 20);
        card.add(lblSlogan);

        // Tiêu đề Form
        JLabel lblTitle = new JLabel("Đăng nhập");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitle.setBounds(40, 160, 200, 30);
        card.add(lblTitle);

        // Username
        JLabel lblUser = new JLabel("Tài khoản / Email");
        lblUser.setFont(new Font("Arial", Font.BOLD, 12));
        lblUser.setForeground(new Color(100, 100, 100));
        lblUser.setBounds(40, 210, 200, 20);
        card.add(lblUser);

        txtUser = new RoundedTextField();
        txtUser.setBounds(40, 235, 370, 45);
        card.add(txtUser);

        // Password
        JLabel lblPass = new JLabel("Mật khẩu");
        lblPass.setFont(new Font("Arial", Font.BOLD, 12));
        lblPass.setForeground(new Color(100, 100, 100));
        lblPass.setBounds(40, 290, 200, 20);
        card.add(lblPass);

        txtPass = new RoundedPasswordField();
        txtPass.setBounds(40, 315, 370, 45);
        card.add(txtPass);

        // Checkbox & Forgot Password
        JCheckBox chkRemember = new JCheckBox("Ghi nhớ đăng nhập");
        chkRemember.setBackground(Color.WHITE);
        chkRemember.setFont(new Font("Arial", Font.PLAIN, 12));
        chkRemember.setBounds(35, 370, 150, 20);
        card.add(chkRemember);

        JLabel lblForgot = new JLabel("Quên mật khẩu?");
        lblForgot.setFont(new Font("Arial", Font.BOLD, 12));
        lblForgot.setForeground(new Color(110, 60, 245));
        lblForgot.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblForgot.setBounds(300, 370, 120, 20);
        card.add(lblForgot);

        // Button Đăng Nhập
        btnLogin = new PurpleButton("Đăng nhập");
        btnLogin.setBounds(40, 410, 370, 50);
        card.add(btnLogin);

        // Footer Link
        JLabel lblOr = new JLabel("-----------------  hoặc  -----------------", JLabel.CENTER);
        lblOr.setForeground(Color.LIGHT_GRAY);
        lblOr.setBounds(0, 470, 450, 20);
        card.add(lblOr);

        JPanel pnlReg = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pnlReg.setBackground(Color.WHITE);
        pnlReg.setBounds(0, 500, 450, 40);
        
        pnlReg.add(new JLabel("Chưa có tài khoản?"));
        lblRegister = new JLabel("Đăng ký ngay");
        lblRegister.setFont(new Font("Arial", Font.BOLD, 13));
        lblRegister.setForeground(new Color(110, 60, 245));
        lblRegister.setCursor(new Cursor(Cursor.HAND_CURSOR));
        pnlReg.add(lblRegister);
        
        card.add(pnlReg);

        // Add Card vào Main Panel (Tự động căn giữa)
        mainPanel.add(card);

        // --- SỰ KIỆN ---
        btnLogin.addActionListener(e -> xuLyDangNhap());
        
        lblRegister.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                new DangKyUI().setVisible(true); // Mở form đăng ký
            }
        });
        
        // Enter để login
        getRootPane().setDefaultButton(btnLogin);
    }

    private void xuLyDangNhap() {
        String u = txtUser.getText();
        String p = new String(txtPass.getPassword());
        
        DataDAO dao = new DataDAO();
        // Gọi hàm mới getUserRole
        String role = dao.getUserRole(u, p);
        
        if (role != null) {
            // Đăng nhập thành công -> Truyền User và Role sang Dashboard
            new MainDashboard(u, role).setVisible(true);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Sai tài khoản hoặc mật khẩu!");
        }
    }
}