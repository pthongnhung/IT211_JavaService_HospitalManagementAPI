package com.hospital.api.controller;

import com.hospital.api.model.dto.response.ApiDataResponse;
import com.hospital.api.model.dto.response.AppointmentResponse;
import com.hospital.api.service.AppointmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/appointments")
public class AdminAppointmentController {
    private final AppointmentService appointmentService;
    public AdminAppointmentController(AppointmentService appointmentService) { this.appointmentService = appointmentService; }

    @GetMapping("/pending")
    public ResponseEntity<ApiDataResponse<List<AppointmentResponse>>> pending() {
        return ResponseEntity.ok(ApiDataResponse.ok("Lấy lịch chờ phê duyệt thành công", appointmentService.getPendingAppointments()));
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<ApiDataResponse<AppointmentResponse>> approve(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(ApiDataResponse.ok("Admin phê duyệt lịch khám thành công", appointmentService.approve(id, authentication.getName())));
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<ApiDataResponse<AppointmentResponse>> reject(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(ApiDataResponse.ok("Admin từ chối lịch khám thành công", appointmentService.reject(id, authentication.getName())));
    }
}
