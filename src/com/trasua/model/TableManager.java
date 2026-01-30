package com.trasua.model;

import java.util.HashMap;
import java.util.Map;

public class TableManager {
    // Lưu trạng thái bàn: Key = Số bàn (1-20), Value = Trạng thái (0: Trống, 1: Có khách)
    private static Map<Integer, Integer> tableStatus = new HashMap<>();

    // Khởi tạo mặc định tất cả bàn đều trống
    static {
        for (int i = 1; i <= 20; i++) {
            tableStatus.put(i, 0); // 0: Trống
        }
    }

    public static int getStatus(int tableId) {
        return tableStatus.getOrDefault(tableId, 0);
    }

    public static void setStatus(int tableId, int status) {
        tableStatus.put(tableId, status);
    }
    
    // Đếm số bàn đang phục vụ (để hiện lên Trang Chủ)
    public static int countServing() {
        int count = 0;
        for (int status : tableStatus.values()) {
            if (status == 1) count++;
        }
        return count;
    }
}