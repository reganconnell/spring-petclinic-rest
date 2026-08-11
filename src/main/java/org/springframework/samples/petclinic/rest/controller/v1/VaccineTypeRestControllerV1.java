package org.springframework.samples.petclinic.rest.controller.v1;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.samples.petclinic.mapper.VaccineTypeMapper;
import org.springframework.samples.petclinic.model.VaccineType;
import org.springframework.samples.petclinic.rest.api.VaccinetypesApi;
import org.springframework.samples.petclinic.rest.dto.VaccineTypeDto;
import org.springframework.samples.petclinic.rest.dto.VaccineTypeFieldsDto;
import org.springframework.samples.petclinic.service.ClinicService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import jakarta.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;

@RestController
@CrossOrigin(exposedHeaders = "errors, content-type")
@RequestMapping("api")
public class VaccineTypeRestControllerV1 implements VaccinetypesApi {

    private final ClinicService clinicService;
    private final VaccineTypeMapper vaccineTypeMapper;

    public VaccineTypeRestControllerV1(ClinicService clinicService, VaccineTypeMapper vaccineTypeMapper) {
        this.clinicService = clinicService;
        this.vaccineTypeMapper = vaccineTypeMapper;
    }

    @PreAuthorize("hasAnyRole(@roles.OWNER_ADMIN, @roles.VET_ADMIN)")
    @Override
    public ResponseEntity<List<VaccineTypeDto>> listVaccineTypes() {
        List<VaccineType> vaccineTypes = new ArrayList<>(this.clinicService.findAllVaccineTypes());
        if (vaccineTypes.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(vaccineTypeMapper.toVaccineTypeDtos(vaccineTypes), HttpStatus.OK);
    }

    @PreAuthorize("hasAnyRole(@roles.OWNER_ADMIN, @roles.VET_ADMIN)")
    @Override
    public ResponseEntity<VaccineTypeDto> getVaccineType(Integer vaccineTypeId) {
        VaccineType vaccineType = this.clinicService.findVaccineTypeById(vaccineTypeId);
        if (vaccineType == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(vaccineTypeMapper.toVaccineTypeDto(vaccineType), HttpStatus.OK);
    }

    @PreAuthorize("hasRole(@roles.VET_ADMIN)")
    @Override
    public ResponseEntity<VaccineTypeDto> addVaccineType(VaccineTypeFieldsDto vaccineTypeFieldsDto) {
        HttpHeaders headers = new HttpHeaders();
        final VaccineType type = vaccineTypeMapper.toVaccineType(vaccineTypeFieldsDto);
        this.clinicService.saveVaccineType(type);
        headers.setLocation(UriComponentsBuilder.newInstance().path("/api/vaccinetypes/{id}").buildAndExpand(type.getId()).toUri());
        return new ResponseEntity<>(vaccineTypeMapper.toVaccineTypeDto(type), headers, HttpStatus.CREATED);
    }

    @PreAuthorize("hasRole(@roles.VET_ADMIN)")
    @Override
    public ResponseEntity<VaccineTypeDto> updateVaccineType(Integer vaccineTypeId, VaccineTypeDto vaccineTypeDto) {
        VaccineType current = this.clinicService.findVaccineTypeById(vaccineTypeId);
        if (current == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        current.setName(vaccineTypeDto.getName());
        current.setDefaultIntervalMonths(vaccineTypeDto.getDefaultIntervalMonths());
        this.clinicService.saveVaccineType(current);
        return new ResponseEntity<>(vaccineTypeMapper.toVaccineTypeDto(current), HttpStatus.NO_CONTENT);
    }

    @PreAuthorize("hasRole(@roles.VET_ADMIN)")
    @Transactional
    @Override
    public ResponseEntity<VaccineTypeDto> deleteVaccineType(Integer vaccineTypeId) {
        VaccineType vaccineType = this.clinicService.findVaccineTypeById(vaccineTypeId);
        if (vaccineType == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        if (!this.clinicService.findVaccinationsByVaccineTypeId(vaccineTypeId).isEmpty()) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        this.clinicService.deleteVaccineType(vaccineType);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
