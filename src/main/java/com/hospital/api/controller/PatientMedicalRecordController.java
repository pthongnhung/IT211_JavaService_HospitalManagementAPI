package com.hospital.api.controller;

import com.hospital.api.model.dto.response.ApiDataResponse;
import com.hospital.api.model.dto.response.MedicalRecordResponse;
import com.hospital.api.service.MedicalRecordService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/patient/medical-records")
public class PatientMedicalRecordController {
    private final MedicalRecordService medicalRecordService;

    public PatientMedicalRecordController(MedicalRecordService medicalRecordService) {
        this.medicalRecordService = medicalRecordService;
    }

    @GetMapping
    public ResponseEntity<ApiDataResponse<List<MedicalRecordResponse>>> myMedicalHistory(Authentication authentication) {
        return ResponseEntity.ok(ApiDataResponse.ok("Lấy lịch sử hồ sơ bệnh án cá nhân thành công", medicalRecordService.getPatientMedicalHistory(authentication.getName())));
    }
}
