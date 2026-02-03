package com.trasua.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

import com.trasua.connect.DBConnect;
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
    private JLabel lblTableNum; 
    private JTextField txtSearch;
    
    private JButton btnAll, btnDrink, btnTopping;
    private String currentCategory = "Tất cả"; 
    
    private MainDashboard dashboard;
    private int currentTableId = 0;
    private double currentTotal = 0;
    private DecimalFormat df = new DecimalFormat("#,###");
    private ArrayList<MonUong> listAllMenu = new ArrayList<>(); 

    public PanelBanHangMoi(MainDashboard dashboard) {
        this.dashboard = dashboard;
        setLayout(new BorderLayout());
        
        JPanel pnlLeft = new JPanel(new BorderLayout());
        pnlLeft.setBackground(colBg);
        pnlLeft.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        JPanel pnlHeader = new JPanel(new BorderLayout(15, 15));
        pnlHeader.setBackground(colBg);
        
        txtSearch = new JTextField(" Tìm kiếm món...");
        txtSearch.setPreferredSize(new Dimension(0, 45));
        txtSearch.setBackground(colWhite);
        txtSearch.setFont(new Font("Arial", Font.PLAIN, 14));
        txtSearch.setBorder(new LineBorder(new Color(220,220,220), 1, true));
        
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) { performSearchAndFilter(); }
        });
        
        txtSearch.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if(txtSearch.getText().trim().equals("Tìm kiếm món...")) txtSearch.setText("");
            }
        });

        JPanel pnlFilters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlFilters.setBackground(colBg);
        btnAll = createFilterChip("Tất cả", null, true);
        btnDrink = createFilterChip("Đồ uống", null, false);
        btnTopping = createFilterChip("Topping", null, false);
        
        btnAll.addActionListener(e -> { currentCategory = "Tất cả"; performSearchAndFilter(); updateFilterButtonStyle(btnAll); });
        btnDrink.addActionListener(e -> { currentCategory = "Đồ uống"; performSearchAndFilter(); updateFilterButtonStyle(btnDrink); });
        btnTopping.addActionListener(e -> { currentCategory = "Topping"; performSearchAndFilter(); updateFilterButtonStyle(btnTopping); });

        pnlFilters.add(btnAll); pnlFilters.add(btnDrink); pnlFilters.add(btnTopping);
        pnlHeader.add(txtSearch, BorderLayout.NORTH);
        pnlHeader.add(pnlFilters, BorderLayout.CENTER);

        pnlGridProducts = new JPanel(new GridLayout(0, 4, 15, 15)); 
        pnlGridProducts.setBackground(colBg);
        loadDataToGrid(); 

        JScrollPane scrollGrid = new JScrollPane(pnlGridProducts);
        scrollGrid.setBorder(null);
        scrollGrid.getVerticalScrollBar().setUnitIncrement(16);
        pnlLeft.add(pnlHeader, BorderLayout.NORTH);
        pnlLeft.add(scrollGrid, BorderLayout.CENTER);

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
        pnlEmptyState = createEmptyState(); 
        
        String[] cols = {"Tên món", "SL", "Giá"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(tableModel);
        table.setRowHeight(35);
        table.setShowVerticalLines(false);
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        scrollCartTable = new JScrollPane(table);
        scrollCartTable.setBorder(null);
        scrollCartTable.getViewport().setBackground(colWhite);
        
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
        
        JPanel pnlBtn = new JPanel(new GridLayout(1, 4, 10, 0));
        pnlBtn.setBackground(colWhite);
        pnlBtn.setBorder(new EmptyBorder(15, 0, 0, 0));
        
        JButton btnHuyBan = new JButton("Hủy Bàn"); styleButton(btnHuyBan, new Color(220, 53, 69), colWhite);
        JButton btnKitchen = new JButton("Gửi Bếp"); styleButton(btnKitchen, colSuccess, colWhite);
        JButton btnCancel = new JButton("Hủy"); styleButton(btnCancel, new Color(245,245,245), colText);
        JButton btnPay = new JButton("Tính tiền"); styleButton(btnPay, colSecondary, colWhite);
        
        pnlBtn.add(btnHuyBan); pnlBtn.add(btnKitchen); pnlBtn.add(btnCancel); pnlBtn.add(btnPay);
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
        btnHuyBan.addActionListener(e -> xuLyHuyBan());
    }

    private void processPayment() {
        if(currentTotal == 0) { JOptionPane.showMessageDialog(this, "Giỏ hàng trống!"); return; }
        JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);
        DialogThanhToan dialog = new DialogThanhToan(parent, currentTotal);
        dialog.setVisible(true); 
        
        if (dialog.isConfirmPaid()) {
            if(new HoaDonDAO().luuHoaDon(currentTotal, tableModel)) {
                int choice = JOptionPane.showConfirmDialog(this, "Thành công! Bạn có muốn in hóa đơn?", "In hóa đơn", JOptionPane.YES_NO_OPTION);
                if (choice == JOptionPane.YES_OPTION) {
                    InHoaDon inHD = new InHoaDon(currentTableId, MainDashboard.currentUser, currentTotal, tableModel);
                    inHD.thucHienIn(); // Mở hộp thoại in
                    inHD.xuatRaFileAnh(); // Tự động lưu file ảnh vào thư mục hoadon/
                }
                if(currentTableId > 0) {
                    TableManager.setStatus(currentTableId, 0);
                    CurrentOrderManager.clearOrder(currentTableId);
                }
                clearCart();
                dashboard.switchPage("SoDoBan");
            }
        }
    }

    public void refreshMenu() { loadDataToGrid(); }

    private void loadDataToGrid() {
        MonUongDAO dao = new MonUongDAO();
        listAllMenu = dao.getListMenu(); 
        renderGrid(listAllMenu); 
    }

    private void renderGrid(ArrayList<MonUong> listToShow) {
        pnlGridProducts.removeAll();
        for(MonUong m : listToShow) pnlGridProducts.add(createProductCard(m));
        pnlGridProducts.revalidate();
        pnlGridProducts.repaint();
    }

    private void performSearchAndFilter() {
        String keyword = txtSearch.getText().toLowerCase().trim();
        if(keyword.equals("tìm kiếm món...")) keyword = "";
        ArrayList<MonUong> filteredList = new ArrayList<>();
        for (MonUong m : listAllMenu) {
            boolean matchType = currentCategory.equals("Tất cả") || (m.getLoaiMon() != null && m.getLoaiMon().equalsIgnoreCase(currentCategory));
            boolean matchKey = m.getTenMon().toLowerCase().contains(keyword);
            if (matchType && matchKey) filteredList.add(m);
        }
        renderGrid(filteredList);
    }

    private void updateFilterButtonStyle(JButton activeBtn) {
        JButton[] btns = {btnAll, btnDrink, btnTopping};
        for(JButton b : btns) {
            b.setBackground(colWhite); b.setForeground(colText);
            b.setBorder(new LineBorder(new Color(220,220,220), 1, true));
        }
        activeBtn.setBackground(colPrimary);
        activeBtn.setForeground(colWhite);
        activeBtn.setBorder(null);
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
                exist = true; break;
            }
        }
        if(!exist) tableModel.addRow(new Object[]{m.getTenMon(), 1, df.format(m.getDonGia())});
        updateTotal();
    }

    private void updateTotal() {
        double total = 0; int count = 0;
        for(int i=0; i<tableModel.getRowCount(); i++) {
            String ten = tableModel.getValueAt(i, 0).toString();
            int sl = Integer.parseInt(tableModel.getValueAt(i, 1).toString());
            count += sl;
            for(MonUong m : listAllMenu) if(m.getTenMon().equals(ten)) { total += sl * m.getDonGia(); break; }
        }
        currentTotal = total;
        lblTotalAmount.setText(df.format(total) + " đ");
        lblCountItem.setText(count + " món");
    }

    private void clearCart() {
        tableModel.setRowCount(0); updateTotal();
        CardLayout cl = (CardLayout) pnlCartContent.getLayout();
        cl.show(pnlCartContent, "EMPTY");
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
            if (m.getHinhAnh() != null && !m.getHinhAnh().isEmpty()) {
                ImageIcon icon = new ImageIcon("images/" + m.getHinhAnh());
                if(icon.getIconWidth() > 0) {
                    Image img = icon.getImage().getScaledInstance(140, 120, Image.SCALE_SMOOTH);
                    lblIcon.setIcon(new ImageIcon(img)); lblIcon.setText("");
                }
            }
        } catch (Exception e) {}
        JLabel lblPrice = new JLabel(df.format(m.getDonGia()) + "đ");
        lblPrice.setOpaque(true); lblPrice.setBackground(colPrimary); lblPrice.setForeground(colWhite);
        lblPrice.setFont(new Font("Arial", Font.BOLD, 12)); lblPrice.setBorder(new EmptyBorder(4, 8, 4, 8));
        JPanel pnlPriceWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlPriceWrap.setOpaque(false); pnlPriceWrap.add(lblPrice);
        pnlImg.add(pnlPriceWrap, BorderLayout.NORTH); pnlImg.add(lblIcon, BorderLayout.CENTER);
        JPanel pnlInfo = new JPanel(new BorderLayout());
        pnlInfo.setBackground(colWhite); pnlInfo.setBorder(new EmptyBorder(10, 10, 10, 10));
        JLabel lblName = new JLabel("<html><center>" + m.getTenMon() + "</center></html>", JLabel.CENTER);
        lblName.setFont(new Font("Arial", Font.BOLD, 13));
        JButton btnAdd = new JButton("+ Thêm"); styleButton(btnAdd, colPrimary, colWhite);
        btnAdd.addActionListener(e -> addToCart(m));
        pnlInfo.add(lblName, BorderLayout.CENTER); pnlInfo.add(btnAdd, BorderLayout.SOUTH);
        card.add(pnlImg, BorderLayout.NORTH); card.add(pnlInfo, BorderLayout.CENTER);
        card.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { card.setBorder(new LineBorder(colPrimary, 1, true)); }
            public void mouseExited(MouseEvent e) { card.setBorder(new LineBorder(new Color(230,230,230), 1, true)); }
        });
        return card;
    }

    private JPanel createEmptyState() {
        JPanel pnl = new JPanel(new GridBagLayout()); pnl.setBackground(colWhite);
        JPanel pnlCenterBox = new JPanel(); pnlCenterBox.setLayout(new BoxLayout(pnlCenterBox, BoxLayout.Y_AXIS));
        pnlCenterBox.setBackground(colWhite);
        JLabel lblIconCart = new JLabel("🛒", JLabel.CENTER); lblIconCart.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 80));
        lblIconCart.setForeground(new Color(220,220,220)); lblIconCart.setAlignmentX(Component.CENTER_ALIGNMENT); 
        JLabel lblMsg = new JLabel("Vui lòng chọn món"); lblMsg.setForeground(colGray); lblMsg.setFont(new Font("Arial", Font.PLAIN, 14));
        lblMsg.setAlignmentX(Component.CENTER_ALIGNMENT); 
        pnlCenterBox.add(lblIconCart); pnlCenterBox.add(Box.createVerticalStrut(10)); pnlCenterBox.add(lblMsg);
        pnl.add(pnlCenterBox); return pnl;
    }

    private JButton createFilterChip(String text, String iconPath, boolean active) {
        JButton btn = new JButton(text); btn.setFocusPainted(false); btn.setFont(new Font("Arial", Font.PLAIN, 12));
        btn.setPreferredSize(new Dimension(110, 35)); btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        if(active) { btn.setBackground(colPrimary); btn.setForeground(colWhite); btn.setBorderPainted(false); } 
        else { btn.setBackground(colWhite); btn.setForeground(colText); btn.setBorder(new LineBorder(new Color(220,220,220), 1, true)); }
        return btn;
    }

    private void styleButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg); btn.setForeground(fg); btn.setBorderPainted(false); btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR)); btn.setFont(new Font("Arial", Font.BOLD, 14));
    }

    public void setOrderTable(int tableId) {
        this.currentTableId = tableId; lblTableNum.setText("Bàn: " + tableId);
        tableModel.setRowCount(0);
        if (CurrentOrderManager.hasOrder(tableId)) {
            List<OrderItem> items = CurrentOrderManager.getOrder(tableId);
            for (OrderItem item : items) tableModel.addRow(new Object[]{item.getTenMon(), item.getSoLuong(), df.format(item.getThanhTien())});
            CardLayout cl = (CardLayout) pnlCartContent.getLayout(); cl.show(pnlCartContent, "LIST"); updateTotal();
        } else clearCart();
    }

    private void xuLyGuiBep() {
        if(currentTableId == 0) { JOptionPane.showMessageDialog(this, "Vui lòng chọn bàn!"); return; }
        if(tableModel.getRowCount() == 0) { JOptionPane.showMessageDialog(this, "Giỏ hàng trống!"); return; }
        List<OrderItem> items = new ArrayList<>();
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String ten = tableModel.getValueAt(i, 0).toString();
            int sl = Integer.parseInt(tableModel.getValueAt(i, 1).toString());
            double gia = 0;
            for(MonUong m : listAllMenu) if(m.getTenMon().equals(ten)) { gia = m.getDonGia(); break; }
            items.add(new OrderItem(ten, sl, gia));
        }
        CurrentOrderManager.saveOrder(currentTableId, items);
        TableManager.setStatus(currentTableId, 1);
        JOptionPane.showMessageDialog(this, "Đã gửi bếp thành công!");
        dashboard.switchPage("TrangChu");
    }

    private void xuLyHuyBan() {
        if (currentTableId == 0 || !CurrentOrderManager.hasOrder(currentTableId)) {
            JOptionPane.showMessageDialog(this, "Bàn này đang trống!"); return;
        }
        if (JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn hủy bàn " + currentTableId + "?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            luuLichSuHuy(currentTableId, "Khách đổi ý/Hủy");
            TableManager.setStatus(currentTableId, 0); CurrentOrderManager.clearOrder(currentTableId);
            clearCart(); dashboard.switchPage("SoDoBan");
        }
    }

    private void luuLichSuHuy(int ban, String lyDo) {
        try (Connection conn = DBConnect.getConnection()) {
            String sql = "INSERT INTO hoadon_huy_tam(so_ban, nguoi_huy, ly_do, tong_tien_huy) VALUES(?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, ban); ps.setString(2, MainDashboard.currentUser); ps.setString(3, lyDo); ps.setDouble(4, currentTotal);
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }
}