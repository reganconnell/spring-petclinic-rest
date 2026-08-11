package org.springframework.samples.petclinic.repository.jpa;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.DataAccessException;
import org.springframework.samples.petclinic.model.Vaccination;
import org.springframework.samples.petclinic.repository.VaccinationRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
@Profile("jpa")
public class JpaVaccinationRepositoryImpl implements VaccinationRepository {

    @PersistenceContext
    private EntityManager em;

    @Override
    public void save(Vaccination vaccination) {
        if (vaccination.getId() == null) {
            this.em.persist(vaccination);
        } else {
            this.em.merge(vaccination);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Vaccination> findByPetId(Integer petId) {
        Query query = this.em.createQuery("SELECT v FROM Vaccination v where v.pet.id= :id");
        query.setParameter("id", petId);
        return query.getResultList();
    }

    @Override
    @SuppressWarnings("unchecked")
    public Collection<Vaccination> findByVaccineTypeId(Integer vaccineTypeId) throws DataAccessException {
        Query query = this.em.createQuery("SELECT v FROM Vaccination v where v.vaccineType.id= :id");
        query.setParameter("id", vaccineTypeId);
        return query.getResultList();
    }

    @Override
    public Vaccination findById(int id) throws DataAccessException {
        return this.em.find(Vaccination.class, id);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Collection<Vaccination> findAll() throws DataAccessException {
        return this.em.createQuery("SELECT v FROM Vaccination v").getResultList();
    }

    @Override
    public void delete(Vaccination vaccination) throws DataAccessException {
        this.em.remove(this.em.contains(vaccination) ? vaccination : this.em.merge(vaccination));
    }
}
