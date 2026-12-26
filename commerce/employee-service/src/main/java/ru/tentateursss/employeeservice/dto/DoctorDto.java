package ru.tentateursss.employeeservice.dto;

public record DoctorDto(
        Long id,
        String fullName,
        Long clinicId,
        String specialization
) {
}