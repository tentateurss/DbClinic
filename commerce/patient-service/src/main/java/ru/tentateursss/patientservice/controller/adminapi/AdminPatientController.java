package ru.tentateursss.patientservice.controller.adminapi;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.tentateursss.patientservice.dto.NewPatientDto;
import ru.tentateursss.patientservice.dto.PatientDto;
import ru.tentateursss.patientservice.service.PatientService;

import java.util.Set;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/patients")
public class AdminPatientController {
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id",
            "fullName",
            "birthDate",
            "registrationDate",
            "clinicId"
    );

    private final PatientService patientService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PatientDto createPatient(@Valid @RequestBody NewPatientDto dto) {

        return patientService.createPatient(dto);
    }

    @PutMapping("/{patientId}")
    public PatientDto updatePatient(
            @PathVariable Long patientId,
            @Valid @RequestBody NewPatientDto dto) {

        return patientService.updatePatient(patientId, dto);
    }

    @DeleteMapping("/{patientId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePatient(@PathVariable Long patientId) {

        patientService.deletePatient(patientId);
    }

    @GetMapping("/{patientId}")
    public PatientDto getPatient(@PathVariable Long patientId) {

        return patientService.getPatientById(patientId);
    }

    @GetMapping
    public Page<PatientDto> getAllPatients(
            @PageableDefault(size = 20, sort = "fullName")
            Pageable pageable) {

        return patientService.getAllPatients(sanitizePageable(pageable));
    }

    @GetMapping("/clinic/{clinicId}")
    public Page<PatientDto> getPatientsByClinicId(
            @PathVariable Long clinicId,
            @PageableDefault(size = 20, sort = "fullName")
            Pageable pageable) {

        return patientService.getPatientsByClinicId(
                clinicId, sanitizePageable(pageable));
    }

    @GetMapping("/search")
    public Page<PatientDto> getPatientsByFullName(
            @RequestParam String fullName,
            @PageableDefault(size = 20, sort = "fullName")
            Pageable pageable) {

        return patientService.getPatientsByFullName(
                fullName, sanitizePageable(pageable));
    }

    @GetMapping("/phone")
    public PatientDto getPatientByPhone(@RequestParam String phone) {
        return patientService.getPatientByPhone(phone);
    }

    @GetMapping("/email")
    public PatientDto getPatientByEmail(@RequestParam String email) {
        return patientService.getPatientByEmail(email);
    }

    @GetMapping("/medical-card")
    public PatientDto getPatientByMedicalCardNumber(
            @RequestParam String medicalCardNumber) {

        return patientService.getPatientByMedicalCardNumber(medicalCardNumber);
    }

    private Pageable sanitizePageable(Pageable pageable) {

        Sort sort = Sort.by(pageable.getSort().stream()
                .filter(order -> ALLOWED_SORT_FIELDS.contains(order.getProperty()))
                .toList());

        if (sort.isUnsorted()) {
            sort = Sort.by("fullName");
        }

        if (sort.getOrderFor("id") == null) {
            sort = sort.and(Sort.by("id"));
        }

        return PageRequest.of(
                pageable.getPageNumber(),
                Math.min(pageable.getPageSize(), 100),
                sort
        );
    }
}