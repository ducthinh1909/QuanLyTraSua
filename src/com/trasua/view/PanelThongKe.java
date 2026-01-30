package com.trasua.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Calendar;
import com.trasua.connect.DBConnect;

public class PanelThongKe extends JPanel {

    private Color colMain = new Color(0, 123, 255); 
    private Color colBg = new Color(245, 248, 250); 
    private Color colHeader = new Color(235, 235, 235); 

    private JTable table;
    private DefaultTableModel model;
    private JLabel lblTongTien;
    
    // Components lọc
    private JComboBox<String> cboLoaiThongKe;
    private JPanel pnlInputDate; // Panel chứa ô nhập ngày
    private JPanel pnlInputMonth; // Panel chứa ô nhập tháng
    private JPanel pnlInputYear;  // Panel chứa ô nhập năm
    
    private JTextField txtNgay;
    private JSpinner spinThang, spinNam, spinNamOnly;
    private JButton btnThongKe;
    
    private DecimalFormat df = new DecimalFormat("#,###");
    private SimpleDateFormat sdfShow = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    private SimpleDateFormat sdfSQL = new SimpleDateFormat("yyyy-MM-dd");

    public PanelThongKe() {
        setLayout(new BorderLayout());
        setBackground(colBg);
        setBorder(new EmptyBorder(10, 10, 10, 10));

        // --- 1. HEADER ---
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(colBg);
        
        JLabel lblTitle = new JLabel("BÁO CÁO DOANH THU");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setForeground(new Color(50, 50, 50));
        lblTitle.setBorder(new EmptyBorder(0, 0, 10, 0));
        pnlHeader.add(lblTitle, BorderLayout.WEST);

        // --- 2. THANH CÔNG CỤ (FILTER BAR) ---
        JPanel pnlToolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        pnlToolbar.setBackground(Color.WHITE);
        pnlToolbar.setBorder(new LineBorder(Color.LIGHT_GRAY, 1, true));

        // Dropdown chọn loại thống kê
        pnlToolbar.add(new JLabel("Xem theo:"));
        String[] loaiTK = {"Hôm nay", "Theo Ngày", "Theo Tháng", "Theo Năm", "Tất cả"};
        cboLoaiThongKe = new JComboBox<>(loaiTK);
        cboLoaiThongKe.setPreferredSize(new Dimension(120, 32));
        cboLoaiThongKe.setBackground(Color.WHITE);
        pnlToolbar.add(cboLoaiThongKe);

        // -- CÁC PANEL NHẬP LIỆU (ẨN HIỆN ĐỘNG) --
        
        // 1. Nhập Ngày
        pnlInputDate = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        pnlInputDate.setBackground(Color.WHITE);
        txtNgay = new JTextField(10);
        txtNgay.setPreferredSize(new Dimension(100, 32));
        txtNgay.setText(new SimpleDateFormat("dd/MM/yyyy").format(new Date()));
        pnlInputDate.add(new JLabel("Ngày:"));
        pnlInputDate.add(txtNgay);
        pnlInputDate.setVisible(false); // Mặc định ẩn
        pnlToolbar.add(pnlInputDate);

        // 2. Nhập Tháng & Năm
        pnlInputMonth = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        pnlInputMonth.setBackground(Color.WHITE);
        SpinnerModel modelThang = new SpinnerNumberModel(1, 1, 12, 1);
        spinThang = new JSpinner(modelThang);
        spinThang.setPreferredSize(new Dimension(50, 32));
        
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        SpinnerModel modelNam = new SpinnerNumberModel(currentYear, 2000, 2100, 1);
        spinNam = new JSpinner(modelNam);
        spinNam.setPreferredSize(new Dimension(70, 32));
        // Loại bỏ dấu phẩy nghìn ở năm (2,026 -> 2026)
        JSpinner.NumberEditor editor = new JSpinner.NumberEditor(spinNam, "#");
        spinNam.setEditor(editor);

        pnlInputMonth.add(new JLabel("Tháng:"));
        pnlInputMonth.add(spinThang);
        pnlInputMonth.add(new JLabel("Năm:"));
        pnlInputMonth.add(spinNam);
        pnlInputMonth.setVisible(false);
        pnlToolbar.add(pnlInputMonth);

        // 3. Nhập Năm (Riêng)
        pnlInputYear = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        pnlInputYear.setBackground(Color.WHITE);
        SpinnerModel modelNamOnly = new SpinnerNumberModel(currentYear, 2000, 2100, 1);
        spinNamOnly = new JSpinner(modelNamOnly);
        spinNamOnly.setPreferredSize(new Dimension(80, 32));
        JSpinner.NumberEditor editor2 = new JSpinner.NumberEditor(spinNamOnly, "#");
        spinNamOnly.setEditor(editor2);
        
        pnlInputYear.add(new JLabel("Năm:"));
        pnlInputYear.add(spinNamOnly);
        pnlInputYear.setVisible(false);
        pnlToolbar.add(pnlInputYear);

        // Nút Xem
        btnThongKe = new JButton("Xem Báo Cáo");
        styleButton(btnThongKe, colMain);
        pnlToolbar.add(btnThongKe);

        // --- 3. BẢNG DỮ LIỆU ---
        String[] columns = {"Mã HĐ", "Người tạo", "Ngày tạo", "Tổng tiền", "Trạng thái"};
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        table.setRowHeight(35);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(230, 230, 230));
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        
        // Header
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Arial", Font.BOLD, 13));
        header.setBackground(colHeader);
        header.setPreferredSize(new Dimension(0, 40));

