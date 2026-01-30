package com.trasua.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

import com.trasua.dao.HoaDonDAO;
import com.trasua.dao.MonUongDAO;
import com.trasua.model.CurrentOrderManager;
import com.trasua.model.MonUong;
import com.trasua.model.OrderItem;
import com.trasua.model.TableManager;

public class PanelBanHangMoi extends JPanel {

    // --- MÀU SẮC CHUẨN FLAT DESIGN ---
    private Color colPrimary = new Color(45, 136, 255); // Xanh dương
    private Color colSecondary = new Color(255, 159, 67); // Cam
    private Color colSuccess = new Color(46, 204, 113);   // Xanh lá
    private Color colBg = new Color(242, 245, 248);     // Xám nhạt
    private Color colWhite = Color.WHITE;
    private Color colText = new Color(50, 50, 50);
    private Color colGray = new Color(150, 150, 150);

    // --- COMPONENTS ---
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
        
        // 1. LEFT SIDE (Danh sách sản phẩm)
        JPanel pnlLeft = new JPanel(new BorderLayout());
        pnlLeft.setBackground(colBg);
        pnlLeft.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        // 1.1 Header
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

        // 1.2 Grid Sản phẩm
        pnlGridProducts = new JPanel(new GridLayout(0, 4, 15, 15)); 
        pnlGridProducts.setBackground(colBg);
        loadDataToGrid();

        JScrollPane scrollGrid = new JScrollPane(pnlGridProducts);
        scrollGrid.setBorder(null);
        scrollGrid.setBackground(colBg);
        scrollGrid.getVerticalScrollBar().setUnitIncrement(16);
        
        pnlLeft.add(pnlHeader, BorderLayout.NORTH);
        pnlLeft.add(scrollGrid, BorderLayout.CENTER);

