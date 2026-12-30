package ru.tentateursss.medicalservice.dto;

import java.math.BigDecimal;

public record MedicalServiceInternalDto(
        Long id,
        Long clinicId,
        BigDecimal cost,
        Integer durationMinutes
) {
}