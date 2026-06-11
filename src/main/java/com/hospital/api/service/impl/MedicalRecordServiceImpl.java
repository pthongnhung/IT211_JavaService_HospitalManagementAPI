package com.hospital.api.service.impl;

import com.hospital.api.exception.ConflictException;
import com.hospital.api.exception.ForbiddenException;
import com.hospital.api.exception.NotFoundException;
import com.hospital.api.model.dto.request.MedicalRecordUploadRequest;
import com.hospital.api.model.dto.response.MedicalRecordResponse;
import com.hospital.api.model.entity.Appointment;
import com.hospital.api.model.entity.MedicalRecord;
import com.hospital.api.model.entity.User;
import com.hospital.api.model.enums.AppointmentStatus;
import com.hospital.api.repository.AppointmentRepository;
import com.hospital.api.repository.MedicalRecordRepository;
import com.hospital.api.repository.UserRepository;
import com.hospital.api.service.MedicalRecordService;
import com.hospital.api.service.StorageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class MedicalRecordServiceImpl implements MedicalRecordService {
    private final MedicalRecordRepository medicalRecordRepository;
    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final StorageService storageService;

    public MedicalRecordServiceImpl(MedicalRecordRepository medicalRecordRepository,
                                    AppointmentRepository appointmentRepository,
                                    UserRepository userRepository,
                                    StorageService storageService) {
        this.medicalRecordRepository = medicalRecordRepository;
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
        this.storageService = storageService;
    }

    @Override
    public MedicalRecordResponse uploadRecord(MedicalRecordUploadRequest request, String username) {
        User doctor = userRepository.findByUsername(username).orElseThrow(() -> new NotFoundException("Không tìm thấy bác sĩ"));
        Appointment appointment = appointmentRepository.findById(request.getAppointmentId()).orElseThrow(() -> new NotFoundException("Không tìm thấy lịch khám"));
        if (!appointment.getDoctor().getId().equals(doctor.getId())) throw new ForbiddenException("Bác sĩ không được upload bệnh án cho lịch này");
        if (appointment.getStatus() != AppointmentStatus.APPROVED) throw new ConflictException("Chỉ được upload bệnh án cho lịch đã được phê duyệt");
        if (medicalRecordRepository.findByAppointment(appointment).isPresent()) throw new ConflictException("Lịch khám này đã có bệnh án");

        String fileUrl = storageService.upload(request.getFile());
        MedicalRecord record = new MedicalRecord();
        record.setAppointment(appointment);
        record.setDoctor(doctor);
        record.setDiagnosis(request.getDiagnosis());
        record.setNote(request.getNote());
        record.setFileUrl(fileUrl);
        record.setOriginalFileName(request.getFile().getOriginalFilename());

        appointment.setStatus(AppointmentStatus.COMPLETED);
        appointmentRepository.save(appointment);
        return MedicalRecordResponse.from(medicalRecordRepository.save(record));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MedicalRecordResponse> getPatientMedicalHistory(String username) {
        User patient = userRepository.findByUsername(username).orElseThrow(() -> new NotFoundException("Không tìm thấy bệnh nhân"));
        return medicalRecordRepository.findByAppointment_PatientOrderByCreatedAtDesc(patient)
                .stream()
                .map(MedicalRecordResponse::from)
                .toList();
    }
}
