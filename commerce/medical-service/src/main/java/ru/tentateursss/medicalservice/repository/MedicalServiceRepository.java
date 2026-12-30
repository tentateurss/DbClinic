package ru.tentateursss.medicalservice.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.tentateursss.medicalservice.entity.MedicalService;

import java.math.BigDecimal;

public interface MedicalServiceRepository extends JpaRepository<MedicalService, Long> {

    Page<MedicalService> findByClinicId(Long clinicId, Pageable pageable);

    Page<MedicalService> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    Page<MedicalService> findByClinicIdAndTitleContainingIgnoreCase(Long clinicId, String title, Pageable pageable);

    Page<MedicalService> findByCostBetween(BigDecimal minCost, BigDecimal maxCost, Pageable pageable);

    boolean existsByClinicId(Long clinicId);

    long countByClinicId(Long clinicId);
}