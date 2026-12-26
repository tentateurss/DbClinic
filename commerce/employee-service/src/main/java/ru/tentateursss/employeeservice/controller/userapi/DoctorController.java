package ru.tentateursss.employeeservice.controller.userapi;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;
import ru.tentateursss.employeeservice.dto.DoctorDto;
import ru.tentateursss.employeeservice.service.DoctorService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import java.util.Set;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/user/doctors")
public class DoctorController {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id", "fullName", "clinicId", "specialization"
    );

    private final DoctorService doctorService;

    @GetMapping("/{doctorId}")
    public DoctorDto getDoctorById(@PathVariable Long doctorId) {
        return doctorService.getDoctorById(doctorId);
    }

    @GetMapping
    public Page<DoctorDto> getAllDoctors(
            @PageableDefault(size = 20, sort = "fullName")
            Pageable pageable) {

        return doctorService.getAllDoctors(sanitizePageable(pageable));
    }

    @GetMapping("/clinic/{clinicId}")
    public Page<DoctorDto> getDoctorsByClinicId(
            @PathVariable Long clinicId,
            @PageableDefault(size = 20, sort = "fullName")
            Pageable pageable) {

        return doctorService.getDoctorsByClinicId(clinicId, sanitizePageable(pageable));
    }

    @GetMapping("/specialization")
    public Page<DoctorDto> getDoctorsBySpecialization(
            @RequestParam String specialization,
            @PageableDefault(size = 20, sort = "fullName")
            Pageable pageable) {

        return doctorService.getDoctorsBySpecialization(specialization, sanitizePageable(pageable));
    }

    private Pageable sanitizePageable(Pageable pageable) {
        Sort sort = Sort.by(
                pageable.getSort().stream()
                        .filter(order -> ALLOWED_SORT_FIELDS
                                .contains(order.getProperty()))
                        .toList()
        );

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