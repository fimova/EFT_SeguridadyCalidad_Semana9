package com.duoc.backend;

import java.time.LocalDate;
import java.time.LocalTime;

public class AppointmentDTO {
    private Integer id;
    private Integer patientId;
    private LocalDate date;
    private LocalTime time;
    private String reason;
    private String veterinarian;

    public AppointmentDTO() {}

    public AppointmentDTO(Integer patientId, LocalDate date, LocalTime time, String reason, String veterinarian) {
        this.patientId = patientId;
        this.date = date;
        this.time = time;
        this.reason = reason;
        this.veterinarian = veterinarian;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getPatientId() {
        return patientId;
    }

    public void setPatientId(Integer patientId) {
        this.patientId = patientId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime time) {
        this.time = time;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getVeterinarian() {
        return veterinarian;
    }

    public void setVeterinarian(String veterinarian) {
        this.veterinarian = veterinarian;
    }
}