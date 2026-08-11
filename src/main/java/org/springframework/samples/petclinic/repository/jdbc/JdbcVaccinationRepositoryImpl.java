package org.springframework.samples.petclinic.repository.jdbc;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.boot.sql.init.dependency.DependsOnDatabaseInitialization;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.orm.ObjectRetrievalFailureException;
import org.springframework.samples.petclinic.model.Pet;
import org.springframework.samples.petclinic.model.Vaccination;
import org.springframework.samples.petclinic.model.VaccineType;
import org.springframework.samples.petclinic.repository.VaccinationRepository;
import org.springframework.stereotype.Repository;

@DependsOnDatabaseInitialization
@Repository
@Profile("jdbc")
public class JdbcVaccinationRepositoryImpl implements VaccinationRepository {

    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;
    private final SimpleJdbcInsert insertVaccination;

    public JdbcVaccinationRepositoryImpl(DataSource dataSource) {
        this.namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(dataSource);
        this.insertVaccination = new SimpleJdbcInsert(dataSource)
            .withTableName("vaccinations")
            .usingGeneratedKeyColumns("id");
    }

    @Override
    public List<Vaccination> findByPetId(Integer petId) {
        Map<String, Object> params = new HashMap<>();
        params.put("id", petId);
        return this.namedParameterJdbcTemplate.query(
            "SELECT v.id, v.vaccination_date, v.next_due_date, v.pet_id, v.vaccine_type_id, "
                + "vt.name AS vaccine_type_name, vt.default_interval_months "
                + "FROM vaccinations v JOIN vaccine_types vt ON v.vaccine_type_id = vt.id WHERE v.pet_id=:id",
            params, new JdbcVaccinationRowMapper());
    }

    @Override
    public Collection<Vaccination> findByVaccineTypeId(Integer vaccineTypeId) throws DataAccessException {
        Map<String, Object> params = new HashMap<>();
        params.put("id", vaccineTypeId);
        return this.namedParameterJdbcTemplate.query(
            "SELECT v.id, v.vaccination_date, v.next_due_date, v.pet_id, v.vaccine_type_id, "
                + "vt.name AS vaccine_type_name, vt.default_interval_months "
                + "FROM vaccinations v JOIN vaccine_types vt ON v.vaccine_type_id = vt.id WHERE v.vaccine_type_id=:id",
            params, new JdbcVaccinationRowMapper());
    }

    @Override
    public Vaccination findById(int id) throws DataAccessException {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("id", id);
            return this.namedParameterJdbcTemplate.queryForObject(
                "SELECT v.id, v.vaccination_date, v.next_due_date, v.pet_id, v.vaccine_type_id, "
                    + "vt.name AS vaccine_type_name, vt.default_interval_months "
                    + "FROM vaccinations v JOIN vaccine_types vt ON v.vaccine_type_id = vt.id WHERE v.id=:id",
                params, new JdbcVaccinationRowMapper());
        } catch (EmptyResultDataAccessException ex) {
            throw new ObjectRetrievalFailureException(Vaccination.class, id);
        }
    }

    @Override
    public Collection<Vaccination> findAll() throws DataAccessException {
        Map<String, Object> params = new HashMap<>();
        return this.namedParameterJdbcTemplate.query(
            "SELECT v.id, v.vaccination_date, v.next_due_date, v.pet_id, v.vaccine_type_id, "
                + "vt.name AS vaccine_type_name, vt.default_interval_months "
                + "FROM vaccinations v JOIN vaccine_types vt ON v.vaccine_type_id = vt.id",
            params, new JdbcVaccinationRowMapper());
    }

    @Override
    public void save(Vaccination vaccination) throws DataAccessException {
        if (vaccination.isNew()) {
            Number newKey = this.insertVaccination.executeAndReturnKey(createParameterSource(vaccination));
            vaccination.setId(newKey.intValue());
        } else {
            this.namedParameterJdbcTemplate.update(
                "UPDATE vaccinations SET vaccination_date=:vaccination_date, next_due_date=:next_due_date, "
                    + "pet_id=:pet_id, vaccine_type_id=:vaccine_type_id WHERE id=:id",
                createParameterSource(vaccination));
        }
    }

    @Override
    public void delete(Vaccination vaccination) throws DataAccessException {
        Map<String, Object> params = new HashMap<>();
        params.put("id", vaccination.getId());
        this.namedParameterJdbcTemplate.update("DELETE FROM vaccinations WHERE id=:id", params);
    }

    private MapSqlParameterSource createParameterSource(Vaccination vaccination) {
        return new MapSqlParameterSource()
            .addValue("id", vaccination.getId())
            .addValue("vaccination_date", vaccination.getDate())
            .addValue("next_due_date", vaccination.getNextDueDate())
            .addValue("pet_id", vaccination.getPet().getId())
            .addValue("vaccine_type_id", vaccination.getVaccineType().getId());
    }

    private static class JdbcVaccinationRowMapper implements RowMapper<Vaccination> {
        @Override
        public Vaccination mapRow(ResultSet rs, int rowNum) throws SQLException {
            Vaccination vaccination = new Vaccination();
            vaccination.setId(rs.getInt("id"));
            if (rs.getDate("vaccination_date") != null) {
                vaccination.setDate(rs.getDate("vaccination_date").toLocalDate());
            }
            if (rs.getDate("next_due_date") != null) {
                vaccination.setNextDueDate(rs.getDate("next_due_date").toLocalDate());
            }
            Pet pet = new Pet();
            pet.setId(rs.getInt("pet_id"));
            vaccination.setPet(pet);
            VaccineType vaccineType = new VaccineType();
            vaccineType.setId(rs.getInt("vaccine_type_id"));
            vaccineType.setName(rs.getString("vaccine_type_name"));
            vaccineType.setDefaultIntervalMonths(rs.getInt("default_interval_months"));
            vaccination.setVaccineType(vaccineType);
            return vaccination;
        }
    }
}
