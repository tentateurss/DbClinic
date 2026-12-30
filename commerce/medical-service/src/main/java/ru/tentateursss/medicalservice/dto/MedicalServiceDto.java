package ru.tentateursss.medicalservice.dto;

import java.math.BigDecimal;

public record MedicalServiceDto(
        Long id,
        String title,
        String description,
        BigDecimal cost,
        Integer durationMinutes,
        Long clinicId
) {
}