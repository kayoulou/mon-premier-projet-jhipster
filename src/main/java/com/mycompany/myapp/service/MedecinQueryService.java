package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.*; // for static metamodels
import com.mycompany.myapp.domain.Medecin;
import com.mycompany.myapp.repository.MedecinRepository;
import com.mycompany.myapp.service.criteria.MedecinCriteria;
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
 * Service for executing complex queries for {@link Medecin} entities in the
 * database.
 * The main input is a {@link MedecinCriteria} which gets converted to
 * {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link Medecin} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class MedecinQueryService extends QueryService<Medecin> {

    private static final Logger LOG = LoggerFactory.getLogger(MedecinQueryService.class);

    private final MedecinRepository medecinRepository;

    public MedecinQueryService(MedecinRepository medecinRepository) {
        this.medecinRepository = medecinRepository;
    }

    /**
     * Return a {@link Page} of {@link Medecin} which matches the criteria from the
     * database.
     * 
     * @param criteria The object which holds all the filters, which the entities
     *                 should match.
     * @param page     The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<Medecin> findByCriteria(MedecinCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Medecin> specification = createSpecification(criteria);
        return medecinRepository.findAll(specification, page);
    }

    /**
     * Return the number of matching entities in the database.
     * 
     * @param criteria The object which holds all the filters, which the entities
     *                 should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(MedecinCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Medecin> specification = createSpecification(criteria);
        return medecinRepository.count(specification);
    }

    /**
     * Function to convert {@link MedecinCriteria} to a {@link Specification}
     * 
     * @param criteria The object which holds all the filters, which the entities
     *                 should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Medecin> createSpecification(MedecinCriteria criteria) {
        Specification<Medecin> specification = Specification.unrestricted();
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct())
                            : Specification.unrestricted(),
                    buildRangeSpecification(criteria.getId(), Medecin_.id),
                    buildStringSpecification(criteria.getNom(), Medecin_.nom),
                    buildStringSpecification(criteria.getPrenom(), Medecin_.prenom),
                    buildStringSpecification(criteria.getSpecialite(), Medecin_.specialite),
                    buildStringSpecification(criteria.getEmail(), Medecin_.email),
                    buildSpecification(criteria.getCliniqueId(),
                            root -> root.join(Medecin_.clinique, JoinType.LEFT).get(Clinique_.id)));

            // Recherche globale (Pattern Specification JHipster)
            if (criteria.getQuery() != null) {
                specification = specification.and(
                    Specification.where(buildStringSpecification(criteria.getQuery(), Medecin_.nom))
                        .or(buildStringSpecification(criteria.getQuery(), Medecin_.prenom))
                        .or(buildStringSpecification(criteria.getQuery(), Medecin_.specialite))
                        .or(buildStringSpecification(criteria.getQuery(), Medecin_.email))
                );
            }
        }
        return specification;
    }
}
