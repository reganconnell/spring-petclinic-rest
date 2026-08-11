package org.springframework.samples.petclinic.rest.controller;

import org.springframework.samples.petclinic.rest.controller.v1.VaccineTypeRestControllerV1;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.samples.petclinic.mapper.VaccineTypeMapper;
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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ContextConfiguration(classes = ApplicationTestConfig.class)
@WebAppConfiguration
class VaccineTypeRestControllerV1Tests {

    @Autowired
    private VaccineTypeRestControllerV1 vaccineTypeRestControllerV1;

    @Autowired
    private VaccineTypeMapper vaccineTypeMapper;

    @MockitoBean
    private ClinicService clinicService;

    private MockMvc mockMvc;
    private List<VaccineType> vaccineTypes;

    @BeforeEach
    void init() {
        this.mockMvc = MockMvcBuilders.standaloneSetup(vaccineTypeRestControllerV1)
            .setControllerAdvice(new ExceptionControllerAdvice())
            .build();
        vaccineTypes = new ArrayList<>();

        VaccineType rabies = new VaccineType();
        rabies.setId(1);
        rabies.setName("Rabies");
        rabies.setDefaultIntervalMonths(12);
        vaccineTypes.add(rabies);

        VaccineType dhpp = new VaccineType();
        dhpp.setId(2);
        dhpp.setName("DHPP");
        dhpp.setDefaultIntervalMonths(12);
        vaccineTypes.add(dhpp);
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void testGetVaccineTypeSuccess() throws Exception {
        given(this.clinicService.findVaccineTypeById(1)).willReturn(vaccineTypes.get(0));
        this.mockMvc.perform(get("/api/vaccinetypes/1").accept(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.name").value("Rabies"))
            .andExpect(jsonPath("$.defaultIntervalMonths").value(12));
    }

    @Test
    @WithMockUser(roles = "VET_ADMIN")
    void testGetAllVaccineTypesSuccess() throws Exception {
        given(this.clinicService.findAllVaccineTypes()).willReturn(vaccineTypes);
        this.mockMvc.perform(get("/api/vaccinetypes").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.[0].name").value("Rabies"))
            .andExpect(jsonPath("$.[1].name").value("DHPP"));
    }

    @Test
    @WithMockUser(roles = "VET_ADMIN")
    void testCreateVaccineTypeSuccess() throws Exception {
        VaccineType created = vaccineTypes.get(0);
        created.setId(null);
        ObjectMapper mapper = new ObjectMapper();
        String json = mapper.writeValueAsString(vaccineTypeMapper.toVaccineTypeFieldsDto(created));
        this.mockMvc.perform(post("/api/vaccinetypes")
                .content(json).accept(MediaType.APPLICATION_JSON_VALUE).contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(status().isCreated());
    }

    @Test
    @WithMockUser(roles = "VET_ADMIN")
    void testDeleteVaccineTypeInUseFails() throws Exception {
        given(this.clinicService.findVaccineTypeById(1)).willReturn(vaccineTypes.get(0));
        given(this.clinicService.findVaccinationsByVaccineTypeId(1))
            .willReturn(Collections.singletonList(new org.springframework.samples.petclinic.model.Vaccination()));
        this.mockMvc.perform(delete("/api/vaccinetypes/1").accept(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "VET_ADMIN")
    void testDeleteVaccineTypeSuccess() throws Exception {
        given(this.clinicService.findVaccineTypeById(2)).willReturn(vaccineTypes.get(1));
        given(this.clinicService.findVaccinationsByVaccineTypeId(2)).willReturn(Collections.emptyList());
        this.mockMvc.perform(delete("/api/vaccinetypes/2").accept(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(status().isNoContent());
    }
}
