package ru.tentateursss.patientservice.dto;

import java.time.LocalDate;

public record PatientDto(
        Long id,
        String fullName,
        String phone,
        String email,
        LocalDate birthDate,
        LocalDate registrationDate,
        String medicalCardNumber,
        String notes,
        Long clinicId
) {
}