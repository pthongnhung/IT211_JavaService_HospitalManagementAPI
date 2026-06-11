package com.hospital.api.model.dto.response;

import com.hospital.api.model.entity.MedicalRecord;
import java.time.LocalDateTime;

public class MedicalRecordResponse {
    private Long id;
    private Long appointmentId;
    private Long doctorId;
    private String doctorName;
    private String diagnosis;
    private String note;
    private String fileUrl;
    private String originalFileName;
    private LocalDateTime createdAt;

    public static MedicalRecordResponse from(MedicalRecord record) {
        MedicalRecordResponse dto = new MedicalRecordResponse();
        dto.id = record.getId(); dto.appointmentId = record.getAppointment().getId(); dto.doctorId = record.getDoctor().getId(); dto.doctorName = record.getDoctor().getFullName();
        dto.diagnosis = record.getDiagnosis(); dto.note = record.getNote(); dto.fileUrl = record.getFileUrl(); dto.originalFileName = record.getOriginalFileName(); dto.createdAt = record.getCreatedAt();
        return dto;
    }
    public Long getId() { return id; }
    public Long getAppointmentId() { return appointmentId; }
    public Long getDoctorId() { return doctorId; }
    public String getDoctorName() { return doctorName; }
    public String getDiagnosis() { return diagnosis; }
    public String getNote() { return note; }
    public String getFileUrl() { return fileUrl; }
    public String getOriginalFileName() { return originalFileName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
