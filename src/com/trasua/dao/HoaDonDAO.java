package com.trasua.dao;

import java.sql.*;
import javax.swing.table.DefaultTableModel;
import com.trasua.connect.DBConnect;

public class HoaDonDAO {

    // Hàm lưu hóa đơn (Đã fix lỗi định dạng tiền tệ)
    public boolean luuHoaDon(double tongTien, DefaultTableModel model) {
        Connection conn = null;
        PreparedStatement psHD = null;
        PreparedStatement psCT = null;

        try {
            conn = DBConnect.getConnection();
            if (conn == null) return false;

            // 1. Tắt chế độ tự động lưu (Bắt đầu Transaction)
            // Để đảm bảo lưu cả Hóa đơn và Chi tiết cùng lúc, tránh lỗi lưu được cái này mất cái kia
            conn.setAutoCommit(false);

            // 2. Lưu thông tin chung vào bảng HOADON
            String sqlHD = "INSERT INTO hoadon(tong_tien, nguoi_tao) VALUES(?, ?)";
            psHD = conn.prepareStatement(sqlHD, Statement.RETURN_GENERATED_KEYS);
            psHD.setDouble(1, tongTien);
            // Lưu ý: Tạm để 'admin', nếu bạn đăng nhập user khác thì cần truyền user đó vào đây
            psHD.setString(2, "admin"); 
            
            int affectedRows = psHD.executeUpdate();
            if (affectedRows == 0) {
                conn.rollback();
                return false;
            }

            // 3. Lấy ID của hóa đơn vừa tạo (để dùng cho bảng chi tiết)
            ResultSet rs = psHD.getGeneratedKeys();
            int idHoaDon = 0;
            if (rs.next()) {
                idHoaDon = rs.getInt(1);
            } else {
                conn.rollback();
                return false;
            }

            // 4. Lưu từng món vào bảng CHITIETHOADON
            String sqlCT = "INSERT INTO chitiethoadon(id_hoadon, ten_mon, so_luong, thanh_tien) VALUES(?, ?, ?, ?)";
            psCT = conn.prepareStatement(sqlCT);

            for (int i = 0; i < model.getRowCount(); i++) {
                String tenMon = model.getValueAt(i, 0).toString();
                int soLuong = Integer.parseInt(model.getValueAt(i, 1).toString());
                
                // --- QUAN TRỌNG: Xử lý chuỗi tiền tệ ---
                // Lấy chuỗi giá (ví dụ "50,000") -> Xóa dấu phẩy -> Thành "50000" để lưu vào DB
                String giaStr = model.getValueAt(i, 2).toString()
                                .replace(",", "")
                                .replace(".", "")
                                .replace("đ", "")
                                .trim();
                double thanhTien = Double.parseDouble(giaStr);

                psCT.setInt(1, idHoaDon);
                psCT.setString(2, tenMon);
                psCT.setInt(3, soLuong);
                psCT.setDouble(4, thanhTien);
                
                psCT.addBatch(); // Gom lệnh lại chạy 1 lần cho nhanh
            }

            psCT.executeBatch(); // Thực thi lưu tất cả chi tiết

            // 5. Xác nhận thành công (Commit)
            conn.commit();
            return true;

        } catch (Exception e) {
            // Nếu có lỗi thì hoàn tác (Rollback) mọi thứ, không lưu rác vào DB
            try { if(conn != null) conn.rollback(); } catch(Exception ex){}
            
            System.out.println("LỖI LƯU HÓA ĐƠN: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            // Đóng kết nối
            try { if(conn != null) conn.close(); } catch(Exception e){}
        }
    }

    // Hàm load thống kê (giữ nguyên hoặc cập nhật nếu cần)
    public void loadThongKe(DefaultTableModel model) {
        model.setRowCount(0);
        Connection conn = null;
        try {
            conn = DBConnect.getConnection();
            String sql = "SELECT * FROM hoadon ORDER BY id DESC";
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while(rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("ngay_tao"),
                    rs.getString("nguoi_tao"),
                    String.format("%,.0f", rs.getDouble("tong_tien")) // Định dạng tiền khi hiển thị
                });
            }
        } catch (Exception e) { 
            e.printStackTrace(); 
        } finally {
            try { if(conn != null) conn.close(); } catch(Exception e){}
        }
    }
}