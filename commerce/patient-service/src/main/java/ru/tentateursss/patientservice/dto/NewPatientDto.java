package ru.tentateursss.patientservice.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record NewPatientDto(

        @NotBlank
        @Size(max = 255)
        String fullName,

        @NotBlank
        @Pattern(regexp = "^\\+7\\d{10}$")
        String phone,

        @NotBlank
        @Email
        @Size(max = 100)
        String email,

        @NotNull
        @Past
        LocalDate birthDate,

        @Size(max = 2000)
        String notes,

        @NotNull
        @Positive
        Long clinicId
) {
}