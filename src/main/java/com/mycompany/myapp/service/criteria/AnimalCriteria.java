package com.mycompany.myapp.service.criteria;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.mycompany.myapp.domain.Animal} entity. This class is used
 * in {@link com.mycompany.myapp.web.rest.AnimalResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /animals?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class AnimalCriteria implements Serializable, Criteria {

    @Serial
    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter nom;

    private StringFilter espece;

    private StringFilter query;

    private LocalDateFilter dateNaissance;

    private DoubleFilter poids;

    private LongFilter clientId;

    private Boolean distinct;

    public AnimalCriteria() {}

    public AnimalCriteria(AnimalCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.nom = other.optionalNom().map(StringFilter::copy).orElse(null);
        this.espece = other.optionalEspece().map(StringFilter::copy).orElse(null);
        this.query = other.optionalQuery().map(StringFilter::copy).orElse(null);
        this.dateNaissance = other.optionalDateNaissance().map(LocalDateFilter::copy).orElse(null);
        this.poids = other.optionalPoids().map(DoubleFilter::copy).orElse(null);
        this.clientId = other.optionalClientId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public AnimalCriteria copy() {
        return new AnimalCriteria(this);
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

    public StringFilter getNom() {
        return nom;
    }

    public Optional<StringFilter> optionalNom() {
        return Optional.ofNullable(nom);
    }

    public StringFilter nom() {
        if (nom == null) {
            setNom(new StringFilter());
        }
        return nom;
    }

    public void setNom(StringFilter nom) {
        this.nom = nom;
    }

    public StringFilter getEspece() {
        return espece;
    }

    public Optional<StringFilter> optionalEspece() {
        return Optional.ofNullable(espece);
    }

    public StringFilter espece() {
        if (espece == null) {
            setEspece(new StringFilter());
        }
        return espece;
    }

    public void setEspece(StringFilter espece) {
        this.espece = espece;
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

    public LocalDateFilter getDateNaissance() {
        return dateNaissance;
    }

    public Optional<LocalDateFilter> optionalDateNaissance() {
        return Optional.ofNullable(dateNaissance);
    }

    public LocalDateFilter dateNaissance() {
        if (dateNaissance == null) {
            setDateNaissance(new LocalDateFilter());
        }
        return dateNaissance;
    }

    public void setDateNaissance(LocalDateFilter dateNaissance) {
        this.dateNaissance = dateNaissance;
    }

    public DoubleFilter getPoids() {
        return poids;
    }

    public Optional<DoubleFilter> optionalPoids() {
        return Optional.ofNullable(poids);
    }

    public DoubleFilter poids() {
        if (poids == null) {
            setPoids(new DoubleFilter());
        }
        return poids;
    }

    public void setPoids(DoubleFilter poids) {
        this.poids = poids;
    }

    public LongFilter getClientId() {
        return clientId;
    }

    public Optional<LongFilter> optionalClientId() {
        return Optional.ofNullable(clientId);
    }

    public LongFilter clientId() {
        if (clientId == null) {
            setClientId(new LongFilter());
        }
        return clientId;
    }

    public void setClientId(LongFilter clientId) {
        this.clientId = clientId;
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
        final AnimalCriteria that = (AnimalCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(nom, that.nom) &&
            Objects.equals(espece, that.espece) &&
            Objects.equals(query, that.query) &&
            Objects.equals(dateNaissance, that.dateNaissance) &&
            Objects.equals(poids, that.poids) &&
            Objects.equals(clientId, that.clientId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, nom, espece, query, dateNaissance, poids, clientId, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "AnimalCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalNom().map(f -> "nom=" + f + ", ").orElse("") +
            optionalEspece().map(f -> "espece=" + f + ", ").orElse("") +
            optionalQuery().map(f -> "query=" + f + ", ").orElse("") +
            optionalDateNaissance().map(f -> "dateNaissance=" + f + ", ").orElse("") +
            optionalPoids().map(f -> "poids=" + f + ", ").orElse("") +
            optionalClientId().map(f -> "clientId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
