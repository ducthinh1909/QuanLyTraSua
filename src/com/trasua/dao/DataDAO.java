package com.trasua.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import com.trasua.connect.DBConnect;
import com.trasua.model.MonUong;

public class DataDAO {

    // 1. Hàm kiểm tra đăng nhập (Trả về true/false)
    public boolean checkLogin(String user, String pass) {
        boolean isValid = false;
        Connection conn = null;
        try {
            System.out.println("--- Đang kiểm tra đăng nhập cho User: " + user + " ---");
            conn = DBConnect.getConnection();
            if (conn == null) {
                System.out.println("LỖI: Không thể kết nối đến CSDL! Hãy kiểm tra XAMPP.");
                return false;
            }
            String sql = "SELECT * FROM taikhoan WHERE username = ? AND password = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, user);
            ps.setString(2, pass);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                isValid = true;
                System.out.println("-> KẾT QUẢ: Đăng nhập thành công!");
            } else {
                System.out.println("-> KẾT QUẢ: Sai tài khoản hoặc mật khẩu.");
            }
        } catch (Exception e) {
            System.out.println("LỖI CODE: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try { if(conn != null) conn.close(); } catch(Exception e){}
        }
        return isValid;
    }

    // --- HÀM MỚI QUAN TRỌNG: LẤY CHỨC VỤ (PHÂN QUYỀN) ---
    public String getUserRole(String user, String pass) {
        String role = null;
        Connection conn = null;
        try {
            conn = DBConnect.getConnection();
            String sql = "SELECT role FROM taikhoan WHERE username = ? AND password = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, user);
            ps.setString(2, pass);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                role = rs.getString("role"); // Lấy giá trị 'admin' hoặc 'user'
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if(conn != null) conn.close(); } catch(Exception e){}
        }
        return role;
    }
    // -----------------------------------------------------

    // 2. Hàm lấy Menu (Đã update lấy thêm ảnh)
    public ArrayList<MonUong> getListMenu() {
        ArrayList<MonUong> list = new ArrayList<>();
        Connection conn = null;
        try {
            conn = DBConnect.getConnection();
            if(conn == null) return list;

            String sql = "SELECT * FROM menu";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                // Xử lý lấy ảnh (nếu null thì rỗng)
                String img = "";
                try { img = rs.getString("hinh_anh"); } catch(Exception ex) {}
                if(img == null) img = "";

                list.add(new MonUong(
                    rs.getInt("id"), 
                    rs.getString("ten_mon"), 
                    rs.getDouble("don_gia"),
                    img
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if(conn != null) conn.close(); } catch(Exception e){}
        }
        return list;
    }

    // 3. Kiểm tra tài khoản tồn tại
    public boolean kiemTraTonTai(String user) {
        boolean exist = false;
        Connection conn = null;
        try {
            conn = DBConnect.getConnection();
            String sql = "SELECT * FROM taikhoan WHERE username = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, user);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                exist = true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if(conn != null) conn.close(); } catch(Exception e){}
        }
        return exist;
    }

    // 4. Thêm tài khoản mới
    public boolean themTaiKhoan(String user, String pass, String fullname) {
        Connection conn = null;
        try {
            conn = DBConnect.getConnection();
            String sql = "INSERT INTO taikhoan(username, password, fullname, role) VALUES(?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, user);
            ps.setString(2, pass);
            ps.setString(3, fullname);
            ps.setString(4, "user"); 
            
            int result = ps.executeUpdate();
            return result > 0;
        } catch (Exception e) {
            System.out.println("LỖI ĐĂNG KÝ: " + e.getMessage());
            return false;
        } finally {
            try { if(conn != null) conn.close(); } catch(Exception e){}
        }
    }
}