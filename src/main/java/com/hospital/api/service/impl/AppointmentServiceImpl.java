package com.hospital.api.service.impl;

import com.hospital.api.exception.ConflictException;
import com.hospital.api.exception.ForbiddenException;
import com.hospital.api.exception.NotFoundException;
import com.hospital.api.model.dto.request.AppointmentRequest;
import com.hospital.api.model.dto.response.AppointmentResponse;
import com.hospital.api.model.entity.Appointment;
import com.hospital.api.model.entity.User;
import com.hospital.api.model.enums.AppointmentStatus;
import com.hospital.api.model.enums.RoleName;
import com.hospital.api.repository.AppointmentRepository;
import com.hospital.api.repository.UserRepository;
import com.hospital.api.service.AppointmentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AppointmentServiceImpl implements AppointmentService {
    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;

    public AppointmentServiceImpl(AppointmentRepository appointmentRepository, UserRepository userRepository) {
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
    }

    @Override
    public AppointmentResponse createAppointment(AppointmentRequest request, String username) {
        User patient = getByUsername(username);
        User doctor = userRepository.findById(request.getDoctorId()).orElseThrow(() -> new NotFoundException("Không tìm thấy bác sĩ"));
        if (doctor.getRole() != RoleName.ROLE_DOCTOR) throw new ForbiddenException("Người được chọn không phải bác sĩ");
        if (!Boolean.TRUE.equals(doctor.getActive())) throw new ConflictException("Bác sĩ đang bị khóa hoặc không hoạt động");
        boolean duplicated = appointmentRepository.existsByDoctorAndTimeSlotAndStatusIn(doctor, request.getTimeSlot(), List.of(AppointmentStatus.PENDING, AppointmentStatus.APPROVED));
        if (duplicated) throw new ConflictException("Bác sĩ đã có lịch khám vào thời gian này");
        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setTimeSlot(request.getTimeSlot());
        appointment.setSymptomDescription(request.getSymptomDescription());
        appointment.setStatus(AppointmentStatus.PENDING);
        return AppointmentResponse.from(appointmentRepository.save(appointment));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppointmentResponse> getPatientHistory(String username) {
        return appointmentRepository.findByPatientOrderByCreatedAtDesc(getByUsername(username)).stream().map(AppointmentResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppointmentResponse> getDoctorAppointments(String username) {
        return appointmentRepository.findByDoctorOrderByCreatedAtDesc(getByUsername(username)).stream().map(AppointmentResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppointmentResponse> getPendingAppointments() {
        return appointmentRepository.findByStatus(AppointmentStatus.PENDING).stream().map(AppointmentResponse::from).toList();
    }

    @Override
    public AppointmentResponse approve(Long id, String username) {
        Appointment appointment = getAppointment(id);
        checkDoctorOwnerOrAdmin(appointment, username);
        if (appointment.getStatus() != AppointmentStatus.PENDING) throw new ConflictException("Chỉ được phê duyệt lịch đang PENDING");
        appointment.setStatus(AppointmentStatus.APPROVED);
        return AppointmentResponse.from(appointmentRepository.save(appointment));
    }

    @Override
    public AppointmentResponse reject(Long id, String username) {
        Appointment appointment = getAppointment(id);
        checkDoctorOwnerOrAdmin(appointment, username);
        if (appointment.getStatus() == AppointmentStatus.COMPLETED) throw new ConflictException("Không thể từ chối lịch đã hoàn thành");
        if (appointment.getStatus() == AppointmentStatus.REJECTED || appointment.getStatus() == AppointmentStatus.CANCELLED) throw new ConflictException("Lịch đã bị hủy/từ chối trước đó");
        appointment.setStatus(AppointmentStatus.REJECTED);
        return AppointmentResponse.from(appointmentRepository.save(appointment));
    }

    @Override
    public AppointmentResponse complete(Long id, String username) {
        Appointment appointment = getAppointment(id);
        checkDoctorOwnerOrAdmin(appointment, username);
        if (appointment.getStatus() != AppointmentStatus.APPROVED) throw new ConflictException("Chỉ được hoàn thành lịch đã được phê duyệt");
        appointment.setStatus(AppointmentStatus.COMPLETED);
        return AppointmentResponse.from(appointmentRepository.save(appointment));
    }

    private Appointment getAppointment(Long id) {
        return appointmentRepository.findById(id).orElseThrow(() -> new NotFoundException("Không tìm thấy lịch khám"));
    }

    private User getByUsername(String username) {
        return userRepository.findByUsername(username).orElseThrow(() -> new NotFoundException("Không tìm thấy tài khoản"));
    }

    private void checkDoctorOwnerOrAdmin(Appointment appointment, String username) {
        User caller = getByUsername(username);
        if (caller.getRole() == RoleName.ROLE_ADMIN) return;
        if (caller.getRole() == RoleName.ROLE_DOCTOR && appointment.getDoctor().getId().equals(caller.getId())) return;
        throw new ForbiddenException("Không có quyền xử lý lịch khám này");
    }
}
