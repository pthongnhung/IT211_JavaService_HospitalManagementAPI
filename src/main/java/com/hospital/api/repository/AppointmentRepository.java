package com.hospital.api.repository;

import com.hospital.api.model.entity.Appointment;
import com.hospital.api.model.entity.User;
import com.hospital.api.model.enums.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    boolean existsByDoctorAndTimeSlotAndStatusIn(User doctor, LocalDateTime timeSlot, List<AppointmentStatus> statuses);
    List<Appointment> findByPatientOrderByCreatedAtDesc(User patient);
    List<Appointment> findByDoctorOrderByCreatedAtDesc(User doctor);
    List<Appointment> findByStatus(AppointmentStatus status);
}
