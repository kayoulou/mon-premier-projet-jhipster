package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.Medecin;
import com.mycompany.myapp.repository.MedecinRepository;
import java.util.Optional;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.myapp.domain.Medecin}.
 */
@Service
@Transactional
public class MedecinService {

    private static final Logger LOG = LoggerFactory.getLogger(MedecinService.class);

    private final MedecinRepository medecinRepository;

    public MedecinService(MedecinRepository medecinRepository) {
        this.medecinRepository = medecinRepository;
    }

    /**
     * Save a medecin.
     *
     * @param medecin the entity to save.
     * @return the persisted entity.
     */
    public Medecin save(Medecin medecin) {
        LOG.debug("Request to save Medecin : {}", medecin);
        return medecinRepository.save(medecin);
    }

    /**
     * Update a medecin.
     *
     * @param medecin the entity to save.
     * @return the persisted entity.
     */
    public Medecin update(Medecin medecin) {
        LOG.debug("Request to update Medecin : {}", medecin);
        return medecinRepository.save(medecin);
    }

    /**
     * Partially update a medecin.
     *
     * @param medecin the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<Medecin> partialUpdate(Medecin medecin) {
        LOG.debug("Request to partially update Medecin : {}", medecin);

        return medecinRepository
            .findById(medecin.getId())
            .map(existingMedecin -> {
                updateIfPresent(existingMedecin::setNom, medecin.getNom());
                updateIfPresent(existingMedecin::setPrenom, medecin.getPrenom());
                updateIfPresent(existingMedecin::setSpecialite, medecin.getSpecialite());
                updateIfPresent(existingMedecin::setEmail, medecin.getEmail());

                return existingMedecin;
            })
            .map(medecinRepository::save);
    }

    /**
     * Get all the medecins with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<Medecin> findAllWithEagerRelationships(Pageable pageable) {
        return medecinRepository.findAllWithEagerRelationships(pageable);
    }

    /**
     * Get one medecin by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<Medecin> findOne(Long id) {
        LOG.debug("Request to get Medecin : {}", id);
        return medecinRepository.findOneWithEagerRelationships(id);
    }

    /**
     * Delete the medecin by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Medecin : {}", id);
        medecinRepository.deleteById(id);
    }

    private <T> void updateIfPresent(Consumer<T> setter, T value) {
        if (value != null) {
            setter.accept(value);
        }
    }
}
