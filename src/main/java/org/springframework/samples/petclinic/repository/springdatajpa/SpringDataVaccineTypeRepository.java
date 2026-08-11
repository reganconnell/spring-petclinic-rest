package org.springframework.samples.petclinic.repository.springdatajpa;

import org.springframework.context.annotation.Profile;
import org.springframework.data.repository.Repository;
import org.springframework.samples.petclinic.model.VaccineType;
import org.springframework.samples.petclinic.repository.VaccineTypeRepository;

@Profile("spring-data-jpa")
public interface SpringDataVaccineTypeRepository extends VaccineTypeRepository, Repository<VaccineType, Integer>, VaccineTypeRepositoryOverride {
}
