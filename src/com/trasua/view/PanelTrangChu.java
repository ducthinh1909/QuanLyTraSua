package com.trasua.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import com.trasua.model.CurrentOrderManager;
import com.trasua.model.TableManager;

public class PanelTrangChu extends JPanel {
    
    private Color colorActive = new Color(0, 102, 255); 
    private Color colorBg = new Color(245, 247, 250);   
    private Color colorWhite = Color.WHITE;

    private MainDashboard mainDashboard;
    private JPanel pnlTabs; 
    private JPanel pnlCenterContent; // Chứa nội dung chính (Grid hoặc Empty)

    public PanelTrangChu(MainDashboard dashboard) {
        this.mainDashboard = dashboard; 
        setLayout(new BorderLayout());

        JPanel pnlMain = new JPanel(new BorderLayout());
        pnlMain.setBackground(colorBg);
        
        // A. HEADER & TABS
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(colorWhite);
        pnlHeader.setBorder(new EmptyBorder(10, 20, 10, 20));
        pnlHeader.add(new JLabel("Xin chào, Admin!"), BorderLayout.WEST);

        pnlTabs = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        pnlTabs.setBackground(new Color(235, 240, 245));
        
        JPanel pnlTopContainer = new JPanel();
        pnlTopContainer.setLayout(new BoxLayout(pnlTopContainer, BoxLayout.Y_AXIS));
        pnlTopContainer.add(pnlHeader);
        pnlTopContainer.add(pnlTabs);
        pnlMain.add(pnlTopContainer, BorderLayout.NORTH);

        // B. CENTER (Hiển thị Bàn đang phục vụ)
        pnlCenterContent = new JPanel(new CardLayout());
        pnlCenterContent.setBackground(colorBg);
        pnlCenterContent.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // 1. Màn hình trống
        JPanel pnlEmpty = createEmptyPanel();
        
        // 2. Màn hình lưới
        JPanel pnlGrid = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 20));
        pnlGrid.setBackground(colorBg);
        
        pnlCenterContent.add(pnlEmpty, "EMPTY");
        pnlCenterContent.add(pnlGrid, "GRID");
        
        // Add vào scrollpane để cuộn được nếu nhiều bàn
        JScrollPane scrollCenter = new JScrollPane(pnlCenterContent);
        scrollCenter.setBorder(null);
        pnlMain.add(scrollCenter, BorderLayout.CENTER);

        // Footer
        JPanel pnlFooter = new JPanel(new BorderLayout());
        pnlFooter.setBackground(colorWhite);
        JLabel lblTime = new JLabel();
        Timer timer = new Timer(1000, e -> lblTime.setText("  " + new SimpleDateFormat("HH:mm - dd/MM/yyyy").format(new Date())));
        timer.start();
        pnlFooter.add(lblTime, BorderLayout.WEST);
        pnlMain.add(pnlFooter, BorderLayout.SOUTH);

        add(pnlMain, BorderLayout.CENTER);
        
        updateStats(); // Load dữ liệu ban đầu
    }

    // --- LOGIC HIỂN THỊ BÀN ĐANG PHỤC VỤ ---
    public void updateStats() {
        int serving = TableManager.countServing();
        
        // 1. Cập nhật Tabs
        pnlTabs.removeAll();
        pnlTabs.add(createTabButton("Đang phục vụ", String.valueOf(serving), true));
        pnlTabs.add(createTabButton("Trống", String.valueOf(20 - serving), false));
        pnlTabs.revalidate();
        pnlTabs.repaint();
        
        // 2. Cập nhật Grid
        CardLayout cl = (CardLayout) pnlCenterContent.getLayout();
        
        if (serving == 0) {
            cl.show(pnlCenterContent, "EMPTY");
        } else {
            // Tìm panel GRID và xóa cũ đi, vẽ mới
            JPanel pnlGrid = (JPanel) pnlCenterContent.getComponent(1);
            pnlGrid.removeAll();
            
            // Lấy danh sách ID bàn đang có đơn
            List<Integer> activeTables = CurrentOrderManager.getActiveTableIds();
            
            for (int tableId : activeTables) {
                double total = CurrentOrderManager.getTotal(tableId);
                pnlGrid.add(createActiveTableCard(tableId, total));
            }
            
            cl.show(pnlCenterContent, "GRID");
        }
    }
    
    // Tạo thẻ bàn đang phục vụ
    private JPanel createActiveTableCard(int tableId, double total) {
        JPanel card = new JPanel(new BorderLayout());
        card.setPreferredSize(new Dimension(200, 120));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(new Color(230,230,230), 1));
        
        // Header card: Tên bàn
        JLabel lblName = new JLabel("BÀN " + tableId, JLabel.CENTER);
        lblName.setFont(new Font("Arial", Font.BOLD, 18));
        lblName.setForeground(new Color(255, 102, 0)); // Màu cam
        lblName.setBorder(new EmptyBorder(10, 0, 5, 0));
        
        // Body: Tổng tiền
        JLabel lblTotal = new JLabel(String.format("%,.0f đ", total), JLabel.CENTER);
        lblTotal.setFont(new Font("Arial", Font.BOLD, 16));
        lblTotal.setForeground(new Color(45, 136, 255));
        
        // Footer: Nút xem
        JButton btnView = new JButton("Xem / Thanh toán");
        btnView.setBackground(new Color(245, 247, 250));
        btnView.setFocusPainted(false);
        btnView.setBorderPainted(false);
        btnView.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // SỰ KIỆN: Bấm vào thì nhảy sang trang Order
        btnView.addActionListener(e -> mainDashboard.openOrderForTable(tableId));
        
        card.add(lblName, BorderLayout.NORTH);
        card.add(lblTotal, BorderLayout.CENTER);
        card.add(btnView, BorderLayout.SOUTH);
        
        return card;
    }

    private JPanel createEmptyPanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(colorBg);
        JLabel lblIcon = new JLabel("📄", JLabel.CENTER);
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 80)); 
        lblIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel lblText = new JLabel("Chưa có bàn nào đang phục vụ", JLabel.CENTER);
        lblText.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JButton btnNew = new JButton("+ Tạo Order Mới");
        btnNew.setBackground(colorActive);
        btnNew.setForeground(Color.WHITE);
        btnNew.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnNew.addActionListener(e -> mainDashboard.switchPage("SoDoBan")); // Dẫn về sơ đồ bàn
        
        p.add(Box.createVerticalGlue());
        p.add(lblIcon);
        p.add(lblText);
        p.add(Box.createVerticalStrut(20));
        p.add(btnNew);
        p.add(Box.createVerticalGlue());
        return p;
    }

    private JButton createTabButton(String text, String count, boolean isActive) {
        JButton btn = new JButton(text + "  " + count);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(8, 20, 8, 20));
        btn.setBackground(isActive ? colorActive : Color.WHITE);
        btn.setForeground(isActive ? Color.WHITE : Color.BLACK);
        return btn;
    }
}