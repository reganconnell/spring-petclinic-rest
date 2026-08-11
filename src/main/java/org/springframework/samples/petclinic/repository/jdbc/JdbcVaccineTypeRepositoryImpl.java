package org.springframework.samples.petclinic.repository.jdbc;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.boot.sql.init.dependency.DependsOnDatabaseInitialization;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.orm.ObjectRetrievalFailureException;
import org.springframework.samples.petclinic.model.VaccineType;
import org.springframework.samples.petclinic.repository.VaccineTypeRepository;
import org.springframework.stereotype.Repository;

@DependsOnDatabaseInitialization
@Repository
@Profile("jdbc")
public class JdbcVaccineTypeRepositoryImpl implements VaccineTypeRepository {

    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;
    private final SimpleJdbcInsert insertVaccineType;

    public JdbcVaccineTypeRepositoryImpl(DataSource dataSource) {
        this.namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(dataSource);
        this.insertVaccineType = new SimpleJdbcInsert(dataSource)
            .withTableName("vaccine_types")
            .usingGeneratedKeyColumns("id");
    }

    @Override
    public VaccineType findById(int id) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("id", id);
            return this.namedParameterJdbcTemplate.queryForObject(
                "SELECT id, name, default_interval_months AS defaultIntervalMonths FROM vaccine_types WHERE id= :id",
                params,
                BeanPropertyRowMapper.newInstance(VaccineType.class));
        } catch (EmptyResultDataAccessException ex) {
            throw new ObjectRetrievalFailureException(VaccineType.class, id);
        }
    }

    @Override
    public Collection<VaccineType> findAll() throws DataAccessException {
        Map<String, Object> params = new HashMap<>();
        return this.namedParameterJdbcTemplate.query(
            "SELECT id, name, default_interval_months AS defaultIntervalMonths FROM vaccine_types",
            params,
            BeanPropertyRowMapper.newInstance(VaccineType.class));
    }

    @Override
    public void save(VaccineType vaccineType) throws DataAccessException {
        if (vaccineType.isNew()) {
            Number newKey = this.insertVaccineType.executeAndReturnKey(createParameterSource(vaccineType));
            vaccineType.setId(newKey.intValue());
        } else {
            this.namedParameterJdbcTemplate.update(
                "UPDATE vaccine_types SET name=:name, default_interval_months=:default_interval_months WHERE id=:id",
                createParameterSource(vaccineType));
        }
    }

    @Override
    public void delete(VaccineType vaccineType) throws DataAccessException {
        Map<String, Object> params = new HashMap<>();
        params.put("id", vaccineType.getId());
        Integer count = this.namedParameterJdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM vaccinations WHERE vaccine_type_id=:id", params, Integer.class);
        if (count != null && count > 0) {
            throw new DataIntegrityViolationException("Vaccine type is in use and cannot be deleted");
        }
        this.namedParameterJdbcTemplate.update("DELETE FROM vaccine_types WHERE id=:id", params);
    }

    private MapSqlParameterSource createParameterSource(VaccineType vaccineType) {
        return new MapSqlParameterSource()
            .addValue("id", vaccineType.getId())
            .addValue("name", vaccineType.getName())
            .addValue("default_interval_months", vaccineType.getDefaultIntervalMonths());
    }
}
