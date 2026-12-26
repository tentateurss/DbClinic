package ru.tentateursss.clinicservice.controller.internalapi;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.tentateursss.clinicservice.dto.ClinicDto;
import ru.tentateursss.clinicservice.service.ClinicService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/internal/clinics")
public class InternalClinicController {

    private final ClinicService clinicService;

    @GetMapping("/{clinicId}")
    public ClinicDto getClinic(@PathVariable Long clinicId) {
        return clinicService.getClinic(clinicId);
    }

    @GetMapping("/{clinicId}/exists")
    public boolean existsById(@PathVariable Long clinicId) {
        return clinicService.existsById(clinicId);
    }
}
