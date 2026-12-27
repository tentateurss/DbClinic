package ru.tentateursss.patientservice.controller.adminapi;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import ru.tentateursss.patientservice.client.ClinicClient;
import ru.tentateursss.patientservice.config.PatientSecurityConfig;
import ru.tentateursss.patientservice.dto.NewPatientDto;
import ru.tentateursss.patientservice.dto.PatientDto;
import ru.tentateursss.patientservice.service.PatientService;
import ru.tentateursss.shared.exception.NotFoundException;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminPatientController.class)
@Import(PatientSecurityConfig.class)
class AdminPatientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PatientService patientService;

    @MockBean
    private ClinicClient clinicClient;

    private NewPatientDto newPatientDto;
    private PatientDto patientDto;

    @BeforeEach
    void setUp() {
        newPatientDto = new NewPatientDto(
                "Ivanov Ivan Ivanovich",
                "+79001234567",
                "patient@example.com",
                LocalDate.of(1995, 5, 15),
                "Test patient",
                1L
        );

        patientDto = new PatientDto(
                1L,
                newPatientDto.fullName(),
                newPatientDto.phone(),
                newPatientDto.email(),
                newPatientDto.birthDate(),
                LocalDate.of(2026, 1, 1),
                "MC-001",
                newPatientDto.notes(),
                newPatientDto.clinicId()
        );
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createPatientSuccess() throws Exception {
        when(patientService.createPatient(any(NewPatientDto.class)))
                .thenReturn(patientDto);

        mockMvc.perform(post("/api/admin/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newPatientDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.fullName").value(patientDto.fullName()))
                .andExpect(jsonPath("$.medicalCardNumber").value("MC-001"))
                .andExpect(jsonPath("$.clinicId").value(1));

        verify(patientService).createPatient(newPatientDto);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createPatientWithInvalidDataReturnsBadRequest() throws Exception {
        NewPatientDto invalidDto = new NewPatientDto(
                "",
                "12345",
                "invalid-email",
                LocalDate.now().plusDays(1),
                null,
                -1L
        );

        mockMvc.perform(post("/api/admin/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDto)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(patientService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updatePatientSuccess() throws Exception {
        when(patientService.updatePatient(eq(1L), any(NewPatientDto.class)))
                .thenReturn(patientDto);

        mockMvc.perform(put("/api/admin/patients/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newPatientDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.medicalCardNumber").value("MC-001"));

        verify(patientService).updatePatient(1L, newPatientDto);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deletePatientSuccess() throws Exception {
        mockMvc.perform(delete("/api/admin/patients/1"))
                .andExpect(status().isNoContent());

        verify(patientService).deletePatient(1L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getPatientSuccess() throws Exception {
        when(patientService.getPatientById(1L))
                .thenReturn(patientDto);

        mockMvc.perform(get("/api/admin/patients/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.phone").value(patientDto.phone()))
                .andExpect(jsonPath("$.email").value(patientDto.email()));

        verify(patientService).getPatientById(1L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getPatientReturnsNotFound() throws Exception {
        when(patientService.getPatientById(999L))
                .thenThrow(new NotFoundException("Пациент не найден"));

        mockMvc.perform(get("/api/admin/patients/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("NOT_FOUND"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAllPatientsSuccess() throws Exception {
        when(patientService.getAllPatients(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(patientDto)));

        mockMvc.perform(get("/api/admin/patients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(1));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getPatientsByClinicIdSuccess() throws Exception {
        when(patientService.getPatientsByClinicId(
                eq(1L), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(patientDto)));

        mockMvc.perform(get("/api/admin/patients/clinic/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].clinicId").value(1));

        verify(patientService)
                .getPatientsByClinicId(eq(1L), any(Pageable.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getPatientsByFullNameSuccess() throws Exception {
        when(patientService.getPatientsByFullName(
                eq("ivanov"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(patientDto)));

        mockMvc.perform(get("/api/admin/patients/search")
                        .param("fullName", "ivanov"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].fullName")
                        .value(patientDto.fullName()));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getPatientByPhoneSuccess() throws Exception {
        when(patientService.getPatientByPhone(patientDto.phone()))
                .thenReturn(patientDto);

        mockMvc.perform(get("/api/admin/patients/phone")
                        .param("phone", patientDto.phone()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phone").value(patientDto.phone()));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getPatientByEmailSuccess() throws Exception {
        when(patientService.getPatientByEmail(patientDto.email()))
                .thenReturn(patientDto);

        mockMvc.perform(get("/api/admin/patients/email")
                        .param("email", patientDto.email()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(patientDto.email()));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getPatientByMedicalCardNumberSuccess() throws Exception {
        when(patientService.getPatientByMedicalCardNumber("MC-001"))
                .thenReturn(patientDto);

        mockMvc.perform(get("/api/admin/patients/medical-card")
                        .param("medicalCardNumber", "MC-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.medicalCardNumber").value("MC-001"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAllPatientsSanitizesPageable() throws Exception {
        when(patientService.getAllPatients(any(Pageable.class)))
                .thenReturn(Page.empty());

        mockMvc.perform(get("/api/admin/patients")
                        .param("page", "2")
                        .param("size", "500")
                        .param("sort", "password,desc"))
                .andExpect(status().isOk());

        ArgumentCaptor<Pageable> captor =
                ArgumentCaptor.forClass(Pageable.class);

        verify(patientService).getAllPatients(captor.capture());

        Pageable pageable = captor.getValue();

        assertEquals(2, pageable.getPageNumber());
        assertEquals(100, pageable.getPageSize());

        assertNull(pageable.getSort().getOrderFor("password"));

        assertEquals(
                Sort.by("fullName").and(Sort.by("id")),
                pageable.getSort()
        );
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAllPatientsPreservesAllowedSort() throws Exception {
        when(patientService.getAllPatients(any(Pageable.class)))
                .thenReturn(Page.empty());

        mockMvc.perform(get("/api/admin/patients")
                        .param("sort", "birthDate,desc"))
                .andExpect(status().isOk());

        ArgumentCaptor<Pageable> captor =
                ArgumentCaptor.forClass(Pageable.class);

        verify(patientService).getAllPatients(captor.capture());

        assertEquals(
                Sort.by(Sort.Direction.DESC, "birthDate")
                        .and(Sort.by("id")),
                captor.getValue().getSort()
        );
    }

    @Test
    void anonymousAccessReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/admin/patients"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(patientService);
    }

    @Test
    @WithMockUser(roles = "USER")
    void userAccessReturnsForbidden() throws Exception {
        mockMvc.perform(get("/api/admin/patients"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(patientService);
    }

    @Test
    @WithMockUser(roles = "SERVICE")
    void serviceAccessReturnsForbidden() throws Exception {
        mockMvc.perform(get("/api/admin/patients"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(patientService);
    }
}