package com.dcdoctor.UI.doctor;

import com.dcdoctor.database.ChatDAO;
import com.dcdoctor.database.DBConnection;
import com.dcdoctor.model.Chat;
import com.dcdoctor.service.ChatService;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static com.dcdoctor.UI.doctor.DoctorUI.*;

// Chuyển từ JDialog sang JPanel để nhúng thẳng vào layout Mobile
public class ChatUI extends JPanel {

    private final Chat chat;
    private JPanel messageContainer;
    private JScrollPane scrollPane;

    // AI Tools
    private JTextField promptInput;
    private JTextArea aiAnswerArea;
    private JButton generateBtn;
    private JButton btnSend;
    private ChatService chatService;

    // Component cha (thường là JFrame) để gọi sự kiện chuyển màn hình
    private final Container parentContainer;

    public ChatUI(Container parentContainer, Chat chat) {
        this.parentContainer = parentContainer;
        this.chat = chat;

        try { chatService = new ChatService(); } catch (Exception ignored) {}

        setBackground(BG);
        setLayout(new BorderLayout());

        // Áp dụng Mobile Layout: TopBar -> Center (Scroll) -> Bottom (AI Input)
        add(buildHeader(), BorderLayout.NORTH);
        add(buildCenterScroll(), BorderLayout.CENTER);
        add(buildAIInputTool(), BorderLayout.SOUTH);

        loadHistory();
    }

