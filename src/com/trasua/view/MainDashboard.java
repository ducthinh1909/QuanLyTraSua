package com.trasua.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.FilteredImageSource;
import java.awt.image.ImageProducer;
import java.awt.image.RGBImageFilter;
import java.util.HashMap;
import java.util.Map;

public class MainDashboard extends JFrame {

    private JPanel mainContentPanel;
    private CardLayout cardLayout;
    private Map<String, JButton> sidebarButtons = new HashMap<>();
    
    // Các màn hình
    private PanelTrangChu pnlTrangChu;
    private PanelBanHangMoi pnlBanHang;
    private PanelSoDoBan pnlSoDoBan;
    private PanelThongKe pnlThongKe;
    
    private Color colorSidebar = new Color(30, 30, 80);
    private Color colorActive = new Color(50, 50, 120);
    
    public static String currentUser;
    public static String currentRole;

    public MainDashboard(String username, String role) {
        this.currentUser = username;
        this.currentRole = role;

        // 1. Cấu hình JFrame
        setTitle("HỆ THỐNG QUẢN LÝ TRÀ SỮA PRO - Xin chào: " + username);
        setSize(1300, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- 2. SIDEBAR (THANH ĐIỀU HƯỚNG BÊN TRÁI) ---
        JPanel pnlSidebar = new JPanel(new BorderLayout());
        pnlSidebar.setBackground(colorSidebar);
        pnlSidebar.setPreferredSize(new Dimension(100, 0)); // Tăng lên 100 để chữ SETTING thoải mái

        // Nhóm nút bên trên
        JPanel pnlTopNav = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 15));
        pnlTopNav.setBackground(colorSidebar);
        
        // Tạo các nút menu bằng hình ảnh
        pnlTopNav.add(createSidebarBtn("HOME", "nav_home.png", "TrangChu"));
        pnlTopNav.add(createSidebarBtn("POS", "nav_pos.png", "BanHang"));
        pnlTopNav.add(createSidebarBtn("TABLE", "nav_table.png", "SoDoBan"));
        pnlTopNav.add(createSidebarBtn("STATS", "nav_stats.png", "ThongKe")); 
        
        if (role.equalsIgnoreCase("admin")) {
            pnlTopNav.add(createSidebarBtn("MENU", "nav_menu.png", "QuanLyMenu"));
            pnlTopNav.add(createSidebarBtn("USER", "nav_user.png", "NhanSu"));
        }
        
        pnlSidebar.add(pnlTopNav, BorderLayout.CENTER);

        // Nút Cài đặt (Phía dưới cùng)
        JPanel pnlBottomNav = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
        pnlBottomNav.setBackground(colorSidebar);
        
        JButton btnSetting = new JButton("SETTING");
        setupButtonIcon(btnSetting, "nav_setting.png"); 
        styleSidebarBtn(btnSetting);
        btnSetting.addActionListener(e -> showSettingMenu(btnSetting));
        
        pnlBottomNav.add(btnSetting);
        pnlSidebar.add(pnlBottomNav, BorderLayout.SOUTH);
        
        add(pnlSidebar, BorderLayout.WEST);

