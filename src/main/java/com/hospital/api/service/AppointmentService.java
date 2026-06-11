package com.hospital.api.service;

import com.hospital.api.model.dto.request.AppointmentRequest;
import com.hospital.api.model.dto.response.AppointmentResponse;

import java.util.List;

public interface AppointmentService {
    AppointmentResponse createAppointment(AppointmentRequest request, String username);
    List<AppointmentResponse> getPatientHistory(String username);
    List<AppointmentResponse> getDoctorAppointments(String username);
    List<AppointmentResponse> getPendingAppointments();
    AppointmentResponse approve(Long id, String username);
    AppointmentResponse reject(Long id, String username);
    AppointmentResponse complete(Long id, String username);
}
