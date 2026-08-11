package org.springframework.samples.petclinic.repository.springdatajpa;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.samples.petclinic.model.Vaccination;
import org.springframework.samples.petclinic.model.VaccineType;

import java.util.List;

@Profile("spring-data-jpa")
public class SpringDataVaccineTypeRepositoryImpl implements VaccineTypeRepositoryOverride {

    @PersistenceContext
    private EntityManager em;

    @Override
    @SuppressWarnings("unchecked")
    public void delete(VaccineType vaccineType) {
        Integer vaccineTypeId = vaccineType.getId();
        List<Vaccination> vaccinations = this.em.createQuery(
            "SELECT v FROM Vaccination v WHERE vaccineType.id=" + vaccineTypeId).getResultList();
        if (!vaccinations.isEmpty()) {
            throw new DataIntegrityViolationException("Vaccine type is in use and cannot be deleted");
        }
        this.em.createQuery("DELETE FROM VaccineType vt WHERE id=" + vaccineTypeId).executeUpdate();
        if (em.contains(vaccineType)) {
            em.remove(vaccineType);
        }
    }
}
