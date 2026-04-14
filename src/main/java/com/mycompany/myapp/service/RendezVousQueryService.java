package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.*; // for static metamodels
import com.mycompany.myapp.domain.RendezVous;
import com.mycompany.myapp.repository.RendezVousRepository;
import com.mycompany.myapp.service.criteria.RendezVousCriteria;
import jakarta.persistence.criteria.JoinType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link RendezVous} entities in the
 * database.
 * The main input is a {@link RendezVousCriteria} which gets converted to
 * {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link RendezVous} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class RendezVousQueryService extends QueryService<RendezVous> {

    private static final Logger LOG = LoggerFactory.getLogger(RendezVousQueryService.class);

    private final RendezVousRepository rendezVousRepository;

    public RendezVousQueryService(RendezVousRepository rendezVousRepository) {
        this.rendezVousRepository = rendezVousRepository;
    }

    /**
     * Return a {@link Page} of {@link RendezVous} which matches the criteria from
     * the database.
     * 
     * @param criteria The object which holds all the filters, which the entities
     *                 should match.
     * @param page     The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<RendezVous> findByCriteria(RendezVousCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<RendezVous> specification = createSpecification(criteria);
        return rendezVousRepository.findAll(specification, page);
    }

    /**
     * Return the number of matching entities in the database.
     * 
     * @param criteria The object which holds all the filters, which the entities
     *                 should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(RendezVousCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<RendezVous> specification = createSpecification(criteria);
        return rendezVousRepository.count(specification);
    }

    /**
     * Function to convert {@link RendezVousCriteria} to a {@link Specification}
     * 
     * @param criteria The object which holds all the filters, which the entities
     *                 should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<RendezVous> createSpecification(RendezVousCriteria criteria) {
        Specification<RendezVous> specification = Specification.unrestricted();
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct())
                            : Specification.unrestricted(),
                    buildRangeSpecification(criteria.getId(), RendezVous_.id),
                    buildRangeSpecification(criteria.getDate(), RendezVous_.date),
                    buildStringSpecification(criteria.getHeure(), RendezVous_.heure),
                    buildStringSpecification(criteria.getMotif(), RendezVous_.motif),
                    buildSpecification(criteria.getAnimalId(),
                            root -> root.join(RendezVous_.animal, JoinType.LEFT).get(Animal_.id)),
                    buildSpecification(criteria.getMedecinId(),
                            root -> root.join(RendezVous_.medecin, JoinType.LEFT).get(Medecin_.id)),
                    buildSpecification(criteria.getCliniqueId(),
                            root -> root.join(RendezVous_.clinique, JoinType.LEFT).get(Clinique_.id)));

            // Recherche globale (Pattern Specification JHipster avec Joins)
            if (criteria.getQuery() != null) {
                specification = specification.and(
                    Specification.where(buildStringSpecification(criteria.getQuery(), RendezVous_.motif))
                        .or(buildSpecification(criteria.getQuery(),
                             root -> root.join(RendezVous_.animal, JoinType.LEFT).get(Animal_.nom)))
                        .or(buildSpecification(criteria.getQuery(),
                             root -> root.join(RendezVous_.medecin, JoinType.LEFT).get(Medecin_.nom)))
                );
            }
        }
        return specification;
    }
}
