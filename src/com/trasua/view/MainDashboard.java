package com.trasua.view;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class MainDashboard extends JFrame {

    // Panel chính chứa nội dung (CardLayout)
    private JPanel mainContentPanel;
    private CardLayout cardLayout;
    
    // Lưu trữ các nút sidebar
    private Map<String, JButton> sidebarButtons = new HashMap<>();
    
    // Khai báo các màn hình con (Để gọi hàm update dữ liệu)
    private PanelTrangChu pnlTrangChu;
    private PanelBanHangMoi pnlBanHang;
    private PanelSoDoBan pnlSoDoBan;
    
    // Màu sắc
    private Color colorSidebar = new Color(30, 30, 80);
    private Color colorActive = new Color(50, 50, 120);

    public MainDashboard() {
        setTitle("HỆ THỐNG QUẢN LÝ TRÀ SỮA PRO");
        setSize(1300, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- 1. SIDEBAR ---
        JPanel pnlSidebar = new JPanel();
        pnlSidebar.setBackground(colorSidebar);
        pnlSidebar.setPreferredSize(new Dimension(80, 0));
        pnlSidebar.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 20));

        pnlSidebar.add(createSidebarBtn("HOME", "🏠", "TrangChu"));
        pnlSidebar.add(createSidebarBtn("POS", "📝", "BanHang"));
        pnlSidebar.add(createSidebarBtn("TABLE", "▦", "SoDoBan"));
        pnlSidebar.add(createSidebarBtn("STATS", "📊", "ThongKe"));
        pnlSidebar.add(createSidebarBtn("MENU", "☕", "QuanLyMenu"));
        
        add(pnlSidebar, BorderLayout.WEST);

        // --- 2. MAIN CONTENT ---
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);

        // Khởi tạo các panel con (Truyền 'this' vào để chúng giao tiếp được với Dashboard)
        pnlTrangChu = new PanelTrangChu(this);
        pnlBanHang = new PanelBanHangMoi(this);
        pnlSoDoBan = new PanelSoDoBan(this);

        // Thêm vào CardLayout
        mainContentPanel.add(pnlTrangChu, "TrangChu");
        mainContentPanel.add(pnlBanHang, "BanHang");
        mainContentPanel.add(pnlSoDoBan, "SoDoBan");
        mainContentPanel.add(new PanelThongKe(), "ThongKe");
        mainContentPanel.add(new PanelQuanLyMon(), "QuanLyMenu");

        add(mainContentPanel, BorderLayout.CENTER);
        
        // Mặc định hiển thị trang chủ
        switchPage("TrangChu");
    }

    // --- HÀM 1: CHUYỂN TRANG & UPDATE DỮ LIỆU ---
    public void switchPage(String pageKey) {
        // 1. Chuyển màn hình
        cardLayout.show(mainContentPanel, pageKey);
        
        // 2. Tự động làm mới dữ liệu khi chuyển tab
        if (pageKey.equals("SoDoBan")) {
            // Nếu vào sơ đồ bàn -> Vẽ lại màu sắc bàn
            pnlSoDoBan.refreshTableStatus();
        } 
        else if (pageKey.equals("TrangChu")) {
            // Nếu về trang chủ -> Cập nhật số liệu bàn đang phục vụ
            pnlTrangChu.updateStats();
        }
        else if (pageKey.equals("BanHang")) {
            // --- MỚI THÊM: Nếu vào POS -> Tải lại Menu mới nhất từ DB ---
            pnlBanHang.refreshMenu();
        }

        // 3. Highlight nút sidebar
        updateSidebarActive(pageKey);
    }

    // --- HÀM 2: MỞ TRANG ORDER CHO BÀN CỤ THỂ ---
    // Hàm này được gọi từ PanelSoDoBan
    public void openOrderForTable(int tableId) {
        // Chuyển sang màn hình bán hàng
        switchPage("BanHang");
        
        // Gán số bàn và reset giỏ hàng nếu cần
        pnlBanHang.setOrderTable(tableId);
    }

    // Helper: Tạo nút sidebar
    private JButton createSidebarBtn(String name, String icon, String pageKey) {
        JButton btn = new JButton("<html><center>" + icon + "<br><span style='font-size:8px'>" + name + "</span></center></html>");
        btn.setPreferredSize(new Dimension(70, 70));
        btn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        btn.setForeground(new Color(180, 190, 200));
        btn.setBackground(colorSidebar);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        btn.addActionListener(e -> switchPage(pageKey));
        sidebarButtons.put(pageKey, btn);
        return btn;
    }

    // Helper: Đổi màu nút sidebar
    private void updateSidebarActive(String pageKey) {
        for (Map.Entry<String, JButton> entry : sidebarButtons.entrySet()) {
            JButton btn = entry.getValue();
            if (entry.getKey().equals(pageKey)) {
                btn.setBackground(colorActive);
                btn.setForeground(Color.WHITE);
                btn.setBorder(BorderFactory.createMatteBorder(0, 4, 0, 0, new Color(0, 153, 255)));
            } else {
                btn.setBackground(colorSidebar);
                btn.setForeground(new Color(180, 190, 200));
                btn.setBorder(null);
            }
        }
    }
}