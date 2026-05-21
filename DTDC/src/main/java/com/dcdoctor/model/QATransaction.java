package com.dcdoctor.model;

public class QATransaction {
    private int transactionId;
    private String patientName;
    private String doctorName;
    private String question;
    private String transactionDate;
    private String status;

    public QATransaction(int transactionId,
                         String patientName,
                         String doctorName,
                         String question,
                         String transactionDate,
                         String status) {
        this.transactionId = transactionId;
        this.patientName = patientName;
        this.doctorName = doctorName;
        this.question = question;
        this.transactionDate = transactionDate;
        this.status = status;
    }

    public int getTransactionId() {
        return transactionId;
    }

    public String getPatientName() {
        return patientName;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public String getQuestion() {
        return question;
    }

    public String getTransactionDate() {
        return transactionDate;
    }

    public String getStatus() {
        return status;
    }
}