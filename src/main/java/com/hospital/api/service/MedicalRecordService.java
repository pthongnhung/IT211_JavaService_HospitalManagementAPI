package com.hospital.api.service;

import com.hospital.api.model.dto.request.MedicalRecordUploadRequest;
import com.hospital.api.model.dto.response.MedicalRecordResponse;

import java.util.List;

public interface MedicalRecordService {
    MedicalRecordResponse uploadRecord(MedicalRecordUploadRequest request, String username);
    List<MedicalRecordResponse> getPatientMedicalHistory(String username);
}
