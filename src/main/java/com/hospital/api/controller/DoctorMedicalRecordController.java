package com.hospital.api.controller;

import com.hospital.api.model.dto.request.MedicalRecordUploadRequest;
import com.hospital.api.model.dto.response.ApiDataResponse;
import com.hospital.api.model.dto.response.MedicalRecordResponse;
import com.hospital.api.service.MedicalRecordService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/doctor/records")
@Validated
public class DoctorMedicalRecordController {
    private final MedicalRecordService medicalRecordService;
    public DoctorMedicalRecordController(MedicalRecordService medicalRecordService) { this.medicalRecordService = medicalRecordService; }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiDataResponse<MedicalRecordResponse>> upload(@Valid @ModelAttribute MedicalRecordUploadRequest request, Authentication authentication) {
        return ResponseEntity.ok(ApiDataResponse.ok("Upload hồ sơ bệnh án thành công", medicalRecordService.uploadRecord(request, authentication.getName())));
    }
}
