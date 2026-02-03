package com.trasua.view;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.print.*;
import java.io.File;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.imageio.ImageIO;
import javax.swing.table.DefaultTableModel;

public class InHoaDon implements Printable {
    private DefaultTableModel model;
    private double tongTien;
    private int soBan;
    private String nhanVien;
    private DecimalFormat df = new DecimalFormat("#,###");

    public InHoaDon(int soBan, String nhanVien, double tongTien, DefaultTableModel model) {
        this.soBan = soBan;
        this.nhanVien = nhanVien;
        this.tongTien = tongTien;
        this.model = model;
    }

    // --- CHỨC NĂNG 1: GỬI LỆNH RA MÁY IN (HOẶC PDF) ---
    public void thucHienIn() {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setPrintable(this);
        // Hiển thị hộp thoại chọn máy in
        if (job.printDialog()) {
            try { 
                job.print(); 
            } catch (PrinterException e) { 
                e.printStackTrace(); 
            }
        }
    }

    // --- CHỨC NĂNG 2: XUẤT HÓA ĐƠN RA FILE ẢNH (.PNG) ---
    public void xuatRaFileAnh() {
        // Tính toán chiều cao linh hoạt dựa trên số lượng món ăn
        int width = 250;
        int height = 300 + (model.getRowCount() * 20); 

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = image.createGraphics();

        // Vẽ nền trắng
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, width, height);
        g2d.setColor(Color.BLACK);

        try {
            // Tận dụng hàm print đã viết để vẽ lên ảnh
            this.print(g2d, new PageFormat(), 0);

            // Tạo thư mục "hoadon" nếu chưa có
            File folder = new File("hoadon");
            if (!folder.exists()) folder.mkdir();

            // Đặt tên file theo thời gian để không bị trùng
            String fileName = "HD_" + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".png";
            File outputFile = new File("hoadon/" + fileName);
            
            ImageIO.write(image, "png", outputFile);
            System.out.println("Đã lưu hóa đơn tại: " + outputFile.getAbsolutePath());
            
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            g2d.dispose();
        }
    }

    @Override
    public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) throws PrinterException {
        if (pageIndex > 0) return NO_SUCH_PAGE;

        Graphics2D g2d = (Graphics2D) graphics;
        
        // Khử răng cưa để chữ in ra nét hơn
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        
        g2d.translate(pageFormat.getImageableX(), pageFormat.getImageableY());
        
        int y = 20;
        int x = 10;

        // 1. Tiêu đề cửa hàng
        g2d.setFont(new Font("Arial", Font.BOLD, 14));
        g2d.drawString("I'm Good Tea", x + 40, y); y += 20;
        g2d.setFont(new Font("Arial", Font.PLAIN, 9));
        g2d.drawString("Đ/C: 45,đường CMT8, Ninh Kiều, Cần Thơ", x + 15, y); y += 15;
        g2d.drawString("SĐT: 0819493275", x + 60, y); y += 25;

        g2d.setFont(new Font("Arial", Font.BOLD, 11));
        g2d.drawString("HÓA ĐƠN THANH TOÁN", x + 40, y); y += 20;
        
        // 2. Thông tin chung
        g2d.setFont(new Font("Arial", Font.PLAIN, 9));
        g2d.drawString("Bàn: " + (soBan == 0 ? "Mang về" : soBan), x, y);
        g2d.drawString("Ngày: " + new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date()), x + 100, y); y += 15;
        g2d.drawString("NV: " + nhanVien, x, y); y += 20;

        // 3. Header bảng
        g2d.drawLine(x, y, x + 210, y); y += 15;
        g2d.drawString("Tên món", x, y);
        g2d.drawString("SL", x + 130, y);
        g2d.drawString("Giá", x + 160, y); y += 5;
        g2d.drawLine(x, y, x + 210, y); y += 15;

        // 4. Danh sách món ăn
        for (int i = 0; i < model.getRowCount(); i++) {
            String ten = model.getValueAt(i, 0).toString();
            String sl = model.getValueAt(i, 1).toString();
            String gia = model.getValueAt(i, 2).toString();
            
            // Nếu tên quá dài thì cắt bớt
            if (ten.length() > 20) ten = ten.substring(0, 18) + "..";
            
            g2d.drawString(ten, x, y);
            g2d.drawString(sl, x + 135, y);
            g2d.drawString(gia, x + 160, y);
            y += 15;
        }

        // 5. Tổng kết
        y += 5;
        g2d.drawLine(x, y, x + 210, y); y += 20;
        g2d.setFont(new Font("Arial", Font.BOLD, 11));
        g2d.drawString("TỔNG CỘNG:", x, y);
        g2d.drawString(df.format(tongTien) + " đ", x + 140, y); y += 30;

        g2d.setFont(new Font("Arial", Font.ITALIC, 9));
        g2d.drawString("Cảm ơn Quý khách - Hẹn gặp lại!", x + 30, y);

        return PAGE_EXISTS;
    }
}