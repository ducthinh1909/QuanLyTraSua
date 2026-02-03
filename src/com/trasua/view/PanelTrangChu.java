package com.trasua.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder; // Đã thêm import này để fix lỗi LineBorder
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import com.trasua.model.CurrentOrderManager;
import com.trasua.model.TableManager;

public class PanelTrangChu extends JPanel {
    
    // --- MÀU SẮC CHUẨN ---
    private Color colPrimary = new Color(0, 85, 255);
    private Color colBg = new Color(240, 242, 245);
    private Color colWhite = Color.WHITE;
    private Color colText = new Color(33, 37, 41);
    private Color colGrayText = new Color(108, 117, 125);

    private MainDashboard mainDashboard;
    private JPanel pnlTabs; 
    private JPanel pnlCenterContent; 
    
    // --- CONSTRUCTOR NHẬN 2 THAM SỐ (FIX LỖI) ---
    public PanelTrangChu(MainDashboard dashboard, String username) {
        this.mainDashboard = dashboard; 
        setLayout(new BorderLayout());

        // --- 1. HEADER ---
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(colWhite);
        pnlHeader.setBorder(new EmptyBorder(10, 20, 10, 20));
        pnlHeader.setPreferredSize(new Dimension(0, 60));

        // Hiện lời chào User
        JLabel lblWelcome = new JLabel("Xin chào, " + username + "!");
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblWelcome.setForeground(colText);

        // Nút phải
        JPanel pnlRightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlRightHeader.setBackground(colWhite);
        
        RoundedButton btnOrder = new RoundedButton("+ ORDER", colPrimary, colWhite);
        btnOrder.setPreferredSize(new Dimension(100, 35));
        btnOrder.addActionListener(e -> chuyenSangBanHang());
        
        JButton btnMenu = createIconButton("☰");
        JButton btnGrid = createIconButton("▦");
        
        pnlRightHeader.add(btnOrder);
        pnlRightHeader.add(btnMenu);
        pnlRightHeader.add(btnGrid);

        pnlHeader.add(lblWelcome, BorderLayout.WEST); // Thay ô tìm kiếm bằng Lời chào
        pnlHeader.add(pnlRightHeader, BorderLayout.EAST);

        // --- 2. TABS ---
        pnlTabs = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        pnlTabs.setBackground(new Color(235, 238, 242));
        pnlTabs.setBorder(new EmptyBorder(5, 10, 5, 10));

        // --- 3. CENTER ---
        pnlCenterContent = new JPanel(new CardLayout());
        pnlCenterContent.setBackground(colBg);
        
        JPanel pnlEmpty = createEmptyStatePanel();
        
        JPanel pnlGrid = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 20));
        pnlGrid.setBackground(colBg);
        JScrollPane scrollGrid = new JScrollPane(pnlGrid);
        scrollGrid.setBorder(null);
        scrollGrid.getViewport().setBackground(colBg);
        
        pnlCenterContent.add(pnlEmpty, "EMPTY");
        pnlCenterContent.add(scrollGrid, "GRID");

        // --- 4. FOOTER ---
        JPanel pnlFooter = new JPanel(new BorderLayout());
        pnlFooter.setBackground(colWhite);
        pnlFooter.setBorder(new EmptyBorder(5, 15, 5, 15));
        pnlFooter.setPreferredSize(new Dimension(0, 30));
        
        JLabel lblStats = new JLabel("Tổng số Order: 0    Tổng số khách hàng: 0    Thêm Order: F2 hoặc ALT+T");
        lblStats.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblStats.setForeground(colGrayText);
        
        JLabel lblTime = new JLabel();
        Timer timer = new Timer(1000, e -> lblTime.setText(new SimpleDateFormat("HH:mm - dd/MM/yyyy").format(new Date())));
        timer.start();
        
        pnlFooter.add(lblStats, BorderLayout.WEST);
        pnlFooter.add(lblTime, BorderLayout.EAST);

        JPanel pnlTopContainer = new JPanel();
        pnlTopContainer.setLayout(new BoxLayout(pnlTopContainer, BoxLayout.Y_AXIS));
        pnlTopContainer.add(pnlHeader);
        pnlTopContainer.add(pnlTabs);
        
        add(pnlTopContainer, BorderLayout.NORTH);
        add(pnlCenterContent, BorderLayout.CENTER);
        add(pnlFooter, BorderLayout.SOUTH);
        
        updateStats(); 
    }

    // --- CUSTOM UI ---
    private JPanel createEmptyStatePanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(colWhite); 
        
        JLabel lblIcon = new JLabel("📄", JLabel.CENTER);
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 80)); 
        lblIcon.setForeground(new Color(200, 200, 200));
        lblIcon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblText1 = new JLabel("Nhà hàng chưa có order nào, vui lòng Thêm order để ghi món cho khách", JLabel.CENTER);
        lblText1.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblText1.setForeground(colGrayText);
        lblText1.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        RoundedButton btnBigOrder = new RoundedButton("+ Tạo Order Mới", colPrimary, colWhite);
        btnBigOrder.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnBigOrder.setMaximumSize(new Dimension(180, 40));
        btnBigOrder.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnBigOrder.addActionListener(e -> chuyenSangBanHang());

        p.add(Box.createVerticalGlue());
        p.add(lblIcon);
        p.add(Box.createVerticalStrut(15));
        p.add(lblText1);
        p.add(Box.createVerticalStrut(25));
        p.add(btnBigOrder);
        p.add(Box.createVerticalGlue());
        
        return p;
    }

    private JButton createTabButton(String text, String count, boolean isActive) {
        Color bg = isActive ? colPrimary : colWhite;
        Color fg = isActive ? colWhite : colText;
        String label = text + "  " + count;
        
        RoundedButton btn = new RoundedButton(label, bg, fg);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setPreferredSize(new Dimension(160, 35));
        
        if (!isActive) {
            btn.setBorderColor(new Color(220, 220, 220));
        }
        return btn;
    }

    public void updateStats() {
        int serving = TableManager.countServing();
        
        pnlTabs.removeAll();
        pnlTabs.add(createTabButton("Đang phục vụ", String.valueOf(serving), true)); 
        pnlTabs.add(createTabButton("Bàn trống", String.valueOf(20 - serving), false));
        pnlTabs.revalidate();
        pnlTabs.repaint();
        
        CardLayout cl = (CardLayout) pnlCenterContent.getLayout();
        if (serving == 0) {
            cl.show(pnlCenterContent, "EMPTY");
        } else {
            JPanel pnlGrid = (JPanel) ((JScrollPane)pnlCenterContent.getComponent(1)).getViewport().getView();
            pnlGrid.removeAll();
            
            List<Integer> activeTables = CurrentOrderManager.getActiveTableIds();
            for (int tableId : activeTables) {
                double total = CurrentOrderManager.getTotal(tableId);
                pnlGrid.add(createActiveTableCard(tableId, total));
            }
            cl.show(pnlCenterContent, "GRID");
        }
    }
    
    private JPanel createActiveTableCard(int tableId, double total) {
        JPanel card = new JPanel(new BorderLayout());
        card.setPreferredSize(new Dimension(220, 140));
        card.setBackground(colWhite);
        card.setBorder(new LineBorder(new Color(230,230,230), 1, true)); 
        
        JLabel lblName = new JLabel("BÀN " + tableId, JLabel.CENTER);
        lblName.setFont(new Font("Arial", Font.BOLD, 20));
        lblName.setForeground(new Color(255, 100, 0)); 
        lblName.setBorder(new EmptyBorder(15, 0, 0, 0));
        
        JLabel lblTotal = new JLabel(String.format("%,.0f đ", total), JLabel.CENTER);
        lblTotal.setFont(new Font("Arial", Font.BOLD, 18));
        lblTotal.setForeground(colPrimary);
        
        RoundedButton btnView = new RoundedButton("Xem / Thanh toán", new Color(245, 247, 250), colText);
        btnView.setPreferredSize(new Dimension(0, 35));
        btnView.addActionListener(e -> mainDashboard.openOrderForTable(tableId));
        
        card.add(lblName, BorderLayout.NORTH);
        card.add(lblTotal, BorderLayout.CENTER);
        
        JPanel pnlBtnWrap = new JPanel(new BorderLayout());
        pnlBtnWrap.setBackground(colWhite);
        pnlBtnWrap.setBorder(new EmptyBorder(0, 10, 10, 10));
        pnlBtnWrap.add(btnView);
        card.add(pnlBtnWrap, BorderLayout.SOUTH);
        
        return card;
    }

    private void chuyenSangBanHang() {
        if (mainDashboard != null) mainDashboard.switchPage("BanHang");
    }
    
    private JButton createIconButton(String icon) {
        JButton btn = new JButton(icon);
        btn.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 18));
        btn.setBackground(colWhite);
        btn.setBorder(new LineBorder(new Color(220, 220, 220), 1, true));
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(40, 35));
        return btn;
    }

    // --- CUSTOM COMPONENTS ---

    class RoundedButton extends JButton {
        private Color bgColor;
        private Color fgColor;
        private Color borderColor = null;

        public RoundedButton(String text, Color bg, Color fg) {
            super(text);
            this.bgColor = bg;
            this.fgColor = fg;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }
        
        public void setBorderColor(Color c) { this.borderColor = c; }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bgColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10); 
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
            }
            g2.setColor(fgColor);
            FontMetrics fm = g2.getFontMetrics();
            Rectangle stringBounds = fm.getStringBounds(getText(), g2).getBounds();
            int textX = (getWidth() - stringBounds.width) / 2;
            int textY = (getHeight() - stringBounds.height) / 2 + fm.getAscent();
            g2.setFont(getFont());
            g2.drawString(getText(), textX, textY);
            g2.dispose();
        }
    }

    class RoundedTextField extends JTextField {
        private int radius;
        public RoundedTextField(int radius) {
            this.radius = radius;
            setOpaque(false);
            setBorder(new EmptyBorder(5, 15, 5, 15)); 
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, radius, radius);
            super.paintComponent(g);
            g2.dispose();
        }
        @Override
        protected void paintBorder(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(220, 220, 220)); 
            g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, radius, radius);
            g2.dispose();
        }
    }
}