    // ══════════════════════════════════════════
    // HEADER (Mobile Top Bar)
    // ══════════════════════════════════════════
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(SURFACE);
        header.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                new EmptyBorder(14, 16, 14, 16)
        ));

        // Nút Back
        JLabel backBtn = new JLabel("‹ ", SwingConstants.CENTER);
        backBtn.setFont(new Font("Segoe UI", Font.BOLD, 24));
        backBtn.setForeground(TEXT);
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Sự kiện: Bấm Back thì gỡ ChatUI ra khỏi cha, hiện lại danh sách
        backBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // Đóng chat, quay về màn hình trước đó
                // Giả định cha là một CardLayout hoặc ContentPane
                parentContainer.remove(ChatUI.this);
                parentContainer.revalidate();
                parentContainer.repaint();
            }
        });

        // Avatar + info
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setBackground(SURFACE);

        JLabel avatar = new JLabel("P" + chat.getPatientId(), SwingConstants.CENTER);
        avatar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        avatar.setForeground(Color.WHITE);
        avatar.setPreferredSize(new Dimension(36, 36));
        avatar.setOpaque(true);
        avatar.setBackground(new Color(0x1E3A5F));
        avatar.setBorder(BorderFactory.createLineBorder(new Color(0x2D5A9E), 1));

        JPanel info = new JPanel();
        info.setBackground(SURFACE);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        JLabel name = new JLabel("Bệnh nhân #" + chat.getPatientId());
        name.setFont(new Font("Segoe UI", Font.BOLD, 14));
        name.setForeground(TEXT);

        JLabel status = new JLabel("● Đang chờ phản hồi");
        status.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        status.setForeground(WARN);

        info.add(name);
        info.add(status);

        left.add(backBtn);
        left.add(avatar);
        left.add(info);

        header.add(left, BorderLayout.WEST);
        return header;
    }

    // ══════════════════════════════════════════
    // CENTER AREA (Context + Messages)
    // ══════════════════════════════════════════
    private JScrollPane buildCenterScroll() {
        JPanel centerContent = new JPanel(new BorderLayout());
        centerContent.setBackground(BG);

        // 1. Tóm tắt Bệnh án (Luôn hiển thị trên cùng của khung chat)
        centerContent.add(buildMedicalContext(), BorderLayout.NORTH);

        // 2. Lịch sử Chat
        messageContainer = new JPanel();
        messageContainer.setBackground(BG);
        messageContainer.setLayout(new BoxLayout(messageContainer, BoxLayout.Y_AXIS));
        messageContainer.setBorder(new EmptyBorder(16, 16, 16, 16));

        centerContent.add(messageContainer, BorderLayout.CENTER);

        scrollPane = new JScrollPane(centerContent);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(BG);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        return scrollPane;
    }

    private JPanel buildMedicalContext() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(SURFACE);
        panel.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                new EmptyBorder(12, 16, 12, 16)
        ));

        JLabel title = new JLabel("📋 Tóm tắt bệnh án (ID: " + chat.getPatientId() + ")");
        title.setFont(new Font("Segoe UI", Font.BOLD, 12));
        title.setForeground(TEXT);

        // Mock data, sau này bạn query từ bảng patient_records
        JLabel info = new JLabel("<html>Đường huyết: <b>Chưa cập nhật</b> | Đang dùng: <b>Không rõ</b></html>");
        info.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        info.setForeground(SUB);

        panel.add(title, BorderLayout.NORTH);
        panel.add(info, BorderLayout.CENTER);
        return panel;
    }

    // ══════════════════════════════════════════
    // BOTTOM AREA (AI Tool)
    // ══════════════════════════════════════════
    private JPanel buildAIInputTool() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(CARD);
        panel.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER),
                new EmptyBorder(12, 16, 12, 16)
        ));

        // Dòng 1: Input Prompt + Nút Generate
        JPanel topRow = new JPanel(new BorderLayout(8, 0));
        topRow.setBackground(CARD);

        promptInput = new JTextField();
        promptInput.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        promptInput.setBackground(SURFACE);
        promptInput.setForeground(TEXT);
        promptInput.setCaretColor(TEXT);
        promptInput.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(8, 8, 8, 8)
        ));

        // Placeholder behavior
        promptInput.setText("Nhập từ khóa cho AI (VD: An tâm, tiếp tục)...");
        promptInput.setForeground(MUTED);
        promptInput.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                if (promptInput.getText().startsWith("Nhập")) {
                    promptInput.setText("");
                    promptInput.setForeground(TEXT);
                }
            }
        });

        // Ấn Enter ở ô prompt để gen luôn
        promptInput.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) generateAnswer();
            }
        });

        generateBtn = new JButton("🤖 AI");
        generateBtn.setBackground(ACCENT);
        generateBtn.setForeground(Color.WHITE);
        generateBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        generateBtn.setFocusPainted(false);
        generateBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        generateBtn.addActionListener(e -> generateAnswer());

        topRow.add(promptInput, BorderLayout.CENTER);
        topRow.add(generateBtn, BorderLayout.EAST);

        // Dòng 2: Textarea cho phép edit kết quả AI
        aiAnswerArea = new JTextArea(3, 30);
        aiAnswerArea.setBackground(SURFACE);
        aiAnswerArea.setForeground(TEXT);
        aiAnswerArea.setCaretColor(TEXT);
        aiAnswerArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        aiAnswerArea.setLineWrap(true);
        aiAnswerArea.setWrapStyleWord(true);
        aiAnswerArea.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(8, 8, 8, 8)
        ));

        JScrollPane textScroll = new JScrollPane(aiAnswerArea);
        textScroll.setBorder(null);

        // Dòng 3: Nút Gửi (Màu xanh lá)
        JPanel bottomRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bottomRow.setBackground(CARD);

        btnSend = new JButton("➤ Gửi");
        btnSend.setBackground(new Color(0x10B981)); // Xanh lá
        btnSend.setForeground(Color.WHITE);
        btnSend.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnSend.setFocusPainted(false);
        btnSend.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSend.addActionListener(e -> sendMessage());

        bottomRow.add(btnSend);

        panel.add(topRow);
        panel.add(Box.createVerticalStrut(8));
        panel.add(textScroll);
        panel.add(Box.createVerticalStrut(8));
        panel.add(bottomRow);

        return panel;
    }

    // ══════════════════════════════════════════
    // LOGIC AI & DB
    // ══════════════════════════════════════════

    private void generateAnswer() {
        String prompt = promptInput.getText().trim();
        if (prompt.isEmpty() || prompt.startsWith("Nhập")) {
            aiAnswerArea.setText("⚠️ Vui lòng nhập từ khóa gợi ý.");
            aiAnswerArea.setForeground(DANGER);
            return;
        }

        generateBtn.setEnabled(false);
        aiAnswerArea.setForeground(MUTED);
        aiAnswerArea.setText("AI đang viết...");

        new Thread(() -> {
            try {
                String aiContext = "Bệnh nhân hỏi: " + chat.getMessage() + ". Bác sĩ gợi ý: " + prompt;
                String response = (chatService != null)
                        ? chatService.handleMessage("Viết câu trả lời bác sĩ chuyên nghiệp: " + aiContext, null)
                        : "Dựa vào chỉ định: '" + prompt + "', bệnh nhân không có vấn đề nghiêm trọng. Cần theo dõi thêm chỉ số hàng ngày.";

                SwingUtilities.invokeLater(() -> {
                    aiAnswerArea.setForeground(TEXT);
                    aiAnswerArea.setText(response);
                    generateBtn.setEnabled(true);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    aiAnswerArea.setForeground(DANGER);
                    aiAnswerArea.setText("Lỗi: " + ex.getMessage());
                    generateBtn.setEnabled(true);
                });
            }
        }).start();
    }

    private void sendMessage() {
        String text = aiAnswerArea.getText().trim();
        if (text.isEmpty() || text.startsWith("⚠️")) return;

        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        addBubble(text, true, "Bác sĩ", time);

        saveResponseToDB(text);

        aiAnswerArea.setText("");
        promptInput.setText("Nhập từ khóa cho AI (VD: An tâm, tiếp tục)...");
        promptInput.setForeground(MUTED);
        scrollToBottom();
    }

    private void saveResponseToDB(String response) {
        try (Connection conn = DBConnection.connect()) {
            // Sửa lại câu lệnh SQL để chuẩn hóa luồng State Machine
            String sql = "UPDATE chat SET response = ?, status = 'DOC_ANSWERED', doctor_id = 1 WHERE id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, response);

            // Lấy ID của dòng chat đang tương tác
            ps.setInt(2, chat.getId());

            int rowsAffected = ps.executeUpdate();

            if(rowsAffected > 0) {
                System.out.println("Đã gửi tin nhắn cho bệnh nhân (Chat ID: " + chat.getId() + ")");
                // TODO: Bắn thông báo lên UI Bác sĩ là gửi thành công
            } else {
                System.err.println("Không tìm thấy Chat ID: " + chat.getId() + " để update.");
            }
        } catch (Exception e) {
            System.err.println("Lỗi lưu DB phía Doctor: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ══════════════════════════════════════════
    // LOAD LỊCH SỬ CHAT TỪ DB (Giữ nguyên)
    // ══════════════════════════════════════════
    private void loadHistory() {
        messageContainer.removeAll();
        addDateDivider("Hôm nay");

        try {
            ChatDAO dao = new ChatDAO();
            List<Chat> all = dao.getAllChats();
            boolean hasHistory = false;

            for (Chat c : all) {
                if (c.getPatientId() == chat.getPatientId()) {
                    addBubble(c.getMessage(), false, "BN #" + c.getPatientId(), "...");
                    if (c.getResponse() != null && !c.getResponse().trim().isEmpty()) {
                        addBubble(c.getResponse(), true, "Bác sĩ", "...");
                    }
                    hasHistory = true;
                }
            }

            if (!hasHistory) {
                addBubble(chat.getMessage(), false, "BN #" + chat.getPatientId(), LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
            }
        } catch (Exception e) {
            loadDemoMessages();
        }

        scrollToBottom();
        messageContainer.revalidate();
        messageContainer.repaint();
    }

    private void loadDemoMessages() {
        addBubble(chat.getMessage(), false, "BN #" + chat.getPatientId(), "08:30");
        addBubble("Bác sĩ xem giúp tôi với ạ.", false, "BN #" + chat.getPatientId(), "08:31");
        addSystemNote("🤖 AI không thể trả lời câu hỏi này — đang chờ bác sĩ xử lý");
    }

    // ══════════════════════════════════════════
    // BUBBLE TIN NHẮN (Giữ nguyên logic render cũ của bạn)
    // ══════════════════════════════════════════
    private void addBubble(String text, boolean isDoctor, String senderName, String time) {
        JPanel row = new JPanel();
        row.setBackground(BG);
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setBorder(new EmptyBorder(4, 0, 4, 0));

        JLabel avatar = new JLabel(isDoctor ? "BS" : "BN", SwingConstants.CENTER);
        avatar.setFont(new Font("Segoe UI", Font.BOLD, 10));
        avatar.setForeground(Color.WHITE);
        avatar.setPreferredSize(new Dimension(30, 30));
        avatar.setMinimumSize(new Dimension(30, 30));
        avatar.setMaximumSize(new Dimension(30, 30));
        avatar.setOpaque(true);
        avatar.setBackground(isDoctor ? ACCENT : new Color(0x374151));
        avatar.setBorder(BorderFactory.createLineBorder(isDoctor ? new Color(0x2D5A9E) : new Color(0x4B5563), 1));

        JPanel bubbleCol = new JPanel();
        bubbleCol.setBackground(BG);
        bubbleCol.setLayout(new BoxLayout(bubbleCol, BoxLayout.Y_AXIS));

        JPanel metaRow = new JPanel(new FlowLayout(isDoctor ? FlowLayout.RIGHT : FlowLayout.LEFT, 4, 0));
        metaRow.setBackground(BG);
        metaRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));

        JLabel nameLbl = new JLabel(senderName);
        nameLbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        nameLbl.setForeground(isDoctor ? new Color(0x93C5FD) : MUTED);

        JLabel timeLbl = new JLabel(time);
        timeLbl.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        timeLbl.setForeground(MUTED);

        metaRow.add(nameLbl);
        metaRow.add(timeLbl);

        JTextArea bubble = new JTextArea(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        bubble.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        bubble.setForeground(TEXT);
        bubble.setBackground(isDoctor ? new Color(0x1E3A5F) : CARD);
        bubble.setEditable(false);
        bubble.setLineWrap(true);
        bubble.setWrapStyleWord(true);
        bubble.setOpaque(false);
        bubble.setBorder(new EmptyBorder(10, 14, 10, 14));
        bubble.setMaximumSize(new Dimension(280, Integer.MAX_VALUE)); // Thu nhỏ max-width cho form mobile

        bubbleCol.add(metaRow);
        bubbleCol.add(Box.createVerticalStrut(3));
        bubbleCol.add(bubble);

        if (isDoctor) {
            row.add(Box.createHorizontalGlue());
            row.add(bubbleCol);
            row.add(Box.createHorizontalStrut(8));
            row.add(avatar);
        } else {
            row.add(avatar);
            row.add(Box.createHorizontalStrut(8));
            row.add(bubbleCol);
            row.add(Box.createHorizontalGlue());
        }

        messageContainer.add(row);
        messageContainer.add(Box.createVerticalStrut(6));
        messageContainer.revalidate();
        messageContainer.repaint();
    }

    private void addSystemNote(String text) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER));
        row.setBackground(BG);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lbl.setForeground(MUTED);
        lbl.setOpaque(true);
        lbl.setBackground(new Color(0x1A2540));
        lbl.setBorder(new EmptyBorder(4, 12, 4, 12));

        row.add(lbl);
        messageContainer.add(row);
        messageContainer.add(Box.createVerticalStrut(8));
    }

    private void addDateDivider(String dateText) {
        JPanel divider = new JPanel(new BorderLayout(10, 0));
        divider.setBackground(BG);
        divider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        divider.setAlignmentX(Component.LEFT_ALIGNMENT);
        divider.setBorder(new EmptyBorder(4, 0, 4, 0));

        JSeparator left  = new JSeparator();
        left.setForeground(BORDER);
        JSeparator right = new JSeparator();
        right.setForeground(BORDER);

        JLabel dateLbl = new JLabel(dateText, SwingConstants.CENTER);
        dateLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        dateLbl.setForeground(MUTED);
        dateLbl.setPreferredSize(new Dimension(70, 20));

        divider.add(left,    BorderLayout.WEST);
        divider.add(dateLbl, BorderLayout.CENTER);
        divider.add(right,   BorderLayout.EAST);

        messageContainer.add(divider);
        messageContainer.add(Box.createVerticalStrut(8));
    }

    private void scrollToBottom() {
        SwingUtilities.invokeLater(() -> {
            JScrollBar bar = scrollPane.getVerticalScrollBar();
            bar.setValue(bar.getMaximum());
        });
    }
}