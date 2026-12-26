package ru.tentateursss.employeeservice.controller.publicapi;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;
import ru.tentateursss.employeeservice.dto.DoctorDto;
import ru.tentateursss.employeeservice.service.DoctorService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/public/doctors")
public class PublicDoctorController {

    private final DoctorService doctorService;

    @GetMapping("/clinic/{clinicId}")
    public Page<DoctorDto> getDoctorsByClinicId(@PathVariable Long clinicId, @PageableDefault(size = 20) Pageable pageable) {

        Pageable safePageable = PageRequest.of(pageable.getPageNumber(), Math.min(pageable.getPageSize(), 100),
                Sort.by("fullName", "id")
        );

        return doctorService.getDoctorsByClinicId(clinicId, safePageable);
    }
}