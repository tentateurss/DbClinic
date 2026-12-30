package ru.tentateursss.medicalservice.controller.publicapi;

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
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import ru.tentateursss.medicalservice.client.ClinicClient;
import ru.tentateursss.medicalservice.config.MedicalSecurityConfig;
import ru.tentateursss.medicalservice.dto.MedicalServiceDto;
import ru.tentateursss.medicalservice.service.MedicalServiceService;
import ru.tentateursss.shared.exception.NotFoundException;
import ru.tentateursss.shared.exception.ValidateException;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PublicMedicalServiceController.class)
@Import(MedicalSecurityConfig.class)
class PublicMedicalServiceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MedicalServiceService medicalServiceService;

    @MockBean
    private ClinicClient clinicClient;

    private MedicalServiceDto medicalServiceDto;
    private Page<MedicalServiceDto> medicalServicePage;

    private static final String BASE_URL =
            "/api/public/medical-services";

    @BeforeEach
    void setUp() {

        medicalServiceDto = new MedicalServiceDto(
                1L,
                "Therapist consultation",
                "Primary consultation",
                new BigDecimal("1500.50"),
                30,
                1L
        );

        medicalServicePage = new PageImpl<>(
                List.of(medicalServiceDto));
    }

    // GET BY ID

    @Test
    void getMedicalServiceByIdSuccess() throws Exception {

        when(medicalServiceService.getMedicalServiceById(1L))
                .thenReturn(medicalServiceDto);

        mockMvc.perform(get(BASE_URL + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title")
                        .value("Therapist consultation"))
                .andExpect(jsonPath("$.cost").value(1500.50))
                .andExpect(jsonPath("$.durationMinutes").value(30))
                .andExpect(jsonPath("$.clinicId").value(1));

        verify(medicalServiceService)
                .getMedicalServiceById(1L);
    }

    @Test
    void getMedicalServiceByIdNotFound() throws Exception {

        when(medicalServiceService.getMedicalServiceById(999L))
                .thenThrow(new NotFoundException(
                        "Медицинская услуга не найдена"));

        mockMvc.perform(get(BASE_URL + "/999"))
                .andExpect(status().isNotFound());
    }

    // GET ALL

    @Test
    void getAllMedicalServicesSuccess() throws Exception {

        when(medicalServiceService.getAllMedicalServices(
                any(Pageable.class)))
                .thenReturn(medicalServicePage);

        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(medicalServiceService)
                .getAllMedicalServices(any(Pageable.class));
    }

    // GET BY CLINIC

    @Test
    void getMedicalServicesByClinicIdSuccess() throws Exception {

        when(medicalServiceService.getMedicalServicesByClinicId(
                eq(1L), any(Pageable.class)))
                .thenReturn(medicalServicePage);

        mockMvc.perform(get(BASE_URL + "/clinic/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].clinicId").value(1));

        verify(medicalServiceService)
                .getMedicalServicesByClinicId(
                        eq(1L), any(Pageable.class));
    }

    // SEARCH BY TITLE

    @Test
    void getMedicalServicesByTitleSuccess() throws Exception {

        when(medicalServiceService.getMedicalServicesByTitle(
                eq("consultation"), any(Pageable.class)))
                .thenReturn(medicalServicePage);

        mockMvc.perform(get(BASE_URL + "/search")
                        .param("title", "consultation"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].title")
                        .value("Therapist consultation"));

        verify(medicalServiceService)
                .getMedicalServicesByTitle(
                        eq("consultation"), any(Pageable.class));
    }

    // SEARCH BY CLINIC AND TITLE

    @Test
    void getMedicalServicesByClinicIdAndTitleSuccess()
            throws Exception {

        when(medicalServiceService
                .getMedicalServicesByClinicIdAndTitle(
                        eq(1L),
                        eq("consultation"),
                        any(Pageable.class)))
                .thenReturn(medicalServicePage);

        mockMvc.perform(get(BASE_URL + "/clinic/1/search")
                        .param("title", "consultation"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].clinicId").value(1));

        verify(medicalServiceService)
                .getMedicalServicesByClinicIdAndTitle(
                        eq(1L),
                        eq("consultation"),
                        any(Pageable.class));
    }

    // COST FILTER

    @Test
    void getMedicalServicesByCostBetweenSuccess()
            throws Exception {

        BigDecimal minCost = new BigDecimal("1000");
        BigDecimal maxCost = new BigDecimal("2000");

        when(medicalServiceService.getMedicalServicesByCostBetween(
                eq(minCost),
                eq(maxCost),
                any(Pageable.class)))
                .thenReturn(medicalServicePage);

        mockMvc.perform(get(BASE_URL + "/cost")
                        .param("minCost", "1000")
                        .param("maxCost", "2000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].cost")
                        .value(1500.50));

        ArgumentCaptor<Pageable> captor =
                ArgumentCaptor.forClass(Pageable.class);

        verify(medicalServiceService)
                .getMedicalServicesByCostBetween(
                        eq(minCost),
                        eq(maxCost),
                        captor.capture());

        Pageable pageable = captor.getValue();

        assertEquals(
                Sort.by("cost").and(Sort.by("id")),
                pageable.getSort());
    }

    @Test
    void getMedicalServicesByCostBetweenInvalidRange()
            throws Exception {

        when(medicalServiceService.getMedicalServicesByCostBetween(
                eq(new BigDecimal("5000")),
                eq(new BigDecimal("1000")),
                any(Pageable.class)))
                .thenThrow(new ValidateException(
                        "Некорректный диапазон стоимости"));

        mockMvc.perform(get(BASE_URL + "/cost")
                        .param("minCost", "5000")
                        .param("maxCost", "1000"))
                .andExpect(status().isBadRequest());
    }

    // PAGINATION AND SORTING

    @Test
    void getAllMedicalServicesWithInvalidSortAndLargeSize()
            throws Exception {

        when(medicalServiceService.getAllMedicalServices(
                any(Pageable.class)))
                .thenReturn(medicalServicePage);

        mockMvc.perform(get(BASE_URL)
                        .param("page", "0")
                        .param("size", "1000")
                        .param("sort", "unknownField,desc"))
                .andExpect(status().isOk());

        ArgumentCaptor<Pageable> captor =
                ArgumentCaptor.forClass(Pageable.class);

        verify(medicalServiceService)
                .getAllMedicalServices(captor.capture());

        Pageable pageable = captor.getValue();

        assertEquals(100, pageable.getPageSize());
        assertEquals(0, pageable.getPageNumber());

        assertEquals(
                Sort.by("title").and(Sort.by("id")),
                pageable.getSort());

        assertNull(pageable.getSort()
                .getOrderFor("unknownField"));
    }

    @Test
    void getAllMedicalServicesWithAllowedSort()
            throws Exception {

        when(medicalServiceService.getAllMedicalServices(
                any(Pageable.class)))
                .thenReturn(medicalServicePage);

        mockMvc.perform(get(BASE_URL)
                        .param("page", "1")
                        .param("size", "10")
                        .param("sort", "cost,desc"))
                .andExpect(status().isOk());

        ArgumentCaptor<Pageable> captor =
                ArgumentCaptor.forClass(Pageable.class);

        verify(medicalServiceService)
                .getAllMedicalServices(captor.capture());

        Pageable pageable = captor.getValue();

        assertEquals(1, pageable.getPageNumber());
        assertEquals(10, pageable.getPageSize());

        assertEquals(
                Sort.by(Sort.Direction.DESC, "cost")
                        .and(Sort.by("id")),
                pageable.getSort());
    }

    // SECURITY

    @Test
    @WithMockUser(roles = "ADMIN")
    void publicApiDoesNotAllowPost() throws Exception {

        mockMvc.perform(post(BASE_URL))
                .andExpect(status().isForbidden());

        verifyNoInteractions(medicalServiceService);
    }
}