        // Align center & right
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(JLabel.RIGHT);
        
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);
        
        // Màu trạng thái
        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(JLabel.CENTER);
                setForeground(new Color(40, 167, 69)); // Xanh lá
                setFont(new Font("Arial", Font.BOLD, 12));
                return c;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(new LineBorder(Color.LIGHT_GRAY));

        // --- 4. FOOTER ---
        JPanel pnlBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 15));
        pnlBottom.setBackground(Color.WHITE);
        lblTongTien = new JLabel("Tổng doanh thu: 0 đ");
        lblTongTien.setFont(new Font("Arial", Font.BOLD, 20));
        lblTongTien.setForeground(new Color(220, 53, 69)); // Màu đỏ
        pnlBottom.add(lblTongTien);

        // GHÉP LAYOUT
        JPanel pnlTopContainer = new JPanel(new BorderLayout());
        pnlTopContainer.add(pnlHeader, BorderLayout.NORTH);
        pnlTopContainer.add(pnlToolbar, BorderLayout.CENTER);
        
        add(pnlTopContainer, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(pnlBottom, BorderLayout.SOUTH);

        // --- SỰ KIỆN ---
        
        // 1. Sự kiện đổi loại thống kê -> Ẩn/Hiện ô nhập
        cboLoaiThongKe.addActionListener(e -> updateInputVisibility());
        
        // 2. Sự kiện bấm nút Xem
        btnThongKe.addActionListener(e -> loadData());

        // 3. Load mặc định (Hôm nay)
        loadData();
    }

    // --- HÀM ẨN HIỆN Ô NHẬP ---
    private void updateInputVisibility() {
        String type = (String) cboLoaiThongKe.getSelectedItem();
        pnlInputDate.setVisible(false);
        pnlInputMonth.setVisible(false);
        pnlInputYear.setVisible(false);

        if (type.equals("Theo Ngày")) pnlInputDate.setVisible(true);
        else if (type.equals("Theo Tháng")) pnlInputMonth.setVisible(true);
        else if (type.equals("Theo Năm")) pnlInputYear.setVisible(true);
        
        // Vẽ lại giao diện (quan trọng để panel không bị lỗi hiển thị)
        revalidate(); 
        repaint();
    }

    // --- HÀM LOAD DỮ LIỆU THÔNG MINH ---
    private void loadData() {
        model.setRowCount(0);
        double totalRevenue = 0;
        String type = (String) cboLoaiThongKe.getSelectedItem();
        
        Connection conn = null;
        try {
            conn = DBConnect.getConnection();
            String sql = "SELECT * FROM hoadon WHERE 1=1 ";
            
            // Xây dựng câu lệnh SQL động
            if (type.equals("Hôm nay")) {
                sql += "AND DATE(ngay_tao) = CURDATE() ";
            } 
            else if (type.equals("Theo Ngày")) {
                // Chuyển dd/MM/yyyy -> yyyy-MM-dd cho SQL
                try {
                    Date date = new SimpleDateFormat("dd/MM/yyyy").parse(txtNgay.getText());
                    String dateStr = sdfSQL.format(date);
                    sql += "AND DATE(ngay_tao) = '" + dateStr + "' ";
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(this, "Ngày không hợp lệ (dd/MM/yyyy)!");
                    return;
                }
            } 
            else if (type.equals("Theo Tháng")) {
                int m = (int) spinThang.getValue();
                int y = (int) spinNam.getValue();
                sql += "AND MONTH(ngay_tao) = " + m + " AND YEAR(ngay_tao) = " + y + " ";
            } 
            else if (type.equals("Theo Năm")) {
                int y = (int) spinNamOnly.getValue();
                sql += "AND YEAR(ngay_tao) = " + y + " ";
            }
            
            sql += "ORDER BY id DESC";

            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                int id = rs.getInt("id");
                Timestamp time = rs.getTimestamp("ngay_tao");
                double tongTien = rs.getDouble("tong_tien");
                String nguoiTao = rs.getString("nguoi_tao");

                model.addRow(new Object[]{
                    "HD" + String.format("%05d", id),
                    nguoiTao,
                    sdfShow.format(time),
                    df.format(tongTien),
                    "Đã thu tiền"
                });
                
                totalRevenue += tongTien;
            }
            
            lblTongTien.setText("Tổng doanh thu: " + df.format(totalRevenue) + " đ");
            
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if(conn!=null) conn.close(); } catch(Exception e){}
        }
    }

    private void styleButton(JButton btn, Color bg) {
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setPreferredSize(new Dimension(120, 32));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
}