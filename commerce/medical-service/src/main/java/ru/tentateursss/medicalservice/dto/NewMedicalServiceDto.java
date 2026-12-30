package ru.tentateursss.medicalservice.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record NewMedicalServiceDto(

        @NotBlank
        @Size(max = 255)
        String title,

        @Size(max = 2000)
        String description,

        @NotNull
        @PositiveOrZero
        @Digits(integer = 10, fraction = 2)
        BigDecimal cost,

        @NotNull
        @Positive
        Integer durationMinutes,

        @NotNull
        @Positive
        Long clinicId

) {
}