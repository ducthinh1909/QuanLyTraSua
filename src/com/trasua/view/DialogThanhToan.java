package com.trasua.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder; // <--- ĐÃ THÊM DÒNG NÀY ĐỂ SỬA LỖI
import javax.swing.border.MatteBorder;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.text.DecimalFormat;

public class DialogThanhToan extends JDialog {

    private double tongTienHang;
    private double tienKhachDua = 0;
    private double tienThua = 0;
    private boolean isPaid = false; 

    private JTextField txtTienKhachDua;
    private JLabel lblTienThua;
    private JPanel pnlGoiY; 
    private DecimalFormat df = new DecimalFormat("#,###");

    private Color colBlue = new Color(0, 114, 188);
    private Color colGreen = new Color(0, 166, 81);

    public DialogThanhToan(JFrame parent, double tongTien) {
        super(parent, "Thu tiền", true); 
        this.tongTienHang = tongTien;
        
        setSize(900, 600);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        // --- 1. HEADER ---
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(colBlue);
        pnlHeader.setBorder(new EmptyBorder(15, 20, 15, 20));
        JLabel lblTitle = new JLabel("Thanh toán đơn hàng");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);
        pnlHeader.add(lblTitle, BorderLayout.WEST);
        add(pnlHeader, BorderLayout.NORTH);

        // --- 2. CENTER ---
        JPanel pnlCenter = new JPanel(new GridLayout(1, 2, 10, 0));
        pnlCenter.setBackground(Color.WHITE);
        
        // --- CỘT TRÁI ---
        JPanel pnlLeft = new JPanel(new BorderLayout());
        pnlLeft.setBackground(Color.WHITE);
        pnlLeft.setBorder(new EmptyBorder(10, 20, 10, 10));

        // Ô nhập tiền
        JPanel pnlInput = new JPanel(new BorderLayout());
        pnlInput.setBackground(Color.WHITE);
        // Dòng này trước đây bị lỗi do thiếu import LineBorder
        pnlInput.setBorder(new TitledBorder(new LineBorder(Color.GRAY), "Nhập số tiền khách đưa"));
        
