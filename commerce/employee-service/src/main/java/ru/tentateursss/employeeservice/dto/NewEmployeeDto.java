package ru.tentateursss.employeeservice.dto;

import jakarta.validation.constraints.*;
import ru.tentateursss.employeeservice.enums.EmployeeRole;

import java.time.LocalDate;

public record NewEmployeeDto(

        @NotBlank(message = "ФИО сотрудника не может быть пустым")
        @Size(max = 255)
        String fullName,

        @NotBlank(message = "Номер сотрудника не может быть пустым")
        @Pattern(regexp = "^\\+7\\d{10}$", message = "Номер телефона введен некорректно")
        String phone,

        @NotBlank(message = "Электронная почта сотрудника не может быть пустой")
        @Email(message = "Почта введена некорректно")
        @Size(max = 100)
        String email,

        @NotNull(message = "Дата устройства на работу должна быть указана")
        @PastOrPresent(message = "Дата устройства не может быть в будущем")
        LocalDate hireDate,

        @NotNull(message = "Роль должна быть указана")
        EmployeeRole role,

        @NotNull(message = "ID клиники обязателен")
        @Positive(message = "ID клиники должен быть положительным")
        Long clinicId,

        @Size(max = 255)
        String specialization,

        @Size(max = 255)
        String licenseNumber
) {
}
