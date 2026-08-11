package org.springframework.samples.petclinic.model;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * A vaccination administered to a pet.
 */
@Entity
@Table(name = "vaccinations")
public class Vaccination extends BaseEntity {

    @Column(name = "vaccination_date", columnDefinition = "DATE")
    private LocalDate date;

    @Column(name = "next_due_date", columnDefinition = "DATE")
    private LocalDate nextDueDate;

    @ManyToOne
    @JoinColumn(name = "pet_id")
    private Pet pet;

    @ManyToOne
    @JoinColumn(name = "vaccine_type_id")
    private VaccineType vaccineType;

    public Vaccination() {
        this.date = LocalDate.now();
    }

    public LocalDate getDate() {
        return this.date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalDate getNextDueDate() {
        return this.nextDueDate;
    }

    public void setNextDueDate(LocalDate nextDueDate) {
        this.nextDueDate = nextDueDate;
    }

    public Pet getPet() {
        return this.pet;
    }

    public void setPet(Pet pet) {
        this.pet = pet;
    }

    public VaccineType getVaccineType() {
        return this.vaccineType;
    }

    public void setVaccineType(VaccineType vaccineType) {
        this.vaccineType = vaccineType;
    }
}
