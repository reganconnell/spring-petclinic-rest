package org.springframework.samples.petclinic.repository.springdatajpa;

import org.springframework.context.annotation.Profile;
import org.springframework.samples.petclinic.model.VaccineType;

@Profile("spring-data-jpa")
public interface VaccineTypeRepositoryOverride {
    void delete(VaccineType vaccineType);
}
