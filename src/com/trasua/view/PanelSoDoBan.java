package com.trasua.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import com.trasua.model.TableManager;

public class PanelSoDoBan extends JPanel {
    
    private MainDashboard dashboard;
    private JPanel pnlGrid;

    public PanelSoDoBan(MainDashboard dashboard) {
        this.dashboard = dashboard; // Lưu tham chiếu
        setLayout(new BorderLayout());
        setBackground(new Color(240, 242, 245));

        // Header (Giữ nguyên)
        JPanel pnlHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        pnlHeader.setBackground(Color.WHITE);
        pnlHeader.add(new JLabel("Sơ đồ bàn"));
        pnlHeader.add(Box.createHorizontalStrut(30));
        pnlHeader.add(createLegendItem(new Color(51, 153, 255), "Bàn trống"));
        pnlHeader.add(createLegendItem(new Color(255, 102, 0), "Đang phục vụ"));
        add(pnlHeader, BorderLayout.NORTH);

        // Lưới bàn
        pnlGrid = new JPanel(new GridLayout(0, 5, 15, 15));
        pnlGrid.setBackground(new Color(240, 242, 245));
        pnlGrid.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Vẽ lần đầu
        refreshTableStatus();

        JScrollPane scroll = new JScrollPane(pnlGrid);
        scroll.setBorder(null);
        add(scroll, BorderLayout.CENTER);
    }

    // Hàm vẽ lại trạng thái bàn (được MainDashboard gọi)
    public void refreshTableStatus() {
        pnlGrid.removeAll();
        for (int i = 1; i <= 20; i++) {
            // Lấy trạng thái thực tế từ Manager
            int status = TableManager.getStatus(i); 
            pnlGrid.add(createTableCard(i, status));
        }
        pnlGrid.revalidate();
        pnlGrid.repaint();
    }

    private JPanel createTableCard(int soBan, int status) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(150, 120));
        
        Color bgColor;
        String statusText;
        
        if (status == 1) { // Đang phục vụ
            bgColor = new Color(255, 102, 0); // Cam
            statusText = "Đang phục vụ";
        } else { // Trống
            bgColor = new Color(51, 153, 255); // Xanh
            statusText = "Trống";
        }
        
        card.setBackground(bgColor);
        
        JLabel lblIcon = new JLabel("🍽️", JLabel.CENTER);
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 30));
        lblIcon.setForeground(Color.WHITE);
        lblIcon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblName = new JLabel("BÀN " + soBan);
        lblName.setFont(new Font("Arial", Font.BOLD, 18));
        lblName.setForeground(Color.WHITE);
        lblName.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel lblStatus = new JLabel(statusText, JLabel.CENTER);
        lblStatus.setOpaque(true);
        lblStatus.setBackground(Color.WHITE);
        lblStatus.setForeground(Color.BLACK);
        lblStatus.setBorder(new EmptyBorder(2, 8, 2, 8));
        lblStatus.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(Box.createVerticalGlue());
        card.add(lblIcon);
        card.add(lblName);
        card.add(Box.createVerticalStrut(5));
        card.add(lblStatus);
        card.add(Box.createVerticalGlue());
        
        // --- SỰ KIỆN CLICK VÀO BÀN ---
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // Gọi Dashboard mở trang Order cho bàn này
                dashboard.openOrderForTable(soBan);
            }
        });
        
        return card;
    }
    
    private JPanel createLegendItem(Color color, String text) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        p.setBackground(Color.WHITE);
        JPanel colorBox = new JPanel();
        colorBox.setPreferredSize(new Dimension(15, 15));
        colorBox.setBackground(color);
        p.add(colorBox);
        p.add(new JLabel(text));
        return p;
    }
}