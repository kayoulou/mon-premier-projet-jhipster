package com.mycompany.myapp.service.criteria;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.mycompany.myapp.domain.RendezVous} entity. This class is used
 * in {@link com.mycompany.myapp.web.rest.RendezVousResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /rendez-vous?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class RendezVousCriteria implements Serializable, Criteria {

    @Serial
    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private LocalDateFilter date;

    private StringFilter heure;

    private StringFilter motif;

    private LongFilter animalId;

    private LongFilter medecinId;

    private LongFilter cliniqueId;

    private StringFilter query;

    private Boolean distinct;

    public RendezVousCriteria() {}

    public RendezVousCriteria(RendezVousCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.date = other.optionalDate().map(LocalDateFilter::copy).orElse(null);
        this.heure = other.optionalHeure().map(StringFilter::copy).orElse(null);
        this.motif = other.optionalMotif().map(StringFilter::copy).orElse(null);
        this.animalId = other.optionalAnimalId().map(LongFilter::copy).orElse(null);
        this.medecinId = other.optionalMedecinId().map(LongFilter::copy).orElse(null);
        this.cliniqueId = other.optionalCliniqueId().map(LongFilter::copy).orElse(null);
        this.query = other.optionalQuery().map(StringFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public RendezVousCriteria copy() {
        return new RendezVousCriteria(this);
    }

    public LongFilter getId() {
        return id;
    }

    public Optional<LongFilter> optionalId() {
        return Optional.ofNullable(id);
    }

    public LongFilter id() {
        if (id == null) {
            setId(new LongFilter());
        }
        return id;
    }

    public void setId(LongFilter id) {
        this.id = id;
    }

    public LocalDateFilter getDate() {
        return date;
    }

    public Optional<LocalDateFilter> optionalDate() {
        return Optional.ofNullable(date);
    }

    public LocalDateFilter date() {
        if (date == null) {
            setDate(new LocalDateFilter());
        }
        return date;
    }

    public void setDate(LocalDateFilter date) {
        this.date = date;
    }

    public StringFilter getHeure() {
        return heure;
    }

    public Optional<StringFilter> optionalHeure() {
        return Optional.ofNullable(heure);
    }

    public StringFilter heure() {
        if (heure == null) {
            setHeure(new StringFilter());
        }
        return heure;
    }

    public void setHeure(StringFilter heure) {
        this.heure = heure;
    }

    public StringFilter getMotif() {
        return motif;
    }

    public Optional<StringFilter> optionalMotif() {
        return Optional.ofNullable(motif);
    }

    public StringFilter motif() {
        if (motif == null) {
            setMotif(new StringFilter());
        }
        return motif;
    }

    public void setMotif(StringFilter motif) {
        this.motif = motif;
    }

    public LongFilter getAnimalId() {
        return animalId;
    }

    public Optional<LongFilter> optionalAnimalId() {
        return Optional.ofNullable(animalId);
    }

    public LongFilter animalId() {
        if (animalId == null) {
            setAnimalId(new LongFilter());
        }
        return animalId;
    }

    public void setAnimalId(LongFilter animalId) {
        this.animalId = animalId;
    }

    public LongFilter getMedecinId() {
        return medecinId;
    }

    public Optional<LongFilter> optionalMedecinId() {
        return Optional.ofNullable(medecinId);
    }

    public LongFilter medecinId() {
        if (medecinId == null) {
            setMedecinId(new LongFilter());
        }
        return medecinId;
    }

    public void setMedecinId(LongFilter medecinId) {
        this.medecinId = medecinId;
    }

    public LongFilter getCliniqueId() {
        return cliniqueId;
    }

    public Optional<LongFilter> optionalCliniqueId() {
        return Optional.ofNullable(cliniqueId);
    }

    public LongFilter cliniqueId() {
        if (cliniqueId == null) {
            setCliniqueId(new LongFilter());
        }
        return cliniqueId;
    }

    public void setCliniqueId(LongFilter cliniqueId) {
        this.cliniqueId = cliniqueId;
    }

    public StringFilter getQuery() {
        return query;
    }

    public Optional<StringFilter> optionalQuery() {
        return Optional.ofNullable(query);
    }

    public StringFilter query() {
        if (query == null) {
            setQuery(new StringFilter());
        }
        return query;
    }

    public void setQuery(StringFilter query) {
        this.query = query;
    }

    public Boolean getDistinct() {
        return distinct;
    }

    public Optional<Boolean> optionalDistinct() {
        return Optional.ofNullable(distinct);
    }

    public Boolean distinct() {
        if (distinct == null) {
            setDistinct(true);
        }
        return distinct;
    }

    public void setDistinct(Boolean distinct) {
        this.distinct = distinct;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final RendezVousCriteria that = (RendezVousCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(date, that.date) &&
            Objects.equals(heure, that.heure) &&
            Objects.equals(motif, that.motif) &&
            Objects.equals(animalId, that.animalId) &&
            Objects.equals(medecinId, that.medecinId) &&
            Objects.equals(cliniqueId, that.cliniqueId) &&
            Objects.equals(query, that.query) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, date, heure, motif, animalId, medecinId, cliniqueId, query, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "RendezVousCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalDate().map(f -> "date=" + f + ", ").orElse("") +
            optionalHeure().map(f -> "heure=" + f + ", ").orElse("") +
            optionalMotif().map(f -> "motif=" + f + ", ").orElse("") +
            optionalAnimalId().map(f -> "animalId=" + f + ", ").orElse("") +
            optionalMedecinId().map(f -> "medecinId=" + f + ", ").orElse("") +
            optionalCliniqueId().map(f -> "cliniqueId=" + f + ", ").orElse("") +
            optionalQuery().map(f -> "query=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
