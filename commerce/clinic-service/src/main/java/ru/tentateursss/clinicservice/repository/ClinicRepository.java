package ru.tentateursss.clinicservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.tentateursss.clinicservice.entity.Clinic;

import java.util.Optional;

@Repository
public interface ClinicRepository extends JpaRepository<Clinic, Long> {

    Optional<Clinic> findById(Long id);

    void deleteById(Long id);

    boolean existsById(Long clinicId);

    boolean existsByInn(String inn);
}
