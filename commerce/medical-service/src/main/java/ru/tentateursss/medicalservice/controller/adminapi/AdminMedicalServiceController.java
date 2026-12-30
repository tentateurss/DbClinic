package ru.tentateursss.medicalservice.controller.adminapi;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.tentateursss.medicalservice.dto.MedicalServiceDto;
import ru.tentateursss.medicalservice.dto.NewMedicalServiceDto;
import ru.tentateursss.medicalservice.service.MedicalServiceService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/medical-services")
public class AdminMedicalServiceController {

    private final MedicalServiceService medicalServiceService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MedicalServiceDto createMedicalService(
            @Valid @RequestBody NewMedicalServiceDto dto) {

        return medicalServiceService.createMedicalService(dto);
    }

    @PutMapping("/{id}")
    public MedicalServiceDto updateMedicalService(
            @PathVariable Long id,
            @Valid @RequestBody NewMedicalServiceDto dto) {

        return medicalServiceService.updateMedicalService(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMedicalService(@PathVariable Long id) {

        medicalServiceService.deleteMedicalService(id);
    }
}