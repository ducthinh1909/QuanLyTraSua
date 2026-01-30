package com.trasua.model;

public class OrderItem {
    private String tenMon;
    private int soLuong;
    private double donGia;

    public OrderItem(String tenMon, int soLuong, double donGia) {
        this.tenMon = tenMon;
        this.soLuong = soLuong;
        this.donGia = donGia;
    }

    public String getTenMon() { return tenMon; }
    public int getSoLuong() { return soLuong; }
    public double getDonGia() { return donGia; }
    public double getThanhTien() { return soLuong * donGia; }
}