        // --- 3. MAIN CONTENT ---
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);

        pnlTrangChu = new PanelTrangChu(this, username); 
        pnlBanHang = new PanelBanHangMoi(this);
        pnlSoDoBan = new PanelSoDoBan(this);
        pnlThongKe = new PanelThongKe(role);

        mainContentPanel.add(pnlTrangChu, "TrangChu");
        mainContentPanel.add(pnlBanHang, "BanHang");
        mainContentPanel.add(pnlSoDoBan, "SoDoBan");
        mainContentPanel.add(pnlThongKe, "ThongKe");
        
        if (role.equalsIgnoreCase("admin")) {
            mainContentPanel.add(new PanelQuanLyMon(), "QuanLyMenu");
            mainContentPanel.add(new PanelQuanLyNhanVien(), "NhanSu");
        }

        add(mainContentPanel, BorderLayout.CENTER);
        switchPage("TrangChu");
    }

    private void showSettingMenu(Component invoker) {
        JPopupMenu popup = new JPopupMenu();
        popup.setPreferredSize(new Dimension(200, 120));
        
        JLabel lblUser = new JLabel("  👤 " + currentUser + " (" + currentRole + ")");
        lblUser.setFont(new Font("Arial", Font.BOLD, 13));
        lblUser.setPreferredSize(new Dimension(200, 35));
        popup.add(lblUser);
        popup.add(new JSeparator());

        JMenuItem itemLogout = new JMenuItem("Đăng xuất");
        itemLogout.addActionListener(e -> logout());
        popup.add(itemLogout);

        popup.show(invoker, invoker.getWidth(), -80);
    }

    private void logout() {
        dispose();
        new DangNhapUI().setVisible(true);
    }
    
    public void switchPage(String pageKey) {
        cardLayout.show(mainContentPanel, pageKey);
        
        if (pageKey.equals("SoDoBan")) pnlSoDoBan.refreshTableStatus();
        else if (pageKey.equals("TrangChu")) pnlTrangChu.updateStats();
        else if (pageKey.equals("BanHang")) pnlBanHang.refreshMenu();
        else if (pageKey.equals("ThongKe")) pnlThongKe.refreshData();
        
        updateSidebarActive(pageKey);
    }

    public void openOrderForTable(int tableId) {
        switchPage("BanHang");
        pnlBanHang.setOrderTable(tableId);
    }

    // --- HÀM TẠO NÚT SIDEBAR VỚI ICON ẢNH ---
    private JButton createSidebarBtn(String name, String iconName, String pageKey) {
        JButton btn = new JButton(name);
        setupButtonIcon(btn, iconName); 
        styleSidebarBtn(btn);
        
        btn.addActionListener(e -> switchPage(pageKey));
        sidebarButtons.put(pageKey, btn);
        return btn;
    }
    
    // Hàm biến Icon thành màu trắng bằng filter
    private ImageIcon toWhiteIcon(Image source) {
        RGBImageFilter filter = new RGBImageFilter() {
            @Override
            public int filterRGB(int x, int y, int rgb) {
                // Giữ độ trong suốt (Alpha), đổi R, G, B thành 255 (Trắng)
                return (rgb & 0xFF000000) | 0x00FFFFFF;
            }
        };
        ImageProducer ip = new FilteredImageSource(source.getSource(), filter);
        return new ImageIcon(Toolkit.getDefaultToolkit().createImage(ip));
    }

    private void setupButtonIcon(JButton btn, String iconName) {
        try {
            ImageIcon icon = new ImageIcon("images/" + iconName);
            Image img = icon.getImage().getScaledInstance(28, 28, Image.SCALE_SMOOTH);
            // Chuyển sang màu trắng
            btn.setIcon(toWhiteIcon(img));
        } catch (Exception e) {
            System.err.println("Lỗi load icon: " + iconName);
        }
        
        btn.setVerticalTextPosition(SwingConstants.BOTTOM);
        btn.setHorizontalTextPosition(SwingConstants.CENTER);
        btn.setIconTextGap(8); 
    }
    
    private void styleSidebarBtn(JButton btn) {
        // Tăng chiều rộng lên 95 để không bị mất chữ "SETTING"
        btn.setPreferredSize(new Dimension(95, 80)); 
        btn.setFont(new Font("Arial", Font.BOLD, 10)); 
        btn.setForeground(new Color(220, 220, 220)); 
        btn.setBackground(colorSidebar);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void updateSidebarActive(String pageKey) {
        for (Map.Entry<String, JButton> entry : sidebarButtons.entrySet()) {
            JButton btn = entry.getValue();
            if (entry.getKey().equals(pageKey)) {
                btn.setBackground(colorActive);
                btn.setForeground(Color.WHITE);
                btn.setBorder(BorderFactory.createMatteBorder(0, 4, 0, 0, new Color(0, 153, 255)));
                btn.setBorderPainted(true);
            } else {
                btn.setBackground(colorSidebar);
                btn.setForeground(new Color(200, 200, 200));
                btn.setBorderPainted(false);
            }
        }
    }
}