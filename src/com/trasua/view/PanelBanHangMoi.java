package com.trasua.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection; // QUAN TRỌNG
import java.sql.PreparedStatement; // QUAN TRỌNG
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

import com.trasua.connect.DBConnect; // QUAN TRỌNG
import com.trasua.dao.HoaDonDAO;
import com.trasua.dao.MonUongDAO;
import com.trasua.model.CurrentOrderManager;
import com.trasua.model.MonUong;
import com.trasua.model.OrderItem;
import com.trasua.model.TableManager;

public class PanelBanHangMoi extends JPanel {

    private Color colPrimary = new Color(45, 136, 255);
    private Color colSecondary = new Color(255, 159, 67);
    private Color colSuccess = new Color(46, 204, 113);
    private Color colBg = new Color(242, 245, 248);
    private Color colWhite = Color.WHITE;
    private Color colText = new Color(50, 50, 50);
    private Color colGray = new Color(150, 150, 150);

    private JPanel pnlGridProducts;     
    private JPanel pnlCartContent;      
    private JPanel pnlEmptyState;       
    private JScrollPane scrollCartTable; 
    private DefaultTableModel tableModel;
    private JLabel lblTotalAmount;      
    private JLabel lblCountItem;        
    
    private MainDashboard dashboard;
    private int currentTableId = 0;
    private JLabel lblTableNum; 

    private double currentTotal = 0;
    private DecimalFormat df = new DecimalFormat("#,###");

