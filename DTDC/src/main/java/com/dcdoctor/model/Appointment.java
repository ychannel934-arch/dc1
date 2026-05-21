package com.dcdoctor.model;

public class Appointment {

    private int id;
    private int patientId;
    private int doctorId;           // Đã đổi từ doctorName sang doctorId
    private String appointmentDate; // Tách riêng ngày
    private String appointmentTime; // Tách riêng giờ
    private String notes;           // Thêm ghi chú
    private String status;          // Thêm trạng thái (Pending, Confirmed, Cancelled)

    // Constructor rỗng (Bắt buộc phải có để khởi tạo object trống khi lấy từ DB)
    public Appointment() {}

    // Constructor đầy đủ
    public Appointment(int id, int patientId, int doctorId, String appointmentDate, String appointmentTime, String notes, String status) {
        this.id = id;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.appointmentDate = appointmentDate;
        this.appointmentTime = appointmentTime;
        this.notes = notes;
        this.status = status;
    }

    // Getters
    public int getId() { return id; }
    public int getPatientId() { return patientId; }
    public int getDoctorId() { return doctorId; }
    public String getAppointmentDate() { return appointmentDate; }
    public String getAppointmentTime() { return appointmentTime; }
    public String getNotes() { return notes; }
    public String getStatus() { return status; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setPatientId(int patientId) { this.patientId = patientId; }
    public void setDoctorId(int doctorId) { this.doctorId = doctorId; }
    public void setAppointmentDate(String appointmentDate) { this.appointmentDate = appointmentDate; }
    public void setAppointmentTime(String appointmentTime) { this.appointmentTime = appointmentTime; }
    public void setNotes(String notes) { this.notes = notes; }
    public void setStatus(String status) { this.status = status; }
}