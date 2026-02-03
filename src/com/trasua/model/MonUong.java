package com.trasua.model;

public class MonUong {
    private int id;
    private String tenMon;
    private double donGia;
    private String hinhAnh;
    private String loaiMon;

    // 1. Constructor không tham số (Dùng khi cần khởi tạo rỗng)
    public MonUong() {
    }

    // 2. Constructor đầy đủ các tham số (Dùng khi lấy dữ liệu từ Database)
    public MonUong(int id, String tenMon, double donGia, String hinhAnh, String loaiMon) {
        this.id = id;
        this.tenMon = tenMon;
        this.donGia = donGia;
        this.hinhAnh = hinhAnh;
        this.loaiMon = loaiMon;
    }

    // --- GETTERS & SETTERS ---

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTenMon() {
        return tenMon;
    }

    public void setTenMon(String tenMon) {
        this.tenMon = tenMon;
    }

    public double getDonGia() {
        return donGia;
    }

    public void setDonGia(double donGia) {
        this.donGia = donGia;
    }

    public String getHinhAnh() {
        return hinhAnh;
    }

    public void setHinhAnh(String hinhAnh) {
        this.hinhAnh = hinhAnh;
    }

    public String getLoaiMon() {
        return loaiMon;
    }

    public void setLoaiMon(String loaiMon) {
        this.loaiMon = loaiMon;
    }

    // Ghi đè phương thức toString để hiển thị tên món trong JComboBox nếu cần
    @Override
    public String toString() {
        return tenMon;
    }
}