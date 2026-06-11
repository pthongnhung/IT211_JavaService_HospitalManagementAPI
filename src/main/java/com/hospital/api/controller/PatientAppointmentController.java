package com.hospital.api.controller;

import com.hospital.api.model.dto.request.AppointmentRequest;
import com.hospital.api.model.dto.response.ApiDataResponse;
import com.hospital.api.model.dto.response.AppointmentResponse;
import com.hospital.api.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/patient/appointments")
public class PatientAppointmentController {
    private final AppointmentService appointmentService;
    public PatientAppointmentController(AppointmentService appointmentService) { this.appointmentService = appointmentService; }

    @PostMapping
    public ResponseEntity<ApiDataResponse<AppointmentResponse>> create(@Valid @RequestBody AppointmentRequest request, Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiDataResponse.ok("Đặt lịch khám thành công", appointmentService.createAppointment(request, authentication.getName())));
    }

    @GetMapping("/history")
    public ResponseEntity<ApiDataResponse<List<AppointmentResponse>>> history(Authentication authentication) {
        return ResponseEntity.ok(ApiDataResponse.ok("Lấy lịch sử khám thành công", appointmentService.getPatientHistory(authentication.getName())));
    }
}
