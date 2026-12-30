package ru.tentateursss.medicalservice.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ru.tentateursss.medicalservice.dto.MedicalServiceDto;
import ru.tentateursss.medicalservice.dto.MedicalServiceInternalDto;
import ru.tentateursss.medicalservice.dto.NewMedicalServiceDto;

import java.math.BigDecimal;

public interface MedicalServiceService {

    MedicalServiceDto createMedicalService(NewMedicalServiceDto dto);

    MedicalServiceDto updateMedicalService(Long id, NewMedicalServiceDto dto);

    void deleteMedicalService(Long id);

    MedicalServiceDto getMedicalServiceById(Long id);

    Page<MedicalServiceDto> getAllMedicalServices(Pageable pageable);

    Page<MedicalServiceDto> getMedicalServicesByClinicId(Long clinicId, Pageable pageable);

    Page<MedicalServiceDto> getMedicalServicesByTitle(String title, Pageable pageable);

    Page<MedicalServiceDto> getMedicalServicesByClinicIdAndTitle(Long clinicId, String title, Pageable pageable);

    Page<MedicalServiceDto> getMedicalServicesByCostBetween(BigDecimal minCost, BigDecimal maxCost, Pageable pageable);

    MedicalServiceInternalDto getInternalMedicalServiceById(Long id);

    boolean existsById(Long id);

    boolean existsByClinicId(Long clinicId);

    long countByClinicId(Long clinicId);
}