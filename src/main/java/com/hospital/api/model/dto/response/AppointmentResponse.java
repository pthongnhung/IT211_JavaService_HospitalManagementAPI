package com.hospital.api.model.dto.response;

import com.hospital.api.model.entity.Appointment;
import java.time.LocalDateTime;

public class AppointmentResponse {
    private Long id;
    private Long patientId;
    private String patientName;
    private Long doctorId;
    private String doctorName;
    private LocalDateTime timeSlot;
    private String symptomDescription;
    private String status;
    private LocalDateTime createdAt;

    public static AppointmentResponse from(Appointment appointment) {
        AppointmentResponse dto = new AppointmentResponse();
        dto.id = appointment.getId(); dto.patientId = appointment.getPatient().getId(); dto.patientName = appointment.getPatient().getFullName();
        dto.doctorId = appointment.getDoctor().getId(); dto.doctorName = appointment.getDoctor().getFullName(); dto.timeSlot = appointment.getTimeSlot();
        dto.symptomDescription = appointment.getSymptomDescription(); dto.status = appointment.getStatus().name(); dto.createdAt = appointment.getCreatedAt();
        return dto;
    }
    public Long getId() { return id; }
    public Long getPatientId() { return patientId; }
    public String getPatientName() { return patientName; }
    public Long getDoctorId() { return doctorId; }
    public String getDoctorName() { return doctorName; }
    public LocalDateTime getTimeSlot() { return timeSlot; }
    public String getSymptomDescription() { return symptomDescription; }
    public String getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
