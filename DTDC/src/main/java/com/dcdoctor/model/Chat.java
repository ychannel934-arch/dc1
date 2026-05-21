package com.dcdoctor.model;

public class Chat {

    private int id;
    private int patientId;
    private String message;
    private String response;

    public Chat(int id, int patientId, String message, String response) {
        this.id = id;
        this.patientId = patientId;
        this.message = message;
        this.response = response;
    }

    public int getId() {
        return id;
    }

    public int getPatientId() {
        return patientId;
    }

    public String getMessage() {
        return message;
    }

    public String getResponse() {
        return response;
    }
}