package com.dcdoctor.UI;

import com.dcdoctor.database.UserDAO;

import javax.swing.*;
import java.awt.*;

public class RegisterUI extends JFrame {

    private JTextField txtFullName;
    private JTextField txtEmail;
    private JTextField txtUser;
    private JPasswordField txtPass;

    public RegisterUI() {
        setTitle("Đăng ký bệnh nhân");
        setSize(450, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        initUI();
    }

    private void initUI(){

        setLayout(new GridLayout(5,1,10,10));

        // ===== HỌ VÀ TÊN =====
        txtFullName = new JTextField();
        txtFullName.setBorder(BorderFactory.createTitledBorder("Họ và tên"));

        // ===== EMAIL =====
        txtEmail = new JTextField();
        txtEmail.setBorder(BorderFactory.createTitledBorder("Gmail"));

        // ===== TÀI KHOẢN =====
        txtUser = new JTextField();
        txtUser.setBorder(BorderFactory.createTitledBorder("Tài khoản"));

        // ===== MẬT KHẨU =====
        txtPass = new JPasswordField();
        txtPass.setBorder(BorderFactory.createTitledBorder("Mật khẩu"));

        JButton btnSave = new JButton("Tạo tài khoản");

        add(txtFullName);
        add(txtEmail);
        add(txtUser);
        add(txtPass);
        add(btnSave);

        btnSave.addActionListener(e -> register());
    }

    private void register(){

        String fullName = txtFullName.getText().trim();
        String email = txtEmail.getText().trim();
        String username = txtUser.getText().trim();
        String password = new String(txtPass.getPassword());

        if(fullName.isEmpty() || email.isEmpty() ||
                username.isEmpty() || password.isEmpty()){

            JOptionPane.showMessageDialog(this,"Vui lòng nhập đầy đủ thông tin!");
            return;
        }

        UserDAO dao = new UserDAO();

        // ĐÃ SỬA: Đảo lại thứ tự username và email cho khớp với UserDAO
        boolean ok = dao.registerPatient(fullName, username, email, password);

        if(ok){
            JOptionPane.showMessageDialog(this,"Đăng ký thành công!");
            dispose();
        }else{
            // ĐÃ SỬA: Cập nhật câu thông báo do DAO giờ check trùng cả 2
            JOptionPane.showMessageDialog(this,"Tài khoản hoặc Email đã tồn tại!");
        }
    }
}