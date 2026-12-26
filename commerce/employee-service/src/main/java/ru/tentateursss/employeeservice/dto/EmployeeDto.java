package ru.tentateursss.employeeservice.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import ru.tentateursss.employeeservice.enums.EmployeeRole;

import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record EmployeeDto(
        Long id,
        String fullName,
        String phone,
        String email,
        LocalDate hireDate,
        EmployeeRole role,
        Long clinicId,
        String specialization,
        String licenseNumber
) {
}
