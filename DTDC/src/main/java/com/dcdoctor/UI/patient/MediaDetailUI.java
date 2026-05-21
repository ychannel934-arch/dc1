package com.dcdoctor.UI.patient;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MediaDetailUI extends JPanel {

    private static final Color BG      = new Color(0xF8FAFF);
    private static final Color WHITE   = Color.WHITE;
    private static final Color PRIMARY = new Color(0x3B82F6);
    private static final Color TEXT    = new Color(0x1E293B);
    private static final Color MUTED   = new Color(0x64748B);
    private static final Color BORDER_C= new Color(0xE2E8F0);

    public MediaDetailUI(String title, String category, String content) {
        setBackground(BG);
        setLayout(new BorderLayout());

        add(buildHeader(title, category), BorderLayout.NORTH);
        add(buildBody(content),           BorderLayout.CENTER);
    }

    // Constructor mặc định cho PatientUI
    public MediaDetailUI() {
        this("Bài viết", "Sức khỏe", "Nội dung bài viết sẽ hiển thị tại đây.");
    }

    private JPanel buildHeader(String title, String category) {
        JPanel header = new JPanel();
        header.setBackground(WHITE);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_C),
                new EmptyBorder(16, 16, 16, 16)
        ));

        JLabel catLbl = new JLabel(category);
        catLbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        catLbl.setForeground(PRIMARY);
        catLbl.setOpaque(true);
        catLbl.setBackground(new Color(0xEFF6FF));
        catLbl.setBorder(new EmptyBorder(3, 10, 3, 10));
        catLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titleLbl = new JLabel("<html><div style='width:300px'>" + title + "</div></html>");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLbl.setForeground(TEXT);
        titleLbl.setBorder(new EmptyBorder(10, 0, 0, 0));
        titleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(catLbl);
        header.add(titleLbl);
        return header;
    }

    private JScrollPane buildBody(String content) {
        JTextArea body = new JTextArea(content);
        body.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        body.setForeground(TEXT);
        body.setBackground(BG);
        body.setEditable(false);
        body.setLineWrap(true);
        body.setWrapStyleWord(true);
        body.setBorder(new EmptyBorder(18, 16, 18, 16));

        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG);
        return scroll;
    }
}