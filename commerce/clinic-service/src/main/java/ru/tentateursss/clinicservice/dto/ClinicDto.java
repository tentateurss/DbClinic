package ru.tentateursss.clinicservice.dto;

import java.time.LocalDateTime;

public record ClinicDto(
        Long id,
        String clinicCode,
        String name,
        String address,
        String phone,
        String email,
        String inn,
        LocalDateTime createdAt
) {
}
