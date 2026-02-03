package com.trasua.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import com.trasua.connect.DBConnect;

public class PanelLichSuHuy extends JDialog { // Dùng Dialog cho gọn

    public PanelLichSuHuy(JFrame parent) {
        super(parent, "Lịch sử hủy bàn (ADMIN ONLY)", true);
        setSize(800, 500);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        // Bảng
        String[] cols = {"ID", "Bàn", "Người hủy", "Thời gian", "Lý do", "Tổng tiền", "Chi tiết"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        JTable table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Load data
        try {
            Connection conn = DBConnect.getConnection();
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM hoadon_huy_tam ORDER BY id DESC");
            while(rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    "Bàn " + rs.getInt("so_ban"),
                    rs.getString("nguoi_huy"),
                    rs.getString("ngay_huy"),
                    rs.getString("ly_do"),
                    String.format("%,.0f", rs.getDouble("tong_tien_huy")),
                    rs.getString("chi_tiet_mon")
                });
            }
            conn.close();
        } catch(Exception e) { e.printStackTrace(); }
    }
}