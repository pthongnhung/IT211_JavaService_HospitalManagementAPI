package com.hospital.api.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MedicalRecordUploadRequest {

    @NotNull(message = "Mã lịch khám không được để trống")
    private Long appointmentId;

    @NotBlank(message = "Chẩn đoán không được để trống")
    private String diagnosis;

    private String note;

    @NotNull(message = "File hồ sơ bệnh án không được để trống")
    private MultipartFile file;
}