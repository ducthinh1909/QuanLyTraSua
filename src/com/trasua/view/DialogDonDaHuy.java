package com.trasua.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import com.trasua.connect.DBConnect;
import java.text.DecimalFormat;

public class DialogDonDaHuy extends JDialog {

    private JTable table;
    private DefaultTableModel model;
    private DecimalFormat df = new DecimalFormat("#,###");

    public DialogDonDaHuy(JFrame parent) {
        super(parent, "Danh sách đơn hàng đã hủy", true);
        setSize(900, 600);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        // Header
        JPanel pnlHeader = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlHeader.setBackground(new Color(220, 53, 69)); // Màu đỏ
        JLabel lblTitle = new JLabel("LỊCH SỬ HỦY ĐƠN (CHƯA THANH TOÁN)");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 16));
        lblTitle.setBorder(new EmptyBorder(10, 10, 10, 10));
        pnlHeader.add(lblTitle);
        add(pnlHeader, BorderLayout.NORTH);

        // Table
        String[] cols = {"ID", "Bàn", "Người hủy", "Thời gian", "Lý do", "Tổng tiền", "Chi tiết món"};
        model = new DefaultTableModel(cols, 0);
        table = new JTable(model);
        table.setRowHeight(30);
        
        // Căn giữa các cột
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);

        add(new JScrollPane(table), BorderLayout.CENTER);

        // Load Data
        loadData();
    }

    private void loadData() {
        Connection conn = null;
        try {
            conn = DBConnect.getConnection();
            String sql = "SELECT * FROM hoadon_huy_tam ORDER BY id DESC";
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    "Bàn " + rs.getInt("so_ban"),
                    rs.getString("nguoi_huy"),
                    rs.getString("ngay_huy"),
                    rs.getString("ly_do"),
                    df.format(rs.getDouble("tong_tien_huy")),
                    rs.getString("chi_tiet_mon")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if(conn!=null) conn.close(); } catch(Exception e){}
        }
    }
}