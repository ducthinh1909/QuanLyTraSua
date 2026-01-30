package com.trasua.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CurrentOrderManager {
    // Key: ID Bàn, Value: Danh sách món
    private static Map<Integer, List<OrderItem>> orders = new HashMap<>();

    // Lưu đơn cho bàn
    public static void saveOrder(int tableId, List<OrderItem> items) {
        orders.put(tableId, new ArrayList<>(items));
        // Cập nhật trạng thái bàn thành Có khách (1)
        TableManager.setStatus(tableId, 1);
    }

    // Lấy đơn của bàn
    public static List<OrderItem> getOrder(int tableId) {
        return orders.getOrDefault(tableId, new ArrayList<>());
    }
    
    // Tính tổng tiền của bàn đang phục vụ
    public static double getTotal(int tableId) {
        List<OrderItem> items = getOrder(tableId);
        double total = 0;
        for (OrderItem item : items) {
            total += item.getThanhTien();
        }
        return total;
    }

    // Xóa đơn (khi thanh toán xong)
    public static void clearOrder(int tableId) {
        orders.remove(tableId);
        // Trả về trạng thái Trống (0)
        TableManager.setStatus(tableId, 0);
    }
    
    // Kiểm tra bàn có đơn không
    public static boolean hasOrder(int tableId) {
        return orders.containsKey(tableId) && !orders.get(tableId).isEmpty();
    }
    
    // Lấy danh sách các bàn đang có đơn
    public static List<Integer> getActiveTableIds() {
        return new ArrayList<>(orders.keySet());
    }
}