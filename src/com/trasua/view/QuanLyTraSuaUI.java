package com.trasua.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Vector;
import com.trasua.dao.DataDAO;
import com.trasua.model.MonUong;

public class QuanLyTraSuaUI extends JFrame {
    private JTable tableOrder;
    private DefaultTableModel tableModel;
    private JLabel lblTongTien;
    private double tongTien = 0;
    private DecimalFormat formatter = new DecimalFormat("###,###,###");
    private DataDAO dataDAO = new DataDAO(); // Gọi DAO để lấy dữ liệu

    public QuanLyTraSuaUI() {
        setTitle("Quản Lý Quán Trà Sữa (Phiên bản Database)");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- LOAD DANH SÁCH MÓN TỪ DATABASE ---
        ArrayList<MonUong> menuList = dataDAO.getListMenu();

        // PHẦN MENU (TRÁI)
        JPanel panelMenu = new JPanel();
        panelMenu.setLayout(new GridLayout(menuList.size(), 1, 5, 5));
        panelMenu.setBorder(BorderFactory.createTitledBorder("Menu (Load từ DB)"));
        panelMenu.setPreferredSize(new Dimension(250, 0));

        // Tạo nút bấm động từ List Database
        for (MonUong mon : menuList) {
            JButton btn = new JButton("<html><center>" + mon.getTenMon() + "<br>" + formatter.format(mon.getDonGia()) + "</center></html>");
            btn.addActionListener(e -> themMonVaoBang(mon));
            panelMenu.add(btn);
        }
        
        // Thêm thanh cuộn nếu menu quá dài
        JScrollPane scrollMenu = new JScrollPane(panelMenu);
        add(scrollMenu, BorderLayout.WEST);

        // PHẦN BẢNG (GIỮA)
        String[] columns = {"Tên Món", "SL", "Đơn Giá", "Thành Tiền"};
        tableModel = new DefaultTableModel(columns, 0);
        tableOrder = new JTable(tableModel);
        add(new JScrollPane(tableOrder), BorderLayout.CENTER);

        // PHẦN DƯỚI (TỔNG TIỀN & NÚT)
        JPanel panelBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        lblTongTien = new JLabel("Tổng: 0 VNĐ   ");
        lblTongTien.setFont(new Font("Arial", Font.BOLD, 18));
        lblTongTien.setForeground(Color.RED);
        
        JButton btnThanhToan = new JButton("THANH TOÁN");
        btnThanhToan.addActionListener(e -> thanhToan());
        
        panelBottom.add(lblTongTien);
        panelBottom.add(btnThanhToan);
        add(panelBottom, BorderLayout.SOUTH);
    }

    private void themMonVaoBang(MonUong mon) {
        String input = JOptionPane.showInputDialog(this, "Nhập số lượng " + mon.getTenMon());
        try {
            int sl = Integer.parseInt(input);
            if(sl > 0) {
                double thanhTien = sl * mon.getDonGia();
                tableModel.addRow(new Object[]{mon.getTenMon(), sl, formatter.format(mon.getDonGia()), formatter.format(thanhTien)});
                tongTien += thanhTien;
                lblTongTien.setText("Tổng: " + formatter.format(tongTien) + " VNĐ   ");
            }
        } catch (Exception e) {}
    }

    private void thanhToan() {
        if(tongTien > 0) {
            JOptionPane.showMessageDialog(this, "Đã thanh toán " + formatter.format(tongTien) + " VNĐ thành công!");
            tableModel.setRowCount(0);
            tongTien = 0;
            lblTongTien.setText("Tổng: 0 VNĐ   ");
        }
    }
}