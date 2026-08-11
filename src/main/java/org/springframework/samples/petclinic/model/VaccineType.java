package org.springframework.samples.petclinic.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * A vaccine offered by the clinic (e.g. Rabies, DHPP).
 */
@Entity
@Table(name = "vaccine_types")
public class VaccineType extends NamedEntity {

    @NotNull
    @Min(1)
    @Column(name = "default_interval_months")
    private Integer defaultIntervalMonths;

    public Integer getDefaultIntervalMonths() {
        return this.defaultIntervalMonths;
    }

    public void setDefaultIntervalMonths(Integer defaultIntervalMonths) {
        this.defaultIntervalMonths = defaultIntervalMonths;
    }
}
