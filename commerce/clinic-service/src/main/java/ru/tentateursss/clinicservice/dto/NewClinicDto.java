package ru.tentateursss.clinicservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record NewClinicDto(
        @NotBlank(message = "Название не может быть пустым")
        String name,

        @NotBlank(message = "Адрес не может быть пустым")
        String address,

        @NotBlank(message = "Номер телефона клиники не может быть пустым")
        @Pattern(regexp = "^\\+7\\d{10}$", message = "Номер телефона введен некорректно")
        String phone,

        @NotBlank(message = "Электронная почта клиники не может быть пустой")
        @Email(message = "Почта введена некорректно")
        String email,

        @NotBlank(message = "ИНН не может быть пустым")
        @Pattern(regexp = "^\\d{12}$", message = "ИНН должен быть 12 символов")
        String inn
) {
}
