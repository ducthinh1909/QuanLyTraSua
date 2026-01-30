package com.trasua.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.DecimalFormat;
import java.util.ArrayList;

import com.trasua.dao.MonUongDAO;
import com.trasua.model.MonUong;

public class PanelQuanLyMon extends JPanel {

    // Màu sắc theo hình mẫu
    private Color colPrimary = new Color(85, 70, 255);   // Tím xanh
    private Color colBg = new Color(248, 249, 253);      // Nền xám nhạt
    private Color colWhite = Color.WHITE;
    private Color colEdit = new Color(60, 100, 255);     // Xanh nút Sửa
    private Color colDelete = new Color(255, 70, 80);    // Đỏ nút Xóa

    private JPanel pnlGrid;
    private JTextField txtSearch;
    private MonUongDAO dao = new MonUongDAO();
    private DecimalFormat df = new DecimalFormat("#,###");

    public PanelQuanLyMon() {
        setLayout(new BorderLayout());
        setBackground(colBg);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // --- 1. HEADER ---
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(colBg);
        pnlHeader.setBorder(new EmptyBorder(0, 0, 20, 0));

        JPanel pnlTitle = new JPanel(new GridLayout(2, 1));
        pnlTitle.setBackground(colBg);
        JLabel lblBigTitle = new JLabel("Quản lý Menu");
        lblBigTitle.setFont(new Font("Arial", Font.BOLD, 24));
        JLabel lblSubTitle = new JLabel("Quản lý sản phẩm, giá cả và hình ảnh");
        lblSubTitle.setForeground(Color.GRAY);
        pnlTitle.add(lblBigTitle);
        pnlTitle.add(lblSubTitle);

        JButton btnAdd = new JButton("+ Thêm sản phẩm");
        styleButton(btnAdd, colPrimary, colWhite);
        btnAdd.setPreferredSize(new Dimension(160, 45));
        btnAdd.addActionListener(e -> showProductDialog(null));

        pnlHeader.add(pnlTitle, BorderLayout.WEST);
        pnlHeader.add(btnAdd, BorderLayout.EAST);

        // --- 2. TOOLBAR ---
        JPanel pnlToolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlToolbar.setBackground(colBg);
        pnlToolbar.setBorder(new EmptyBorder(0, -10, 20, 0));

        txtSearch = new JTextField(" 🔍 Tìm kiếm sản phẩm...");
        txtSearch.setPreferredSize(new Dimension(300, 40));
        txtSearch.setBorder(new LineBorder(new Color(220, 220, 220), 1, true));
        
        pnlToolbar.add(txtSearch);
        pnlToolbar.add(createFilterBtn("Tất cả", true));
        pnlToolbar.add(createFilterBtn("TRÀ SỮA", false));
        pnlToolbar.add(createFilterBtn("TOPPING", false));
        pnlToolbar.add(createFilterBtn("CÀ PHÊ", false));

        // --- 3. GRID SẢN PHẨM ---
        pnlGrid = new JPanel(new GridLayout(0, 4, 20, 20)); 
        pnlGrid.setBackground(colBg);
        
        loadData();

        JScrollPane scroll = new JScrollPane(pnlGrid);
        scroll.setBorder(null);
        scroll.setBackground(colBg);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel pnlTop = new JPanel(new BorderLayout());
        pnlTop.add(pnlHeader, BorderLayout.NORTH);
        pnlTop.add(pnlToolbar, BorderLayout.CENTER);

        add(pnlTop, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    private void loadData() {
        pnlGrid.removeAll();
        ArrayList<MonUong> list = dao.getListMenu();
        for (MonUong m : list) {
            pnlGrid.add(createAdminCard(m));
        }
        pnlGrid.revalidate();
        pnlGrid.repaint();
    }

    // --- TẠO THẺ QUẢN LÝ (ĐÃ CĂN CHỈNH ĐẸP MẮT) ---
    private JPanel createAdminCard(MonUong m) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(colWhite);
        card.setPreferredSize(new Dimension(220, 310)); 
        card.setBorder(new LineBorder(new Color(235, 235, 235), 1, true));

        // 1. KHUNG ẢNH (NỬA TRÊN)
        JPanel pnlImgContainer = new JPanel(new BorderLayout());
        pnlImgContainer.setBackground(new Color(255, 250, 235)); 
        pnlImgContainer.setPreferredSize(new Dimension(0, 160));
        pnlImgContainer.setBorder(new EmptyBorder(15, 15, 15, 15)); // Padding

        JLabel lblImg = new JLabel();
        lblImg.setHorizontalAlignment(JLabel.CENTER);
        lblImg.setVerticalAlignment(JLabel.CENTER);
        
        try {
            if (m.getHinhAnh() != null && !m.getHinhAnh().isEmpty()) {
                ImageIcon icon = new ImageIcon("images/" + m.getHinhAnh());
                if (icon.getIconWidth() > 0) {
                    // Tính tỷ lệ ảnh
                    int imgW = icon.getIconWidth();
                    int imgH = icon.getIconHeight();
                    int targetW = 180; 
                    int targetH = 130;
                    
                    double ratio = Math.min((double) targetW / imgW, (double) targetH / imgH);
                    int newW = (int) (imgW * ratio);
                    int newH = (int) (imgH * ratio);

                    Image img = icon.getImage().getScaledInstance(newW, newH, Image.SCALE_SMOOTH);
                    lblImg.setIcon(new ImageIcon(img));
                }
            } else {
                lblImg.setText("📷"); 
                lblImg.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 60));
                lblImg.setForeground(new Color(220, 220, 220));
            }
        } catch (Exception e) {
            lblImg.setText("Err");
        }

