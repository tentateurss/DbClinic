package ru.tentateursss.clinicservice.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import ru.tentateursss.clinicservice.entity.Clinic;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest(properties = {
        "spring.cloud.config.enabled=false",
        "spring.cloud.discovery.enabled=false",
        "eureka.client.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.default_schema=PUBLIC",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect"
})
class ClinicRepositoryTest {

    @Autowired
    private ClinicRepository clinicRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Clinic clinic;

    @BeforeEach
    void setUp() {
        clinic = Clinic.builder()
                .clinicCode("TC-1")
                .name("Test Clinic")
                .address("Test Street 1")
                .phone("+78008008080")
                .email("info@clinic.ru")
                .inn("123456789012")
                .build();
    }

    @Test
    void saveClinicTest() {
        Clinic saved = clinicRepository.saveAndFlush(clinic);
        Long id = saved.getId();
        assertNotNull(id);
        entityManager.clear();

        Clinic found = clinicRepository.findById(id).orElseThrow();
        assertEquals("Test Clinic", found.getName());
        assertNotNull(found.getCreatedAt());
    }

    @Test
    void updateClinicTest() {
        Clinic saved = clinicRepository.saveAndFlush(clinic);
        saved.setName("Updated Clinic");
        clinicRepository.saveAndFlush(saved);
        Long id = saved.getId();
        entityManager.clear();

        Clinic found = clinicRepository.findById(id).orElseThrow();
        assertEquals("Updated Clinic", found.getName());
        assertEquals("TC-1", found.getClinicCode());
    }

    @Test
    void deleteClinicTest() {
        Long id = clinicRepository.saveAndFlush(clinic).getId();
        clinicRepository.deleteById(id);
        clinicRepository.flush();
        entityManager.clear();

        assertFalse(clinicRepository.existsById(id));
    }

    @Test
    void existsByInnTest() {
        clinicRepository.saveAndFlush(clinic);

        assertTrue(clinicRepository.existsByInn("123456789012"));
        assertFalse(clinicRepository.existsByInn("999999999999"));
    }

    @Test
    void duplicateInnViolatesUniqueConstraint() {
        clinicRepository.saveAndFlush(clinic);
        Clinic duplicate = Clinic.builder()
                .clinicCode("SC-2")
                .name("Second Clinic")
                .address("Test Street 2")
                .phone("+78008008081")
                .email("second@clinic.ru")
                .inn("123456789012")
                .build();

        assertThrows(DataIntegrityViolationException.class,
                () -> clinicRepository.saveAndFlush(duplicate));
    }
}
