package org.springframework.samples.petclinic.rest.controller;

import org.springframework.samples.petclinic.rest.controller.v1.VaccinationRestControllerV1;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.samples.petclinic.mapper.VaccinationMapper;
import org.springframework.samples.petclinic.model.Pet;
import org.springframework.samples.petclinic.model.Vaccination;
import org.springframework.samples.petclinic.model.VaccineType;
import org.springframework.samples.petclinic.rest.advice.ExceptionControllerAdvice;
import org.springframework.samples.petclinic.service.ClinicService;
import org.springframework.samples.petclinic.service.clinicService.ApplicationTestConfig;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ContextConfiguration(classes = ApplicationTestConfig.class)
@WebAppConfiguration
class VaccinationRestControllerV1Tests {

    @Autowired
    private VaccinationRestControllerV1 vaccinationRestControllerV1;

    @Autowired
    private VaccinationMapper vaccinationMapper;

    @MockitoBean
    private ClinicService clinicService;

    private MockMvc mockMvc;
    private List<Vaccination> vaccinations;

    @BeforeEach
    void init() {
        this.mockMvc = MockMvcBuilders.standaloneSetup(vaccinationRestControllerV1)
            .setControllerAdvice(new ExceptionControllerAdvice())
            .build();
        vaccinations = new ArrayList<>();

        VaccineType vaccineType = new VaccineType();
        vaccineType.setId(1);
        vaccineType.setName("Rabies");
        vaccineType.setDefaultIntervalMonths(12);

        Pet pet = new Pet();
        pet.setId(7);
        pet.setName("Samantha");

        Vaccination vaccination = new Vaccination();
        vaccination.setId(1);
        vaccination.setDate(LocalDate.of(2024, 1, 15));
        vaccination.setNextDueDate(LocalDate.of(2025, 1, 15));
        vaccination.setPet(pet);
        vaccination.setVaccineType(vaccineType);
        vaccinations.add(vaccination);
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void testGetVaccinationSuccess() throws Exception {
        given(this.clinicService.findVaccinationById(1)).willReturn(vaccinations.get(0));
        this.mockMvc.perform(get("/api/vaccinations/1").accept(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.petId").value(7))
            .andExpect(jsonPath("$.vaccineType.name").value("Rabies"))
            .andExpect(jsonPath("$.status").exists());
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void testGetAllVaccinationsSuccess() throws Exception {
        given(this.clinicService.findAllVaccinations()).willReturn(vaccinations);
        this.mockMvc.perform(get("/api/vaccinations").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.[0].vaccineType.name").value("Rabies"));
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void testCreateVaccinationSuccess() throws Exception {
        Vaccination created = vaccinations.get(0);
        created.setId(null);
        given(this.clinicService.findVaccineTypeById(1)).willReturn(created.getVaccineType());
        ObjectMapper mapper = new ObjectMapper();
        String json = mapper.writeValueAsString(vaccinationMapper.toVaccinationDto(created));
        this.mockMvc.perform(post("/api/vaccinations")
                .content(json).accept(MediaType.APPLICATION_JSON_VALUE).contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(status().isCreated());
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void testDeleteVaccinationSuccess() throws Exception {
        given(this.clinicService.findVaccinationById(1)).willReturn(vaccinations.get(0));
        this.mockMvc.perform(delete("/api/vaccinations/1").accept(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(status().isNoContent());
    }
}
