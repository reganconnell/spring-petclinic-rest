package org.springframework.samples.petclinic.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.samples.petclinic.model.VaccineType;
import org.springframework.samples.petclinic.rest.dto.VaccineTypeDto;
import org.springframework.samples.petclinic.rest.dto.VaccineTypeFieldsDto;

import java.util.Collection;
import java.util.List;

@Mapper
public interface VaccineTypeMapper {

    VaccineType toVaccineType(VaccineTypeDto vaccineTypeDto);

    @Mapping(target = "id", ignore = true)
    VaccineType toVaccineType(VaccineTypeFieldsDto vaccineTypeFieldsDto);

    VaccineTypeDto toVaccineTypeDto(VaccineType vaccineType);

    VaccineTypeFieldsDto toVaccineTypeFieldsDto(VaccineType vaccineType);

    List<VaccineTypeDto> toVaccineTypeDtos(Collection<VaccineType> vaccineTypes);
}
