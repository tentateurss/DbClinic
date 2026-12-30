package ru.tentateursss.medicalservice.controller.publicapi;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;
import ru.tentateursss.medicalservice.dto.MedicalServiceDto;
import ru.tentateursss.medicalservice.service.MedicalServiceService;

import java.math.BigDecimal;
import java.util.Set;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/public/medical-services")
public class PublicMedicalServiceController {

    private final MedicalServiceService medicalServiceService;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id",
            "title",
            "cost",
            "durationMinutes",
            "clinicId"
    );

    @GetMapping("/{id}")
    public MedicalServiceDto getMedicalServiceById(@PathVariable Long id) {
        return medicalServiceService.getMedicalServiceById(id);
    }

    @GetMapping
    public Page<MedicalServiceDto> getAllMedicalServices(@PageableDefault(size = 20, sort = "title") Pageable pageable) {
        return medicalServiceService.getAllMedicalServices(sanitizePageable(pageable));
    }

    @GetMapping("/clinic/{clinicId}")
    public Page<MedicalServiceDto> getMedicalServicesByClinicId(@PathVariable Long clinicId,
                                                                @PageableDefault(size = 20, sort = "title")
                                                                Pageable pageable) {

        return medicalServiceService.getMedicalServicesByClinicId(clinicId, sanitizePageable(pageable));
    }

    @GetMapping("/search")
    public Page<MedicalServiceDto> getMedicalServicesByTitle(
            @RequestParam String title,
            @PageableDefault(size = 20, sort = "title")
            Pageable pageable) {

        return medicalServiceService.getMedicalServicesByTitle(title, sanitizePageable(pageable));
    }

    @GetMapping("/clinic/{clinicId}/search")
    public Page<MedicalServiceDto> getMedicalServicesByClinicIdAndTitle(
            @PathVariable Long clinicId,
            @RequestParam String title,
            @PageableDefault(size = 20, sort = "title")
            Pageable pageable) {

        return medicalServiceService.getMedicalServicesByClinicIdAndTitle(
                clinicId, title, sanitizePageable(pageable));
    }

    @GetMapping("/cost")
    public Page<MedicalServiceDto> getMedicalServicesByCostBetween(
            @RequestParam BigDecimal minCost,
            @RequestParam BigDecimal maxCost,
            @PageableDefault(size = 20, sort = "cost")
            Pageable pageable) {

        return medicalServiceService.getMedicalServicesByCostBetween(minCost, maxCost, sanitizePageable(pageable));
    }

    private Pageable sanitizePageable(Pageable pageable) {

        Sort sort = Sort.by(pageable.getSort().stream()
                .filter(order -> ALLOWED_SORT_FIELDS.contains(
                        order.getProperty()))
                .toList());

        if (sort.isUnsorted()) {
            sort = Sort.by("title");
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