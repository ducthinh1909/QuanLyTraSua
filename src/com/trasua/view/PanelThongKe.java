package com.trasua.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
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
    
    private JTable table;
    private DefaultTableModel model;
    private JLabel lblTongTien;
    
    private JComboBox<String> cboLoaiThongKe;
    private JPanel pnlInputDate, pnlInputMonth, pnlInputYear;  
    private JTextField txtNgay;
    private JSpinner spinThang, spinNam, spinNamOnly;
    private JButton btnThongKe, btnHuyDon, btnXemHuy;
    
    private DecimalFormat df = new DecimalFormat("#,###");
    private SimpleDateFormat sdfShow = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    private SimpleDateFormat sdfSQL = new SimpleDateFormat("yyyy-MM-dd");

    public PanelThongKe(String role) {
        setLayout(new BorderLayout());
        setBackground(colBg);
        setBorder(new EmptyBorder(10, 10, 10, 10));

        // --- HEADER ---
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(colBg);
        JLabel lblTitle = new JLabel("BÁO CÁO DOANH THU");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        pnlHeader.add(lblTitle, BorderLayout.WEST);

        // --- TOOLBAR ---
        JPanel pnlToolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        pnlToolbar.setBackground(Color.WHITE);
        pnlToolbar.setBorder(new LineBorder(Color.LIGHT_GRAY, 1, true));

        pnlToolbar.add(new JLabel("Xem theo:"));
        String[] loaiTK = {"Hôm nay", "Theo Ngày", "Theo Tháng", "Theo Năm"};
        cboLoaiThongKe = new JComboBox<>(loaiTK);
        cboLoaiThongKe.setPreferredSize(new Dimension(120, 32));
        cboLoaiThongKe.setBackground(Color.WHITE);
        pnlToolbar.add(cboLoaiThongKe);

        // -- INPUT PANELS --
        pnlInputDate = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        pnlInputDate.setBackground(Color.WHITE);
        txtNgay = new JTextField(10);
        txtNgay.setText(new SimpleDateFormat("dd/MM/yyyy").format(new Date()));
        pnlInputDate.add(new JLabel("Ngày:")); pnlInputDate.add(txtNgay);
        pnlInputDate.setVisible(false);
        pnlToolbar.add(pnlInputDate);

        pnlInputMonth = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        pnlInputMonth.setBackground(Color.WHITE);
        spinThang = new JSpinner(new SpinnerNumberModel(1, 1, 12, 1));
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        spinNam = new JSpinner(new SpinnerNumberModel(currentYear, 2000, 2100, 1));
        spinNam.setEditor(new JSpinner.NumberEditor(spinNam, "#"));
        pnlInputMonth.add(new JLabel("Tháng:")); pnlInputMonth.add(spinThang);
        pnlInputMonth.add(new JLabel("Năm:")); pnlInputMonth.add(spinNam);
        pnlInputMonth.setVisible(false);
        pnlToolbar.add(pnlInputMonth);

        pnlInputYear = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        pnlInputYear.setBackground(Color.WHITE);
        spinNamOnly = new JSpinner(new SpinnerNumberModel(currentYear, 2000, 2100, 1));
        spinNamOnly.setEditor(new JSpinner.NumberEditor(spinNamOnly, "#"));
        pnlInputYear.add(new JLabel("Năm:")); pnlInputYear.add(spinNamOnly);
        pnlInputYear.setVisible(false);
        pnlToolbar.add(pnlInputYear);

        // Nút Xem Báo Cáo
        btnThongKe = new JButton("Xem Báo Cáo");
        styleButton(btnThongKe, colMain);
        pnlToolbar.add(btnThongKe);
        
        // Nút Hủy Hóa Đơn (Hủy đơn đã thu tiền)
        btnHuyDon = new JButton("Hủy Hóa Đơn");
        styleButton(btnHuyDon, new Color(220, 53, 69)); // Đỏ
        pnlToolbar.add(btnHuyDon);

        // Nút Xem Đơn Đã Hủy (Hủy món/bàn chưa thanh toán)
        btnXemHuy = new JButton("Xem Đơn Hủy");
        styleButton(btnXemHuy, new Color(108, 117, 125)); // Xám
        pnlToolbar.add(btnXemHuy);

        // --- TABLE ---
        String[] columns = {"Mã HĐ", "Người tạo", "Ngày tạo", "Tổng tiền", "Trạng thái"};
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        table.setRowHeight(35);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(230,230,230));
        
        // Custom Renderer (Tô màu trạng thái)
        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if("Đã thu tiền".equals(value)) {
                    setForeground(new Color(40, 167, 69)); // Xanh lá
                    setFont(new Font("Arial", Font.PLAIN, 12));
                }
                else {
                    setForeground(Color.RED); // Đỏ (Đã Hủy)
                    setFont(new Font("Arial", Font.BOLD | Font.ITALIC, 12));
                }
                setHorizontalAlignment(JLabel.CENTER);
                return c;
            }
        });
        
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Color.WHITE);

        // --- FOOTER ---
        JPanel pnlBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlBottom.setBackground(Color.WHITE);
        lblTongTien = new JLabel("Tổng doanh thu: 0 đ");
        lblTongTien.setFont(new Font("Arial", Font.BOLD, 20));
        lblTongTien.setForeground(new Color(220, 53, 69));
        pnlBottom.add(lblTongTien);

        JPanel pnlTopContainer = new JPanel(new BorderLayout());
        pnlTopContainer.add(pnlHeader, BorderLayout.NORTH);
        pnlTopContainer.add(pnlToolbar, BorderLayout.CENTER);
        
        add(pnlTopContainer, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(pnlBottom, BorderLayout.SOUTH);

        // --- PHÂN QUYỀN VÀ SỰ KIỆN ---
        if (role.equalsIgnoreCase("user")) {
            // Nhân viên: Chỉ xem hôm nay, không được hủy, không được xem đơn hủy
            cboLoaiThongKe.setSelectedItem("Hôm nay");
            cboLoaiThongKe.setEnabled(false);
            btnThongKe.setEnabled(false);
            
            btnHuyDon.setVisible(false);
            btnXemHuy.setVisible(false); 
            
            pnlInputDate.setVisible(false);
            pnlInputMonth.setVisible(false);
            pnlInputYear.setVisible(false);
        } else {
            // Admin: Full quyền
            cboLoaiThongKe.addActionListener(e -> updateInputVisibility());
            btnThongKe.addActionListener(e -> loadData());
            btnHuyDon.addActionListener(e -> xuLyHuyDon());
            
            // Sự kiện xem đơn hủy món (chưa thanh toán)
            btnXemHuy.addActionListener(e -> {
                new DialogDonDaHuy((JFrame) SwingUtilities.getWindowAncestor(this)).setVisible(true);
            });
        }
        
        // Sự kiện Click đúp xem chi tiết hủy
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = table.getSelectedRow();
                    if(row == -1) return;
                    String trangThai = model.getValueAt(row, 4).toString();
                    if (trangThai.equals("Đã Hủy")) {
                        String maHD = model.getValueAt(row, 0).toString().replace("HD", "");
                        showLyDoHuy(Integer.parseInt(maHD));
                    }
                }
            }
        });

        loadData(); // Load lần đầu
    }

    private void updateInputVisibility() {
        String type = (String) cboLoaiThongKe.getSelectedItem();
        pnlInputDate.setVisible(false);
        pnlInputMonth.setVisible(false);
        pnlInputYear.setVisible(false);

        if (type.equals("Theo Ngày")) pnlInputDate.setVisible(true);
        else if (type.equals("Theo Tháng")) pnlInputMonth.setVisible(true);
        else if (type.equals("Theo Năm")) pnlInputYear.setVisible(true);
        revalidate(); repaint();
    }

    private void loadData() {
        model.setRowCount(0);
        double totalRevenue = 0;
        String type = (String) cboLoaiThongKe.getSelectedItem();
        
        Connection conn = null;
        try {
            conn = DBConnect.getConnection();
            String sql = "SELECT * FROM hoadon WHERE 1=1 ";
            
            if (type.equals("Hôm nay")) {
                sql += "AND DATE(ngay_tao) = CURDATE() ";
            } 
            else if (type.equals("Theo Ngày")) {
                try {
                    Date date = new SimpleDateFormat("dd/MM/yyyy").parse(txtNgay.getText());
                    String dateStr = sdfSQL.format(date);
                    sql += "AND DATE(ngay_tao) = '" + dateStr + "' ";
                } catch (Exception e) {}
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
                String trangThai = rs.getString("trang_thai");
                if(trangThai == null) trangThai = "Đã thu tiền";

                double tongTien = rs.getDouble("tong_tien");

                model.addRow(new Object[]{
                    "HD" + String.format("%05d", rs.getInt("id")),
                    rs.getString("nguoi_tao"),
                    sdfShow.format(rs.getTimestamp("ngay_tao")),
                    df.format(tongTien),
                    trangThai
                });
                
                if(trangThai.equals("Đã thu tiền")) {
                    totalRevenue += tongTien;
                }
            }
            lblTongTien.setText("Tổng doanh thu: " + df.format(totalRevenue) + " đ");
            
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if(conn!=null) conn.close(); } catch(Exception e){}
        }
    }
    
    // --- XỬ LÝ HỦY HÓA ĐƠN (Đã thanh toán) ---
    private void xuLyHuyDon() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn hóa đơn cần hủy!");
            return;
        }
        
        String trangThai = model.getValueAt(row, 4).toString(); 
        if (trangThai.equals("Đã Hủy")) {
            JOptionPane.showMessageDialog(this, "Hóa đơn này đã hủy rồi!");
            return;
        }

        String maHDStr = model.getValueAt(row, 0).toString().replace("HD", "");
        int maHD = Integer.parseInt(maHDStr);
        
        String lyDo = JOptionPane.showInputDialog(this, "Nhập lý do hủy hóa đơn " + maHDStr + ":");
        
        if (lyDo != null && !lyDo.trim().isEmpty()) {
            if (huyHoaDonSQL(maHD, lyDo)) {
                JOptionPane.showMessageDialog(this, "Đã hủy thành công!");
                loadData(); 
            }
        }
    }

    private boolean huyHoaDonSQL(int id, String lyDo) {
        Connection conn = null;
        try {
            conn = DBConnect.getConnection();
            String sql = "UPDATE hoadon SET trang_thai='Đã Hủy', ly_do_huy=?, nguoi_huy=? WHERE id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, lyDo);
            ps.setString(2, MainDashboard.currentUser); 
            ps.setInt(3, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            try { if(conn!=null) conn.close(); } catch(Exception e){}
        }
    }
    
    private void showLyDoHuy(int id) {
        try {
            Connection conn = DBConnect.getConnection();
            PreparedStatement ps = conn.prepareStatement("SELECT ly_do_huy, nguoi_huy FROM hoadon WHERE id=?");
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if(rs.next()) {
                JOptionPane.showMessageDialog(this, 
                    "Người hủy: " + rs.getString("nguoi_huy") + "\nLý do: " + rs.getString("ly_do_huy"),
                    "Chi tiết hủy đơn", JOptionPane.WARNING_MESSAGE);
            }
            conn.close();
        } catch (Exception e) {}
    }

    private void styleButton(JButton btn, Color bg) {
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
    
    public void refreshData() {
        if (!cboLoaiThongKe.isEnabled()) {
            cboLoaiThongKe.setSelectedItem("Hôm nay");
        }
        loadData(); 
    }
}