    public PanelBanHangMoi(MainDashboard dashboard) {
        this.dashboard = dashboard;
        setLayout(new BorderLayout());
        
        // 1. LEFT SIDE
        JPanel pnlLeft = new JPanel(new BorderLayout());
        pnlLeft.setBackground(colBg);
        pnlLeft.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        JPanel pnlHeader = new JPanel(new BorderLayout(15, 15));
        pnlHeader.setBackground(colBg);
        JTextField txtSearch = new JTextField(" 🔍 Tìm kiếm món...");
        txtSearch.setPreferredSize(new Dimension(0, 45));
        txtSearch.setBackground(colWhite);
        txtSearch.setBorder(new LineBorder(new Color(220,220,220), 1, true));
        JPanel pnlFilters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlFilters.setBackground(colBg);
        pnlFilters.add(createFilterChip("⭐ Hay dùng", true));
        pnlFilters.add(createFilterChip("☕ Đồ uống", false));
        pnlFilters.add(createFilterChip("🍴 Món ăn", false));
        pnlHeader.add(txtSearch, BorderLayout.NORTH);
        pnlHeader.add(pnlFilters, BorderLayout.CENTER);

        pnlGridProducts = new JPanel(new GridLayout(0, 4, 15, 15)); 
        pnlGridProducts.setBackground(colBg);
        loadDataToGrid();
        JScrollPane scrollGrid = new JScrollPane(pnlGridProducts);
        scrollGrid.setBorder(null);
        scrollGrid.setBackground(colBg);
        scrollGrid.getVerticalScrollBar().setUnitIncrement(16);
        pnlLeft.add(pnlHeader, BorderLayout.NORTH);
        pnlLeft.add(scrollGrid, BorderLayout.CENTER);

        // 2. RIGHT SIDE
        JPanel pnlRight = new JPanel(new BorderLayout());
        pnlRight.setPreferredSize(new Dimension(380, 0));
        pnlRight.setBackground(colWhite);
        pnlRight.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, new Color(230,230,230)));
        JPanel pnlCartHeader = new JPanel(new BorderLayout());
        pnlCartHeader.setBackground(colWhite);
        pnlCartHeader.setBorder(new EmptyBorder(20, 20, 20, 20));
        JLabel lblTitle = new JLabel("🛒 Đơn hàng");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTableNum = new JLabel("Chưa chọn bàn");
        lblTableNum.setForeground(colGray);
        lblTableNum.setFont(new Font("Arial", Font.BOLD, 14));
        pnlCartHeader.add(lblTitle, BorderLayout.WEST);
        pnlCartHeader.add(lblTableNum, BorderLayout.EAST);

        pnlCartContent = new JPanel(new CardLayout());
        pnlCartContent.setBackground(colWhite);
        pnlEmptyState = new JPanel(new GridBagLayout()); 
        pnlEmptyState.setBackground(colWhite);
        JPanel pnlCenterBox = new JPanel();
        pnlCenterBox.setLayout(new BoxLayout(pnlCenterBox, BoxLayout.Y_AXIS));
        pnlCenterBox.setBackground(colWhite);
        JLabel lblIconCart = new JLabel("🛒", JLabel.CENTER);
        lblIconCart.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 80));
        lblIconCart.setForeground(new Color(220,220,220));
        lblIconCart.setAlignmentX(Component.CENTER_ALIGNMENT); 
        JLabel lblMsg = new JLabel("Vui lòng chọn món");
        lblMsg.setForeground(colGray);
        lblMsg.setFont(new Font("Arial", Font.PLAIN, 14));
        lblMsg.setAlignmentX(Component.CENTER_ALIGNMENT); 
        pnlCenterBox.add(lblIconCart);
        pnlCenterBox.add(Box.createVerticalStrut(10));
        pnlCenterBox.add(lblMsg);
        pnlEmptyState.add(pnlCenterBox);
        
        String[] cols = {"Tên món", "SL", "Giá"};
        tableModel = new DefaultTableModel(cols, 0);
        JTable table = new JTable(tableModel);
        table.setRowHeight(35);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(240,240,240));
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        scrollCartTable = new JScrollPane(table);
        scrollCartTable.getViewport().setBackground(colWhite);
        scrollCartTable.setBorder(null);
        pnlCartContent.add(pnlEmptyState, "EMPTY");
        pnlCartContent.add(scrollCartTable, "LIST");

        JPanel pnlFooter = new JPanel(new BorderLayout());
        pnlFooter.setBackground(colWhite);
        pnlFooter.setBorder(new EmptyBorder(15, 20, 15, 20));
        JPanel pnlInfo = new JPanel(new GridLayout(2, 2, 0, 5));
        pnlInfo.setBackground(colWhite);
        pnlInfo.add(new JLabel("Số lượng:"));
        lblCountItem = new JLabel("0 món", JLabel.RIGHT);
        pnlInfo.add(lblCountItem);
        pnlInfo.add(new JLabel("Tổng tiền:"));
        lblTotalAmount = new JLabel("0 đ", JLabel.RIGHT);
        lblTotalAmount.setFont(new Font("Arial", Font.BOLD, 18));
        lblTotalAmount.setForeground(colPrimary);
        pnlInfo.add(lblTotalAmount);
        
        // --- NÚT BẤM (4 Nút: Hủy Bàn, Gửi Bếp, Hủy Giỏ, Tính Tiền) ---
        JPanel pnlBtn = new JPanel(new GridLayout(1, 4, 10, 0));
        pnlBtn.setBackground(colWhite);
        pnlBtn.setBorder(new EmptyBorder(15, 0, 0, 0));
        
        JButton btnHuyBan = new JButton("Hủy Bàn");
        styleButton(btnHuyBan, new Color(220, 53, 69), colWhite);
        
        JButton btnKitchen = new JButton("Gửi Bếp");
        styleButton(btnKitchen, colSuccess, colWhite);

        JButton btnCancel = new JButton("Hủy");
        styleButton(btnCancel, new Color(245,245,245), colText);
        
        JButton btnPay = new JButton("Tính tiền");
        styleButton(btnPay, colSecondary, colWhite);
        
        pnlBtn.add(btnHuyBan);
        pnlBtn.add(btnKitchen);
        pnlBtn.add(btnCancel);
        pnlBtn.add(btnPay);

        pnlFooter.add(pnlInfo, BorderLayout.NORTH);
        pnlFooter.add(pnlBtn, BorderLayout.SOUTH);
        pnlRight.add(pnlCartHeader, BorderLayout.NORTH);
        pnlRight.add(pnlCartContent, BorderLayout.CENTER);
        pnlRight.add(pnlFooter, BorderLayout.SOUTH);
        add(pnlLeft, BorderLayout.CENTER);
        add(pnlRight, BorderLayout.EAST);

        btnCancel.addActionListener(e -> clearCart());
        btnKitchen.addActionListener(e -> xuLyGuiBep());
        btnPay.addActionListener(e -> processPayment());
        btnHuyBan.addActionListener(e -> xuLyHuyBan()); // Sự kiện nút mới
    }

    // --- LOGIC ---
    public void setOrderTable(int tableId) {
        this.currentTableId = tableId;
        lblTableNum.setText("Bàn: " + tableId);
        tableModel.setRowCount(0);
        if (CurrentOrderManager.hasOrder(tableId)) {
            List<OrderItem> items = CurrentOrderManager.getOrder(tableId);
            for (OrderItem item : items) {
                tableModel.addRow(new Object[]{item.getTenMon(), item.getSoLuong(), df.format(item.getThanhTien())});
            }
            CardLayout cl = (CardLayout) pnlCartContent.getLayout();
            cl.show(pnlCartContent, "LIST");
            updateTotal();
        } else {
            clearCart();
        }
    }

    private void xuLyGuiBep() {
        if(currentTableId == 0) { JOptionPane.showMessageDialog(this, "Vui lòng chọn bàn từ sơ đồ!"); return; }
        if(tableModel.getRowCount() == 0) { JOptionPane.showMessageDialog(this, "Giỏ hàng trống!"); return; }

        List<OrderItem> items = new ArrayList<>();
        MonUongDAO dao = new MonUongDAO();
        ArrayList<MonUong> menuList = dao.getListMenu();

        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String ten = tableModel.getValueAt(i, 0).toString();
            int sl = Integer.parseInt(tableModel.getValueAt(i, 1).toString());
            double gia = 0;
            for(MonUong m : menuList) { if(m.getTenMon().equals(ten)) { gia = m.getDonGia(); break; } }
            items.add(new OrderItem(ten, sl, gia));
        }
        CurrentOrderManager.saveOrder(currentTableId, items);
        JOptionPane.showMessageDialog(this, "Đã gửi bếp! Bàn " + currentTableId + " đang được phục vụ.");
        dashboard.switchPage("TrangChu");
    }

    // --- HÀM XỬ LÝ HỦY BÀN (MỚI) ---
    private void xuLyHuyBan() {
        if (currentTableId == 0) {
            JOptionPane.showMessageDialog(this, "Chưa chọn bàn!");
            return;
        }
        if (!CurrentOrderManager.hasOrder(currentTableId)) {
            JOptionPane.showMessageDialog(this, "Bàn này đang trống, không thể hủy!");
            return;
        }

        String[] lyDoOptions = {"Khách đổi ý bỏ về", "Khách đổi món", "Hết nguyên liệu", "Nhầm lẫn order", "Khác"};
        String lyDo = (String) JOptionPane.showInputDialog(
                this, 
                "Chọn lý do hủy bàn " + currentTableId + ":", 
                "Xác nhận hủy", 
                JOptionPane.WARNING_MESSAGE, 
                null, 
                lyDoOptions, 
                lyDoOptions[0]);

        if (lyDo != null) {
            luuLichSuHuy(currentTableId, lyDo);
            TableManager.setStatus(currentTableId, 0);
            CurrentOrderManager.clearOrder(currentTableId);
            clearCart();
            JOptionPane.showMessageDialog(this, "Đã hủy bàn thành công!");
            dashboard.switchPage("SoDoBan");
        }
    }

    private void luuLichSuHuy(int ban, String lyDo) {
        StringBuilder chitiet = new StringBuilder();
        List<OrderItem> items = CurrentOrderManager.getOrder(ban);
        for(OrderItem i : items) {
            chitiet.append(i.getTenMon()).append(" (x").append(i.getSoLuong()).append("), ");
        }
        
        Connection conn = null;
        try {
            conn = DBConnect.getConnection();
            String sql = "INSERT INTO hoadon_huy_tam(so_ban, nguoi_huy, ly_do, tong_tien_huy, chi_tiet_mon) VALUES(?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, ban);
            ps.setString(2, MainDashboard.currentUser);
            ps.setString(3, lyDo);
            ps.setDouble(4, currentTotal);
            ps.setString(5, chitiet.toString());
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
        finally { try { if(conn!=null) conn.close(); } catch(Exception e){} }
    }

    private void processPayment() {
        if(currentTotal == 0) { JOptionPane.showMessageDialog(this, "Giỏ hàng đang trống!"); return; }
        
        JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);
        DialogThanhToan dialog = new DialogThanhToan(parent, currentTotal);
        dialog.setVisible(true); 
        
        if (dialog.isConfirmPaid()) {
            if(new HoaDonDAO().luuHoaDon(currentTotal, tableModel)) {
                JOptionPane.showMessageDialog(this, "Thanh toán thành công!");
                if(currentTableId > 0) {
                    TableManager.setStatus(currentTableId, 0);
                    CurrentOrderManager.clearOrder(currentTableId);
                }
                clearCart();
                dashboard.switchPage("SoDoBan");
            } else {
                JOptionPane.showMessageDialog(this, "Lỗi hệ thống!");
            }
        }
    }
    
    public void refreshMenu() {
        pnlGridProducts.removeAll();
        loadDataToGrid();
        pnlGridProducts.revalidate();
        pnlGridProducts.repaint();
    }
    
    private void loadDataToGrid() {
        MonUongDAO dao = new MonUongDAO();
        ArrayList<MonUong> list = dao.getListMenu();
        for(MonUong m : list) pnlGridProducts.add(createProductCard(m));
    }
    
    private JPanel createProductCard(MonUong m) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(colWhite);
        card.setPreferredSize(new Dimension(160, 230));
        card.setBorder(new LineBorder(new Color(230,230,230), 1, true));
        JPanel pnlImg = new JPanel(new BorderLayout());
        pnlImg.setBackground(new Color(250,250,250));
        pnlImg.setPreferredSize(new Dimension(0, 130));
        JLabel lblIcon = new JLabel("🥤", JLabel.CENTER);
        try {
            String imgName = m.getHinhAnh();
            if (imgName != null && !imgName.isEmpty()) {
                ImageIcon icon = new ImageIcon("images/" + imgName);
                if(icon.getIconWidth() > 0) {
                    int imgW = icon.getIconWidth();
                    int imgH = icon.getIconHeight();
                    int targetW = 140; int targetH = 120;
                    double ratio = Math.min((double) targetW / imgW, (double) targetH / imgH);
                    Image img = icon.getImage().getScaledInstance((int)(imgW * ratio), (int)(imgH * ratio), Image.SCALE_SMOOTH);
                    lblIcon.setIcon(new ImageIcon(img));
                    lblIcon.setText("");
                }
            }
        } catch (Exception e) {}
        if (lblIcon.getIcon() == null) {
             if(m.getTenMon().contains("Bánh")) lblIcon.setText("🍰");
             else if(m.getTenMon().contains("Cà phê")) lblIcon.setText("☕");
             lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 60));
        }
        JLabel lblPrice = new JLabel(df.format(m.getDonGia()) + "đ");
        lblPrice.setOpaque(true);
        lblPrice.setBackground(colPrimary);
        lblPrice.setForeground(colWhite);
        lblPrice.setFont(new Font("Arial", Font.BOLD, 12));
        lblPrice.setBorder(new EmptyBorder(4, 8, 4, 8));
        JPanel pnlPriceWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlPriceWrap.setOpaque(false);
        pnlPriceWrap.add(lblPrice);
        pnlImg.add(pnlPriceWrap, BorderLayout.NORTH);
        pnlImg.add(lblIcon, BorderLayout.CENTER);
        JPanel pnlInfo = new JPanel(new BorderLayout());
        pnlInfo.setBackground(colWhite);
        pnlInfo.setBorder(new EmptyBorder(10, 10, 10, 10));
        JLabel lblName = new JLabel("<html><center>" + m.getTenMon() + "</center></html>", JLabel.CENTER);
        lblName.setFont(new Font("Arial", Font.BOLD, 13));
        JButton btnAdd = new JButton("+ Thêm");
        styleButton(btnAdd, colPrimary, colWhite);
        btnAdd.setFont(new Font("Arial", Font.BOLD, 12));
        btnAdd.setPreferredSize(new Dimension(0, 30));
        pnlInfo.add(lblName, BorderLayout.CENTER);
        pnlInfo.add(btnAdd, BorderLayout.SOUTH);
        card.add(pnlImg, BorderLayout.NORTH);
        card.add(pnlInfo, BorderLayout.CENTER);
        btnAdd.addActionListener(e -> addToCart(m));
        card.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { card.setBorder(new LineBorder(colPrimary, 1, true)); }
            public void mouseExited(MouseEvent e) { card.setBorder(new LineBorder(new Color(230,230,230), 1, true)); }
        });
        return card;
    }

    private void addToCart(MonUong m) {
        CardLayout cl = (CardLayout) pnlCartContent.getLayout();
        cl.show(pnlCartContent, "LIST");
        boolean exist = false;
        for(int i=0; i<tableModel.getRowCount(); i++) {
            if(tableModel.getValueAt(i, 0).equals(m.getTenMon())) {
                int sl = Integer.parseInt(tableModel.getValueAt(i, 1).toString()) + 1;
                tableModel.setValueAt(sl, i, 1);
                tableModel.setValueAt(df.format(sl * m.getDonGia()), i, 2);
                exist = true;
                break;
            }
        }
        if(!exist) { tableModel.addRow(new Object[]{m.getTenMon(), 1, df.format(m.getDonGia())}); }
        updateTotal();
    }
    
    private void updateTotal() {
        double total = 0;
        int count = 0;
        MonUongDAO dao = new MonUongDAO();
        ArrayList<MonUong> list = dao.getListMenu();
        for(int i=0; i<tableModel.getRowCount(); i++) {
            String ten = tableModel.getValueAt(i, 0).toString();
            int sl = Integer.parseInt(tableModel.getValueAt(i, 1).toString());
            count += sl;
            for(MonUong m : list) {
                if(m.getTenMon().equals(ten)) { total += sl * m.getDonGia(); break; }
            }
        }
        currentTotal = total;
        lblTotalAmount.setText(df.format(total) + " đ");
        lblCountItem.setText(count + " món");
    }

    private void clearCart() {
        tableModel.setRowCount(0);
        updateTotal();
        CardLayout cl = (CardLayout) pnlCartContent.getLayout();
        cl.show(pnlCartContent, "EMPTY");
    }

    private JButton createFilterChip(String text, boolean active) {
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font("Arial", Font.PLAIN, 12));
        if(active) { btn.setBackground(colPrimary); btn.setForeground(colWhite); } 
        else { btn.setBackground(colWhite); btn.setForeground(colText); btn.setBorder(new LineBorder(new Color(220,220,220), 1, true)); btn.setBorderPainted(true); }
        btn.setPreferredSize(new Dimension(100, 35));
        return btn;
    }

    private void styleButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFont(new Font("Arial", Font.BOLD, 14));
    }
}