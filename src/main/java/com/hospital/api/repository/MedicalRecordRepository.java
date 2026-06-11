package com.hospital.api.repository;

import com.hospital.api.model.entity.Appointment;
import com.hospital.api.model.entity.MedicalRecord;
import com.hospital.api.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {
    Optional<MedicalRecord> findByAppointment(Appointment appointment);
    List<MedicalRecord> findByAppointment_PatientOrderByCreatedAtDesc(User patient);
}
