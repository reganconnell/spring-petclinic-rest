package org.springframework.samples.petclinic.repository.jpa;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.samples.petclinic.model.Vaccination;
import org.springframework.samples.petclinic.model.VaccineType;
import org.springframework.samples.petclinic.repository.VaccineTypeRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
@Profile("jpa")
public class JpaVaccineTypeRepositoryImpl implements VaccineTypeRepository {

    @PersistenceContext
    private EntityManager em;

    @Override
    public VaccineType findById(int id) {
        return this.em.find(VaccineType.class, id);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Collection<VaccineType> findAll() throws DataAccessException {
        return this.em.createQuery("SELECT vt FROM VaccineType vt").getResultList();
    }

    @Override
    public void save(VaccineType vaccineType) throws DataAccessException {
        if (vaccineType.getId() == null) {
            this.em.persist(vaccineType);
        } else {
            this.em.merge(vaccineType);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public void delete(VaccineType vaccineType) throws DataAccessException {
        Integer vaccineTypeId = vaccineType.getId();
        List<Vaccination> vaccinations = this.em.createQuery(
            "SELECT v FROM Vaccination v WHERE vaccineType.id=" + vaccineTypeId).getResultList();
        if (!vaccinations.isEmpty()) {
            throw new DataIntegrityViolationException("Vaccine type is in use and cannot be deleted");
        }
        this.em.remove(this.em.contains(vaccineType) ? vaccineType : this.em.merge(vaccineType));
    }
}
