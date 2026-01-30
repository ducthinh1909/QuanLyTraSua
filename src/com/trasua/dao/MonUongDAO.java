package com.trasua.dao;

import java.sql.*;
import java.util.ArrayList;
import com.trasua.connect.DBConnect;
import com.trasua.model.MonUong;

public class MonUongDAO {
    
    public ArrayList<MonUong> getListMenu() {
        ArrayList<MonUong> list = new ArrayList<>();
        Connection conn = null;
        try {
            conn = DBConnect.getConnection();
            if (conn == null) return list;

            String sql = "SELECT * FROM menu";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                // --- SỬA LỖI TẠI ĐÂY ---
                // Lấy thêm tên ảnh, nếu null thì để chuỗi rỗng
                String hinhAnh = "";
                try {
                    hinhAnh = rs.getString("hinh_anh");
                    if (hinhAnh == null) hinhAnh = "";
                } catch (Exception e) {
                    hinhAnh = "";
                }

                // Gọi Constructor 4 tham số
                list.add(new MonUong(
                    rs.getInt("id"), 
                    rs.getString("ten_mon"), 
                    rs.getDouble("don_gia"),
                    hinhAnh
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if(conn != null) conn.close(); } catch(Exception e){}
        }
        return list;
    }

    public boolean themMon(String ten, double gia, String hinhAnh) {
        Connection conn = null;
        try {
            conn = DBConnect.getConnection();
            String sql = "INSERT INTO menu(ten_mon, don_gia, hinh_anh) VALUES(?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, ten);
            ps.setDouble(2, gia);
            ps.setString(3, hinhAnh); // Lưu tên file ảnh
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; } 
        finally { try { if(conn != null) conn.close(); } catch(Exception e){} }
    }

    public boolean suaMon(int id, String ten, double gia, String hinhAnh) {
        Connection conn = null;
        try {
            conn = DBConnect.getConnection();
            String sql = "UPDATE menu SET ten_mon=?, don_gia=?, hinh_anh=? WHERE id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, ten);
            ps.setDouble(2, gia);
            ps.setString(3, hinhAnh);
            ps.setInt(4, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
        finally { try { if(conn != null) conn.close(); } catch(Exception e){} }
    }

    public boolean xoaMon(int id) {
        Connection conn = null;
        try {
            conn = DBConnect.getConnection();
            String sql = "DELETE FROM menu WHERE id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
        finally { try { if(conn != null) conn.close(); } catch(Exception e){} }
    }
}