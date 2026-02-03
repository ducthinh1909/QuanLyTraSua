package com.trasua.dao;

import java.sql.*;
import java.util.ArrayList;
import com.trasua.connect.DBConnect;
import com.trasua.model.MonUong;

public class MonUongDAO {

    // 1. LẤY DANH SÁCH TẤT CẢ MÓN
    public ArrayList<MonUong> getListMenu() {
        ArrayList<MonUong> list = new ArrayList<>();
        Connection conn = null;
        try {
            conn = DBConnect.getConnection();
            // Lấy tất cả các cột bao gồm hinh_anh và loai_mon
            String sql = "SELECT * FROM menu"; 
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                // Gọi đúng Constructor 5 tham số của Model MonUong
                MonUong m = new MonUong(
                    rs.getInt("id"),
                    rs.getString("ten_mon"),
                    rs.getDouble("don_gia"),
                    rs.getString("hinh_anh"),
                    rs.getString("loai_mon")
                );
                list.add(m);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if(conn != null) conn.close(); } catch(Exception e){}
        }
        return list;
    }

    // 2. THÊM MÓN MỚI (Cập nhật thêm loaiMon)
    public boolean themMon(String ten, double gia, String hinhAnh, String loaiMon) {
        Connection conn = null;
        try {
            conn = DBConnect.getConnection();
            String sql = "INSERT INTO menu(ten_mon, don_gia, hinh_anh, loai_mon) VALUES(?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, ten);
            ps.setDouble(2, gia);
            ps.setString(3, hinhAnh);
            ps.setString(4, loaiMon); 
            return ps.executeUpdate() > 0;
        } catch (Exception e) { 
            e.printStackTrace(); 
            return false; 
        } finally { 
            try { if(conn != null) conn.close(); } catch(Exception e){} 
        }
    }

    // 3. SỬA MÓN (Cập nhật thêm loaiMon)
    public boolean suaMon(int id, String ten, double gia, String hinhAnh, String loaiMon) {
        Connection conn = null;
        try {
            conn = DBConnect.getConnection();
            String sql = "UPDATE menu SET ten_mon=?, don_gia=?, hinh_anh=?, loai_mon=? WHERE id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, ten);
            ps.setDouble(2, gia);
            ps.setString(3, hinhAnh);
            ps.setString(4, loaiMon);
            ps.setInt(5, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { 
            e.printStackTrace(); 
            return false; 
        } finally { 
            try { if(conn != null) conn.close(); } catch(Exception e){} 
        }
    }

    // 4. XÓA MÓN
    public boolean xoaMon(int id) {
        Connection conn = null;
        try {
            conn = DBConnect.getConnection();
            String sql = "DELETE FROM menu WHERE id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { 
            e.printStackTrace(); 
            return false; 
        } finally { 
            try { if(conn != null) conn.close(); } catch(Exception e){} 
        }
    }
}