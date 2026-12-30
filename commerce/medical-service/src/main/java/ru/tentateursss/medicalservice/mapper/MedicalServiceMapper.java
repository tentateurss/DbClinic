package ru.tentateursss.medicalservice.mapper;

import lombok.experimental.UtilityClass;
import ru.tentateursss.medicalservice.dto.MedicalServiceDto;
import ru.tentateursss.medicalservice.dto.MedicalServiceInternalDto;
import ru.tentateursss.medicalservice.dto.NewMedicalServiceDto;
import ru.tentateursss.medicalservice.entity.MedicalService;

@UtilityClass
public class MedicalServiceMapper {

    public MedicalServiceDto toDto(MedicalService entity) {
        if (entity == null) {
            return null;
        }

        return new MedicalServiceDto(
                entity.getId(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getCost(),
                entity.getDurationMinutes(),
                entity.getClinicId()
        );
    }

    public MedicalService toEntity(NewMedicalServiceDto dto) {
        return MedicalService.builder()
                .title(dto.title())
                .description(dto.description())
                .cost(dto.cost())
                .durationMinutes(dto.durationMinutes())
                .clinicId(dto.clinicId())
                .build();
    }

    public void updateEntity(MedicalService entity,
                             NewMedicalServiceDto dto) {
        entity.setTitle(dto.title());
        entity.setDescription(dto.description());
        entity.setCost(dto.cost());
        entity.setDurationMinutes(dto.durationMinutes());
        entity.setClinicId(dto.clinicId());
    }

    public MedicalServiceInternalDto toInternalDto(MedicalService entity) {
        if (entity == null) {
            return null;
        }

        return new MedicalServiceInternalDto(
                entity.getId(),
                entity.getClinicId(),
                entity.getCost(),
                entity.getDurationMinutes()
        );
    }
}