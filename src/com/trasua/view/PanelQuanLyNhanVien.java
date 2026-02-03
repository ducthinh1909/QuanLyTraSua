package com.trasua.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import com.trasua.connect.DBConnect;

public class PanelQuanLyNhanVien extends JPanel {
    private JTable table;
    private DefaultTableModel model;

    public PanelQuanLyNhanVien() {
        setLayout(new BorderLayout());
        
        // Header
        JLabel lblTitle = new JLabel("QUẢN LÝ NHÂN SỰ", JLabel.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        add(lblTitle, BorderLayout.NORTH);

        // Bảng nhân viên
        String[] cols = {"Tài khoản", "Họ tên", "Chức vụ", "Mật khẩu"};
        model = new DefaultTableModel(cols, 0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Nút chức năng (Demo đơn giản)
        JPanel pnlBtn = new JPanel();
        JButton btnXoa = new JButton("Xóa Nhân Viên");
        btnXoa.addActionListener(e -> xoaNhanVien());
        pnlBtn.add(btnXoa);
        add(pnlBtn, BorderLayout.SOUTH);

        loadData();
    }

    private void loadData() {
        model.setRowCount(0);
        try {
            Connection conn = DBConnect.getConnection();
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM taikhoan");
            while(rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("username"),
                    rs.getString("fullname"),
                    rs.getString("role"),
                    "******" // Ẩn mật khẩu
                });
            }
            conn.close();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void xoaNhanVien() {
        int row = table.getSelectedRow();
        if(row == -1) return;
        String user = model.getValueAt(row, 0).toString();
        if(user.equals("admin")) {
            JOptionPane.showMessageDialog(this, "Không thể xóa Admin!");
            return;
        }
        
        try {
            Connection conn = DBConnect.getConnection();
            PreparedStatement ps = conn.prepareStatement("DELETE FROM taikhoan WHERE username=?");
            ps.setString(1, user);
            ps.executeUpdate();
            conn.close();
            loadData();
            JOptionPane.showMessageDialog(this, "Đã xóa!");
        } catch (Exception e) { e.printStackTrace(); }
    }
}