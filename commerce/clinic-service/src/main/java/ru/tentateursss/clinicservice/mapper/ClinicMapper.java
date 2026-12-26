package ru.tentateursss.clinicservice.mapper;

import lombok.experimental.UtilityClass;
import ru.tentateursss.clinicservice.dto.ClinicDto;
import ru.tentateursss.clinicservice.dto.NewClinicDto;
import ru.tentateursss.clinicservice.entity.Clinic;

@UtilityClass
public class ClinicMapper {

    public ClinicDto toDto(Clinic clinic) {
        if (clinic == null) {
            return null;
        }

        return new ClinicDto(
                clinic.getId(),
                clinic.getClinicCode(),
                clinic.getName(),
                clinic.getAddress(),
                clinic.getPhone(),
                clinic.getEmail(),
                clinic.getInn(),
                clinic.getCreatedAt()
        );
    }

    public Clinic toEntity(NewClinicDto dto) {
        if (dto == null) {
            return null;
        }

        return Clinic.builder()
                .name(dto.name())
                .address(dto.address())
                .phone(dto.phone())
                .email(dto.email())
                .inn(dto.inn())
                .build();
    }

    public void updateEntity(Clinic clinic, NewClinicDto dto) {
        if (clinic == null || dto == null) {
            return;
        }

        clinic.setName(dto.name());
        clinic.setAddress(dto.address());
        clinic.setPhone(dto.phone());
        clinic.setEmail(dto.email());
        clinic.setInn(dto.inn());
    }
}
