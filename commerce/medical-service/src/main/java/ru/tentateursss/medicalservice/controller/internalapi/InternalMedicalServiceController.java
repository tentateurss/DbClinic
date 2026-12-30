package ru.tentateursss.medicalservice.controller.internalapi;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.tentateursss.medicalservice.dto.MedicalServiceInternalDto;
import ru.tentateursss.medicalservice.service.MedicalServiceService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/internal/medical-services")
public class InternalMedicalServiceController {

    private final MedicalServiceService medicalServiceService;

    @GetMapping("/{id}")
    public MedicalServiceInternalDto getInternalMedicalServiceById(@PathVariable Long id) {
        return medicalServiceService.getInternalMedicalServiceById(id);
    }

    @GetMapping("/{id}/exists")
    public boolean existsById(@PathVariable Long id) {
        return medicalServiceService.existsById(id);
    }

    @GetMapping("/clinic/{clinicId}/exists")
    public boolean existsByClinicId(@PathVariable Long clinicId) {
        return medicalServiceService.existsByClinicId(clinicId);
    }

    @GetMapping("/clinic/{clinicId}/count")
    public long countByClinicId(@PathVariable Long clinicId) {
        return medicalServiceService.countByClinicId(clinicId);
    }
}