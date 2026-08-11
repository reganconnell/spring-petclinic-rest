package org.springframework.samples.petclinic.repository;

import java.util.Collection;
import java.util.List;
import org.springframework.dao.DataAccessException;
import org.springframework.samples.petclinic.model.Vaccination;

public interface VaccinationRepository {

    void save(Vaccination vaccination) throws DataAccessException;

    List<Vaccination> findByPetId(Integer petId);

    Collection<Vaccination> findByVaccineTypeId(Integer vaccineTypeId) throws DataAccessException;

    Vaccination findById(int id) throws DataAccessException;

    Collection<Vaccination> findAll() throws DataAccessException;

    void delete(Vaccination vaccination) throws DataAccessException;
}