        pnlImgContainer.add(lblImg, BorderLayout.CENTER);

        // 2. THÔNG TIN (GIỮA)
        JPanel pnlInfo = new JPanel(new GridLayout(3, 1, 0, 3)); 
        pnlInfo.setBackground(colWhite);
        pnlInfo.setBorder(new EmptyBorder(10, 15, 5, 15));

        JLabel lblTag = new JLabel(" TRÀ SỮA ", JLabel.LEFT);
        lblTag.setBackground(new Color(240, 242, 255));
        lblTag.setForeground(new Color(100, 100, 180));
        lblTag.setOpaque(true);
        lblTag.setFont(new Font("Arial", Font.BOLD, 9));
        JPanel pnlTagWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0,0));
        pnlTagWrap.setBackground(colWhite);
        pnlTagWrap.add(lblTag);

        String tenMonHienThi = m.getTenMon();
        if(tenMonHienThi.length() > 22) tenMonHienThi = tenMonHienThi.substring(0, 20) + "...";
        JLabel lblName = new JLabel(tenMonHienThi);
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblName.setForeground(new Color(50, 50, 50));
        
        JLabel lblPrice = new JLabel(df.format(m.getDonGia()) + "đ");
        lblPrice.setForeground(colPrimary);
        lblPrice.setFont(new Font("Segoe UI", Font.BOLD, 15));

        pnlInfo.add(pnlTagWrap);
        pnlInfo.add(lblName);
        pnlInfo.add(lblPrice);

        // 3. NÚT CHỨC NĂNG (DƯỚI CÙNG)
        JPanel pnlActions = new JPanel(new GridLayout(1, 2, 10, 0));
        pnlActions.setBackground(colWhite);
        pnlActions.setBorder(new EmptyBorder(5, 15, 15, 15));

        JButton btnEdit = new JButton("Sửa");
        styleOutlineButton(btnEdit, colEdit);
        
        JButton btnDel = new JButton("Xóa");
        styleOutlineButton(btnDel, colDelete);

        pnlActions.add(btnEdit);
        pnlActions.add(btnDel);

        btnDel.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Xóa món " + m.getTenMon() + "?") == 0) {
                dao.xoaMon(m.getId());
                loadData();
            }
        });

        btnEdit.addActionListener(e -> showProductDialog(m));

        card.add(pnlImgContainer, BorderLayout.NORTH);
        card.add(pnlInfo, BorderLayout.CENTER);
        card.add(pnlActions, BorderLayout.SOUTH);
        
        card.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                card.setBorder(new LineBorder(colPrimary, 1, true));
            }
            public void mouseExited(MouseEvent e) {
                card.setBorder(new LineBorder(new Color(235, 235, 235), 1, true));
            }
        });

        return card;
    }

    private void showProductDialog(MonUong mon) {
        JDialog d = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Thông tin sản phẩm", true);
        d.setSize(400, 450);
        d.setLocationRelativeTo(this);
        d.setLayout(null);
        d.getContentPane().setBackground(Color.WHITE);

        JLabel lblName = new JLabel("Tên món:");
        lblName.setBounds(30, 20, 100, 20);
        JTextField txtName = new JTextField(mon != null ? mon.getTenMon() : "");
        txtName.setBounds(30, 45, 320, 35);

        JLabel lblPrice = new JLabel("Giá bán:");
        lblPrice.setBounds(30, 90, 100, 20);
        JTextField txtPrice = new JTextField(mon != null ? String.valueOf((int)mon.getDonGia()) : "");
        txtPrice.setBounds(30, 115, 320, 35);

        JLabel lblImg = new JLabel("Hình ảnh:");
        lblImg.setBounds(30, 160, 100, 20);
        
        JLabel lblPreview = new JLabel("Chưa chọn ảnh", JLabel.CENTER);
        lblPreview.setBorder(new LineBorder(Color.LIGHT_GRAY));
        lblPreview.setBounds(30, 185, 120, 100);
        
        JButton btnUpload = new JButton("Chọn ảnh");
        btnUpload.setBounds(160, 185, 100, 35);
        final String[] selectedImgName = {mon != null ? mon.getHinhAnh() : ""}; 

        if(mon != null && !mon.getHinhAnh().isEmpty()) {
            ImageIcon icon = new ImageIcon("images/" + mon.getHinhAnh());
            lblPreview.setIcon(new ImageIcon(icon.getImage().getScaledInstance(120, 100, Image.SCALE_SMOOTH)));
            lblPreview.setText("");
        }

        btnUpload.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            if (fc.showOpenDialog(d) == JFileChooser.APPROVE_OPTION) {
                File file = fc.getSelectedFile();
                try {
                    File dest = new File("images/" + file.getName());
                    if(!new File("images").exists()) new File("images").mkdir();
                    Files.copy(file.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    selectedImgName[0] = file.getName();
                    ImageIcon icon = new ImageIcon(dest.getAbsolutePath());
                    lblPreview.setIcon(new ImageIcon(icon.getImage().getScaledInstance(120, 100, Image.SCALE_SMOOTH)));
                    lblPreview.setText("");
                } catch (Exception ex) { ex.printStackTrace(); }
            }
        });

        JButton btnSave = new JButton("Lưu sản phẩm");
        btnSave.setBackground(colPrimary);
        btnSave.setForeground(Color.WHITE);
        btnSave.setBounds(30, 320, 320, 40);

        btnSave.addActionListener(e -> {
            try {
                String ten = txtName.getText();
                double gia = Double.parseDouble(txtPrice.getText());
                
                if (mon == null) { 
                    dao.themMon(ten, gia, selectedImgName[0]);
                } else { 
                    dao.suaMon(mon.getId(), ten, gia, selectedImgName[0]);
                }
                loadData(); 
                d.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(d, "Lỗi nhập liệu!");
            }
        });

        d.add(lblName); d.add(txtName);
        d.add(lblPrice); d.add(txtPrice);
        d.add(lblImg); d.add(lblPreview); d.add(btnUpload);
        d.add(btnSave);
        d.setVisible(true);
    }

    private JButton createFilterBtn(String text, boolean active) {
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        if (active) {
            btn.setBackground(colPrimary);
            btn.setForeground(colWhite);
        } else {
            btn.setBackground(new Color(230, 230, 230));
            btn.setForeground(Color.BLACK);
        }
        return btn;
    }

    private void styleButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
    }

    private void styleOutlineButton(JButton btn, Color color) {
        btn.setBackground(colWhite);
        btn.setForeground(color);
        btn.setBorder(new LineBorder(color, 1, true));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
}