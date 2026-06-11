package com.hospital.api.controller;

import com.hospital.api.model.dto.response.ApiDataResponse;
import com.hospital.api.model.dto.response.AppointmentResponse;
import com.hospital.api.service.AppointmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/doctor/appointments")
public class DoctorAppointmentController {
    private final AppointmentService appointmentService;
    public DoctorAppointmentController(AppointmentService appointmentService) { this.appointmentService = appointmentService; }

    @GetMapping
    public ResponseEntity<ApiDataResponse<List<AppointmentResponse>>> myAppointments(Authentication authentication) {
        return ResponseEntity.ok(ApiDataResponse.ok("Lấy lịch khám của bác sĩ thành công", appointmentService.getDoctorAppointments(authentication.getName())));
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<ApiDataResponse<AppointmentResponse>> approve(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(ApiDataResponse.ok("Phê duyệt lịch khám thành công", appointmentService.approve(id, authentication.getName())));
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<ApiDataResponse<AppointmentResponse>> reject(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(ApiDataResponse.ok("Từ chối lịch khám thành công", appointmentService.reject(id, authentication.getName())));
    }

    @PutMapping("/{id}/complete")
    public ResponseEntity<ApiDataResponse<AppointmentResponse>> complete(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(ApiDataResponse.ok("Hoàn thành lịch khám thành công", appointmentService.complete(id, authentication.getName())));
    }
}
