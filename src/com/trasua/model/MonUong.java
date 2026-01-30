package com.trasua.model;

public class MonUong {
    private int id;
    private String tenMon;
    private double donGia;
    private String hinhAnh; // MỚI THÊM

    // Cập nhật Constructor nhận thêm hinhAnh
    public MonUong(int id, String tenMon, double donGia, String hinhAnh) {
        this.id = id;
        this.tenMon = tenMon;
        this.donGia = donGia;
        this.hinhAnh = hinhAnh;
    }

    public int getId() { return id; }
    public String getTenMon() { return tenMon; }
    public double getDonGia() { return donGia; }
    public String getHinhAnh() { return hinhAnh; } // Getter mới
    
    @Override
    public String toString() { return tenMon; }
}