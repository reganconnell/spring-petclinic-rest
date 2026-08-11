package org.springframework.samples.petclinic.repository;

import java.util.Collection;
import org.springframework.dao.DataAccessException;
import org.springframework.samples.petclinic.model.VaccineType;

public interface VaccineTypeRepository {

    VaccineType findById(int id) throws DataAccessException;

    Collection<VaccineType> findAll() throws DataAccessException;

    void save(VaccineType vaccineType) throws DataAccessException;

    void delete(VaccineType vaccineType) throws DataAccessException;
}