        txtTienKhachDua = new JTextField("0");
        txtTienKhachDua.setFont(new Font("Arial", Font.BOLD, 28));
        txtTienKhachDua.setHorizontalAlignment(JTextField.RIGHT);
        txtTienKhachDua.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        txtTienKhachDua.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { calculate(); }
            public void removeUpdate(DocumentEvent e) { calculate(); }
            public void changedUpdate(DocumentEvent e) { calculate(); }
        });

        pnlInput.add(txtTienKhachDua, BorderLayout.CENTER);

        // Mệnh giá tiền
        JPanel pnlMenhGia = new JPanel(new GridLayout(3, 3, 5, 5));
        pnlMenhGia.setBackground(Color.WHITE);
        pnlMenhGia.setBorder(new TitledBorder("Mệnh giá"));
        
        int[] menhGia = {500000, 200000, 100000, 50000, 20000, 10000, 5000, 2000, 1000};
        for (int mg : menhGia) {
            JButton btn = new JButton(df.format(mg));
            btn.setFont(new Font("Arial", Font.BOLD, 14));
            btn.setBackground(new Color(245, 245, 245));
            btn.addActionListener(e -> {
                try {
                    double current = 0;
                    String text = txtTienKhachDua.getText().replace(",", "").replace(".", "").trim();
                    if(!text.isEmpty()) current = Double.parseDouble(text);
                    current += mg;
                    txtTienKhachDua.setText(df.format(current));
                } catch (Exception ex) {
                    txtTienKhachDua.setText(df.format(mg));
                }
            });
            pnlMenhGia.add(btn);
        }

        // Gợi ý tiền mặt
        pnlGoiY = new JPanel(new GridLayout(2, 3, 5, 5));
        pnlGoiY.setBackground(Color.WHITE);
        pnlGoiY.setBorder(new TitledBorder("Gợi ý tiền mặt"));
        updateSuggestionButtons();

        JPanel pnlLeftTop = new JPanel(new BorderLayout());
        pnlLeftTop.add(pnlInput, BorderLayout.NORTH);
        pnlLeftTop.add(pnlMenhGia, BorderLayout.CENTER);
        
        pnlLeft.add(pnlLeftTop, BorderLayout.CENTER);
        pnlLeft.add(pnlGoiY, BorderLayout.SOUTH);

        // --- CỘT PHẢI ---
        JPanel pnlRight = new JPanel();
        pnlRight.setLayout(new BoxLayout(pnlRight, BoxLayout.Y_AXIS));
        pnlRight.setBackground(new Color(240, 248, 255));
        pnlRight.setBorder(new EmptyBorder(20, 20, 20, 20));

        pnlRight.add(createSummaryRow("Số tiền phải thu:", df.format(tongTien), true));
        pnlRight.add(Box.createVerticalStrut(20));
        
        JPanel pnlMethod = new JPanel(new GridLayout(1, 2, 10, 0));
        pnlMethod.setBackground(null);
        JButton btnTienMat = new JButton("TIỀN MẶT");
        btnTienMat.setBackground(colGreen);
        btnTienMat.setForeground(Color.WHITE);
        JButton btnCK = new JButton("CHUYỂN KHOẢN");
        btnCK.setBackground(Color.WHITE);
        pnlMethod.add(btnTienMat);
        pnlMethod.add(btnCK);
        
        pnlRight.add(new JLabel("Hình thức thanh toán:"));
        pnlRight.add(Box.createVerticalStrut(5));
        pnlRight.add(pnlMethod);
        pnlRight.add(Box.createVerticalStrut(30));

        lblTienThua = new JLabel("0");
        lblTienThua.setFont(new Font("Arial", Font.BOLD, 36));
        lblTienThua.setForeground(Color.RED);
        
        JPanel pnlThua = new JPanel(new BorderLayout());
        pnlThua.setOpaque(false);
        JLabel lblLabelThua = new JLabel("Tiền trả lại khách:");
        lblLabelThua.setFont(new Font("Arial", Font.BOLD, 16));
        pnlThua.add(lblLabelThua, BorderLayout.WEST);
        pnlThua.add(lblTienThua, BorderLayout.EAST);
        
        pnlRight.add(pnlThua);
        pnlRight.add(Box.createVerticalGlue());

        pnlCenter.add(pnlLeft);
        pnlCenter.add(pnlRight);
        add(pnlCenter, BorderLayout.CENTER);

        // --- 3. FOOTER ---
        JPanel pnlFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        pnlFooter.setPreferredSize(new Dimension(0, 70));

        JButton btnHuy = new JButton("HỦY BỎ");
        btnHuy.setPreferredSize(new Dimension(120, 45));
        btnHuy.addActionListener(e -> dispose());

        JButton btnXacNhan = new JButton("HOÀN THÀNH");
        btnXacNhan.setBackground(colBlue);
        btnXacNhan.setForeground(Color.WHITE);
        btnXacNhan.setFont(new Font("Arial", Font.BOLD, 16));
        btnXacNhan.setPreferredSize(new Dimension(200, 45));
        
        btnXacNhan.addActionListener(e -> {
            if (tienThua >= 0) {
                isPaid = true;
                dispose(); 
            } else {
                JOptionPane.showMessageDialog(this, "Khách đưa thiếu tiền!");
            }
        });

        pnlFooter.add(btnHuy);
        pnlFooter.add(btnXacNhan);
        add(pnlFooter, BorderLayout.SOUTH);
    }

    private void calculate() {
        try {
            String text = txtTienKhachDua.getText().replace(",", "").replace(".", "").trim();
            if (text.isEmpty()) text = "0";
            tienKhachDua = Double.parseDouble(text);
            
            tienThua = tienKhachDua - tongTienHang;
            lblTienThua.setText(df.format(tienThua));
        } catch (Exception e) {
            lblTienThua.setText("Lỗi nhập");
        }
    }

    private void updateSuggestionButtons() {
        pnlGoiY.removeAll();
        double[] suggestions = {
            tongTienHang,
            Math.ceil(tongTienHang / 10000) * 10000,
            Math.ceil(tongTienHang / 50000) * 50000,
            Math.ceil(tongTienHang / 100000) * 100000,
            500000, 200000
        };

        for (double val : suggestions) {
            if (val >= tongTienHang) {
                JButton btn = new JButton(df.format(val));
                btn.setBackground(colGreen);
                btn.setForeground(Color.WHITE);
                btn.setFont(new Font("Arial", Font.BOLD, 14));
                btn.addActionListener(e -> {
                    txtTienKhachDua.setText(df.format(val));
                    calculate();
                });
                pnlGoiY.add(btn);
            }
        }
        while(pnlGoiY.getComponentCount() < 6) pnlGoiY.add(new JLabel(""));
    }

    private JPanel createSummaryRow(String title, String value, boolean isBold) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(new MatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Arial", Font.PLAIN, 16));
        
        JLabel lblValue = new JLabel(value);
        lblValue.setFont(new Font("Arial", isBold ? Font.BOLD : Font.PLAIN, 24));
        if (isBold) lblValue.setForeground(colBlue);
        
        p.add(lblTitle, BorderLayout.WEST);
        p.add(lblValue, BorderLayout.EAST);
        p.setPreferredSize(new Dimension(0, 50));
        return p;
    }

    public boolean isConfirmPaid() {
        return isPaid;
    }
}