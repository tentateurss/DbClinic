package ru.tentateursss.medicalservice.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import ru.tentateursss.medicalservice.entity.MedicalService;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class MedicalServiceRepositoryTest {

    @Autowired
    private MedicalServiceRepository medicalServiceRepository;

    @Autowired
    private TestEntityManager entityManager;

    private MedicalService therapist;
    private MedicalService bloodTest;
    private MedicalService neurologist;

    private final Pageable pageable = PageRequest.of(0, 20);

    @BeforeEach
    void setUp() {

        therapist = MedicalService.builder()
                .title("Therapist consultation")
                .description("Primary consultation")
                .cost(new BigDecimal("1500.50"))
                .durationMinutes(30)
                .clinicId(1L)
                .build();

        bloodTest = MedicalService.builder()
                .title("Blood test")
                .description("Laboratory analysis")
                .cost(new BigDecimal("800.00"))
                .durationMinutes(15)
                .clinicId(1L)
                .build();

        neurologist = MedicalService.builder()
                .title("Neurologist consultation")
                .description("Specialist consultation")
                .cost(new BigDecimal("3500.75"))
                .durationMinutes(60)
                .clinicId(2L)
                .build();

        medicalServiceRepository.saveAllAndFlush(
                List.of(therapist, bloodTest, neurologist));

        entityManager.clear();
    }

    @Test
    void findByClinicIdSuccess() {

        Page<MedicalService> result = medicalServiceRepository
                .findByClinicId(1L, pageable);

        assertEquals(2, result.getTotalElements());

        assertTrue(result.getContent().stream()
                .allMatch(service -> service.getClinicId().equals(1L)));
    }

    @Test
    void findByTitleContainingIgnoreCaseSuccess() {

        Page<MedicalService> result = medicalServiceRepository
                .findByTitleContainingIgnoreCase(
                        "CONSULTATION", pageable);

        assertEquals(2, result.getTotalElements());

        List<String> titles = result.getContent().stream()
                .map(MedicalService::getTitle)
                .toList();

        assertTrue(titles.contains("Therapist consultation"));
        assertTrue(titles.contains("Neurologist consultation"));
    }

    @Test
    void findByClinicIdAndTitleContainingIgnoreCaseSuccess() {

        Page<MedicalService> result = medicalServiceRepository
                .findByClinicIdAndTitleContainingIgnoreCase(
                        1L, "CONSULTATION", pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(therapist.getId(),
                result.getContent().getFirst().getId());
    }

    @Test
    void findByCostBetweenInclusiveBoundaries() {

        Page<MedicalService> result = medicalServiceRepository
                .findByCostBetween(
                        new BigDecimal("1500.50"),
                        new BigDecimal("3500.75"),
                        pageable);

        assertEquals(2, result.getTotalElements());

        List<Long> ids = result.getContent().stream()
                .map(MedicalService::getId)
                .toList();

        assertTrue(ids.contains(therapist.getId()));
        assertTrue(ids.contains(neurologist.getId()));
        assertFalse(ids.contains(bloodTest.getId()));
    }

    @Test
    void findByCostBetweenEqualBoundaries() {

        BigDecimal cost = new BigDecimal("800.00");

        Page<MedicalService> result = medicalServiceRepository
                .findByCostBetween(cost, cost, pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(bloodTest.getId(),
                result.getContent().getFirst().getId());
    }

    @Test
    void findByCostBetweenEmpty() {

        Page<MedicalService> result = medicalServiceRepository
                .findByCostBetween(
                        new BigDecimal("5000"),
                        new BigDecimal("10000"),
                        pageable);

        assertTrue(result.isEmpty());
        assertEquals(0, result.getTotalElements());
    }

    @Test
    void findByClinicIdWithPaginationAndSorting() {

        Pageable sortedPageable = PageRequest.of(
                0, 1, Sort.by(Sort.Direction.DESC, "cost"));

        Page<MedicalService> result = medicalServiceRepository
                .findByClinicId(1L, sortedPageable);

        assertEquals(2, result.getTotalElements());
        assertEquals(2, result.getTotalPages());
        assertEquals(1, result.getNumberOfElements());

        assertEquals(therapist.getId(),
                result.getContent().getFirst().getId());
    }

    @Test
    void existsByClinicIdTrue() {

        assertTrue(medicalServiceRepository.existsByClinicId(1L));
    }

    @Test
    void existsByClinicIdFalse() {

        assertFalse(medicalServiceRepository.existsByClinicId(999L));
    }

    @Test
    void countByClinicIdSuccess() {

        assertEquals(2L,
                medicalServiceRepository.countByClinicId(1L));

        assertEquals(1L,
                medicalServiceRepository.countByClinicId(2L));
    }

    @Test
    void countByClinicIdZero() {

        assertEquals(0L,
                medicalServiceRepository.countByClinicId(999L));
    }

    @Test
    void saveAndReadDecimalCost() {

        MedicalService result = medicalServiceRepository
                .findById(therapist.getId())
                .orElseThrow();

        assertEquals(new BigDecimal("1500.50"), result.getCost());
        assertEquals(2, result.getCost().scale());
    }
}