        // 2. RIGHT SIDE (Giỏ hàng)
        JPanel pnlRight = new JPanel(new BorderLayout());
        pnlRight.setPreferredSize(new Dimension(380, 0));
        pnlRight.setBackground(colWhite);
        pnlRight.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, new Color(230,230,230)));

        // 2.1 Header Giỏ hàng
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

        // 2.2 Content (Giỏ hàng)
        pnlCartContent = new JPanel(new CardLayout());
        pnlCartContent.setBackground(colWhite);
        
        // --- EMPTY STATE (Căn giữa tuyệt đối bằng GridBagLayout) ---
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
        // ----------------------------------------------------
        
        // Table List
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

        // 2.3 Footer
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
        
        // Button Panel
        JPanel pnlBtn = new JPanel(new GridLayout(1, 3, 10, 0));
        pnlBtn.setBackground(colWhite);
        pnlBtn.setBorder(new EmptyBorder(15, 0, 0, 0));
        
        JButton btnKitchen = new JButton("Gửi Bếp");
        styleButton(btnKitchen, colSuccess, colWhite);

        JButton btnCancel = new JButton("Hủy");
        styleButton(btnCancel, new Color(245,245,245), colText);
        
        JButton btnPay = new JButton("Tính tiền");
        styleButton(btnPay, colSecondary, colWhite);
        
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

        // --- EVENTS ---
        btnCancel.addActionListener(e -> clearCart());
        btnKitchen.addActionListener(e -> xuLyGuiBep());
        btnPay.addActionListener(e -> processPayment());
    }

    // --- CÁC HÀM XỬ LÝ LOGIC ---

    // Nhận số bàn từ Sơ đồ bàn hoặc Card trang chủ
    public void setOrderTable(int tableId) {
        this.currentTableId = tableId;
        lblTableNum.setText("Bàn: " + tableId);
        
        tableModel.setRowCount(0);
        
        // Nếu bàn đang có khách -> Load đơn cũ từ bộ nhớ
        if (CurrentOrderManager.hasOrder(tableId)) {
            List<OrderItem> items = CurrentOrderManager.getOrder(tableId);
            for (OrderItem item : items) {
                tableModel.addRow(new Object[]{
                    item.getTenMon(), 
                    item.getSoLuong(), 
                    df.format(item.getThanhTien())
                });
            }
            CardLayout cl = (CardLayout) pnlCartContent.getLayout();
            cl.show(pnlCartContent, "LIST");
            updateTotal();
        } else {
            clearCart();
        }
    }

    private void xuLyGuiBep() {
        if(currentTableId == 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn bàn từ sơ đồ!");
            return;
        }
        if(tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Giỏ hàng trống!");
            return;
        }

        List<OrderItem> items = new ArrayList<>();
        MonUongDAO dao = new MonUongDAO();
        ArrayList<MonUong> menuList = dao.getListMenu();

        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String ten = tableModel.getValueAt(i, 0).toString();
            int sl = Integer.parseInt(tableModel.getValueAt(i, 1).toString());
            double gia = 0;
            for(MonUong m : menuList) {
                if(m.getTenMon().equals(ten)) {
                    gia = m.getDonGia();
                    break;
                }
            }
            items.add(new OrderItem(ten, sl, gia));
        }

        CurrentOrderManager.saveOrder(currentTableId, items);
        
        JOptionPane.showMessageDialog(this, "Đã gửi bếp! Bàn " + currentTableId + " đang được phục vụ.");
        dashboard.switchPage("TrangChu");
    }

    private void processPayment() {
        if(currentTotal == 0) {
            JOptionPane.showMessageDialog(this, "Giỏ hàng đang trống!");
            return;
        }
        
        // --- GỌI DIALOG ---
        // Lấy cửa sổ cha để Dialog hiển thị đúng vị trí
        JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
        DialogThanhToan dialog = new DialogThanhToan(parentFrame, currentTotal);
        dialog.setVisible(true); // Hiển thị Dialog lên
        
        // --- CHỜ KẾT QUẢ ---
        if (dialog.isConfirmPaid()) { // Nếu bấm "Hoàn thành"
            
            // Lưu hóa đơn
            if(new HoaDonDAO().luuHoaDon(currentTotal, tableModel)) {
                JOptionPane.showMessageDialog(this, "Thanh toán thành công!");
                
                // Giải phóng bàn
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
    
    // Hàm làm mới Menu (được gọi khi chuyển tab)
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
    
    // --- TẠO CARD SẢN PHẨM ĐẸP (MỀM MẠI, NỀN KEM) ---
    private JPanel createProductCard(MonUong m) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(colWhite);
        card.setPreferredSize(new Dimension(160, 240)); 
        // Bo viền và đổ bóng nhẹ
        card.setBorder(new LineBorder(new Color(230, 230, 230), 1, true));

        // --- 1. PHẦN ẢNH (NỀN KEM) ---
        JPanel pnlImg = new JPanel(new BorderLayout());
        pnlImg.setBackground(new Color(255, 250, 235)); // Màu kem nhạt
        pnlImg.setPreferredSize(new Dimension(160, 140));
        pnlImg.setBorder(new EmptyBorder(10, 10, 10, 10)); // Padding cho ảnh thoáng

        JLabel lblIcon = new JLabel("🥤", JLabel.CENTER);
        
        // Load ảnh thông minh (giữ tỷ lệ)
        try {
            String imgName = m.getHinhAnh();
            if (imgName != null && !imgName.isEmpty()) {
                ImageIcon icon = new ImageIcon("images/" + imgName);
                if(icon.getIconWidth() > 0) {
                    // Tính tỷ lệ ảnh
                    int imgW = icon.getIconWidth();
                    int imgH = icon.getIconHeight();
                    int targetW = 120; 
                    int targetH = 100;
                    
                    double ratio = Math.min((double) targetW / imgW, (double) targetH / imgH);
                    int newW = (int) (imgW * ratio);
                    int newH = (int) (imgH * ratio);

                    Image img = icon.getImage().getScaledInstance(newW, newH, Image.SCALE_SMOOTH);
                    lblIcon.setIcon(new ImageIcon(img));
                    lblIcon.setText("");
                }
            }
        } catch (Exception e) {}
        
        if (lblIcon.getIcon() == null) {
             if(m.getTenMon().toLowerCase().contains("bánh")) lblIcon.setText("🍰");
             else if(m.getTenMon().toLowerCase().contains("cà phê")) lblIcon.setText("☕");
             lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 50));
             lblIcon.setForeground(new Color(200, 200, 200));
        }

        // Giá tiền (Góc trên phải)
        JLabel lblPrice = new JLabel(df.format(m.getDonGia()) + "đ");
        lblPrice.setOpaque(true);
        lblPrice.setBackground(colPrimary);
        lblPrice.setForeground(colWhite);
        lblPrice.setFont(new Font("Arial", Font.BOLD, 11));
        lblPrice.setBorder(new EmptyBorder(2, 6, 2, 6));
        
        JPanel pnlPriceWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        pnlPriceWrap.setOpaque(false);
        pnlPriceWrap.setBorder(new EmptyBorder(0, 0, 0, -10)); // Đẩy sát góc phải
        pnlPriceWrap.add(lblPrice);
        
        // Ghép vào khung ảnh
        pnlImg.add(pnlPriceWrap, BorderLayout.NORTH);
        pnlImg.add(lblIcon, BorderLayout.CENTER);

        // --- 2. PHẦN THÔNG TIN ---
        JPanel pnlInfo = new JPanel(new BorderLayout());
        pnlInfo.setBackground(colWhite);
        pnlInfo.setBorder(new EmptyBorder(5, 10, 10, 10));
        
        // Tên món (Xuống dòng nếu dài)
        JLabel lblName = new JLabel("<html><div style='text-align: center; width: 110px;'>" + m.getTenMon() + "</div></html>", JLabel.CENTER);
        lblName.setFont(new Font("Arial", Font.BOLD, 13));
        lblName.setForeground(colText);
        
        JButton btnAdd = new JButton("+ Thêm");
        styleButton(btnAdd, colPrimary, colWhite);
        btnAdd.setFont(new Font("Arial", Font.BOLD, 12));
        btnAdd.setPreferredSize(new Dimension(0, 32));
        
        pnlInfo.add(lblName, BorderLayout.CENTER);
        pnlInfo.add(btnAdd, BorderLayout.SOUTH);

        // Ghép 2 phần
        card.add(pnlImg, BorderLayout.NORTH);
        card.add(pnlInfo, BorderLayout.CENTER);
        
        btnAdd.addActionListener(e -> addToCart(m));
        
        // Hover Effect
        card.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { 
                card.setBorder(new LineBorder(colPrimary, 1, true)); 
                card.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }
            public void mouseExited(MouseEvent e) { 
                card.setBorder(new LineBorder(new Color(230, 230, 230), 1, true)); 
            }
        });
        return card;
    }

    // --- CÁC HÀM CỘNG DỒN GIỎ HÀNG ---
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