package ru.tentateursss.patientservice.controller.internalapi;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.tentateursss.patientservice.dto.PatientInternalDto;
import ru.tentateursss.patientservice.service.PatientService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/internal/patients")
public class InternalPatientController {

    private final PatientService patientService;

    @GetMapping("/{patientId}")
    public PatientInternalDto getPatient(@PathVariable Long patientId) {

        return patientService.getInternalPatientById(patientId);
    }

    @GetMapping("/{patientId}/exists")
    public boolean existsById(@PathVariable Long patientId) {

        return patientService.existsById(patientId);
    }

    @GetMapping("/clinic/{clinicId}/exists")
    public boolean existsByClinicId(@PathVariable Long clinicId) {

        return patientService.existsByClinicId(clinicId);
    }

    @GetMapping("/clinic/{clinicId}/count")
    public long countByClinicId(@PathVariable Long clinicId) {

        return patientService.countByClinicId(clinicId);
    }
}