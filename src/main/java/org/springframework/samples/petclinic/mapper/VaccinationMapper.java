package org.springframework.samples.petclinic.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.samples.petclinic.model.Vaccination;
import org.springframework.samples.petclinic.rest.dto.VaccinationDto;
import org.springframework.samples.petclinic.rest.dto.VaccinationFieldsDto;
import org.springframework.samples.petclinic.rest.dto.VaccinationStatusDto;

import java.time.LocalDate;
import java.util.Collection;

@Mapper(uses = VaccineTypeMapper.class)
public interface VaccinationMapper {

    @Mapping(source = "petId", target = "pet.id")
    @Mapping(target = "vaccineType", ignore = true)
    Vaccination toVaccination(VaccinationDto vaccinationDto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "pet", ignore = true)
    @Mapping(target = "vaccineType", ignore = true)
    Vaccination toVaccination(VaccinationFieldsDto vaccinationFieldsDto);

    @Mapping(source = "pet.id", target = "petId")
    @Mapping(target = "status", expression = "java(computeStatus(vaccination.getNextDueDate()))")
    VaccinationDto toVaccinationDto(Vaccination vaccination);

    Collection<VaccinationDto> toVaccinationsDto(Collection<Vaccination> vaccinations);

    default VaccinationStatusDto computeStatus(LocalDate nextDueDate) {
        if (nextDueDate == null) {
            return VaccinationStatusDto.UP_TO_DATE;
        }
        LocalDate today = LocalDate.now();
        if (nextDueDate.isBefore(today)) {
            return VaccinationStatusDto.OVERDUE;
        }
        if (!nextDueDate.isAfter(today.plusDays(30))) {
            return VaccinationStatusDto.DUE_SOON;
        }
        return VaccinationStatusDto.UP_TO_DATE;
    }
}
