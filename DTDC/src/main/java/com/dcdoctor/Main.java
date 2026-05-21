package com.dcdoctor;

import com.dcdoctor.database.InitDB;
import com.dcdoctor.UI.LoginUI;

public class Main {

    public static void main(String[] args) {

        // 🔹 Khởi tạo DB (nếu có)
        try {
            InitDB.init();
        } catch (Exception e) {
            System.out.println("Init DB error (có thể bỏ qua nếu chưa dùng DB)");
        }

        // 🔥 MỞ LOGIN (điểm bắt đầu hệ thống)
        javax.swing.SwingUtilities.invokeLater(() -> {
            new LoginUI().setVisible(true);
        });
    }
}