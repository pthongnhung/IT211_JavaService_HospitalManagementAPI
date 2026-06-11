package com.hospital.api.model.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentRequest {

    @NotNull(message = "Mã bác sĩ không được để trống")
    private Long doctorId;

    @NotNull(message = "Thời gian khám không được để trống")
    @Future(message = "Thời gian khám phải ở tương lai")
    private LocalDateTime timeSlot;

    private String symptomDescription;
}