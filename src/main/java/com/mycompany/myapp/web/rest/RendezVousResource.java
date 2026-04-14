package com.mycompany.myapp.web.rest;

import com.mycompany.myapp.domain.RendezVous;
import com.mycompany.myapp.repository.RendezVousRepository;
import com.mycompany.myapp.service.RendezVousQueryService;
import com.mycompany.myapp.service.RendezVousService;
import com.mycompany.myapp.service.criteria.RendezVousCriteria;
import com.mycompany.myapp.web.rest.errors.BadRequestAlertException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.mycompany.myapp.domain.RendezVous}.
 */
@RestController
@RequestMapping("/api/rendez-vous")
public class RendezVousResource {

    private static final Logger LOG = LoggerFactory.getLogger(RendezVousResource.class);

    private static final String ENTITY_NAME = "rendezVous";

    @Value("${jhipster.clientApp.name:petclinicv2}")
    private String applicationName;

    private final RendezVousService rendezVousService;

    private final RendezVousRepository rendezVousRepository;

    private final RendezVousQueryService rendezVousQueryService;

    public RendezVousResource(
            RendezVousService rendezVousService,
            RendezVousRepository rendezVousRepository,
            RendezVousQueryService rendezVousQueryService) {
        this.rendezVousService = rendezVousService;
        this.rendezVousRepository = rendezVousRepository;
        this.rendezVousQueryService = rendezVousQueryService;
    }

    /**
     * {@code POST  /rendez-vous} : Create a new rendezVous.
     *
     * @param rendezVous the rendezVous to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with
     *         body the new rendezVous, or with status {@code 400 (Bad Request)} if
     *         the rendezVous has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<RendezVous> createRendezVous(@Valid @RequestBody RendezVous rendezVous)
            throws URISyntaxException {
        LOG.debug("REST request to save RendezVous : {}", rendezVous);
        if (rendezVous.getId() != null) {
            throw new BadRequestAlertException("A new rendezVous cannot already have an ID", ENTITY_NAME, "idexists");
        }
        if (rendezVous.getDate() != null) {
            java.time.LocalDate today = java.time.LocalDate.now();
            if (rendezVous.getDate().isBefore(today)) {
                throw new BadRequestAlertException("Un rendez-vous ne peut pas être dans le passé", ENTITY_NAME, "dateInPast");
            }
            if (rendezVous.getDate().isEqual(today) && rendezVous.getHeure() != null) {
                try {
                    java.time.LocalTime appointmentTime = java.time.LocalTime.parse(rendezVous.getHeure());
                    if (appointmentTime.isBefore(java.time.LocalTime.now().truncatedTo(java.time.temporal.ChronoUnit.MINUTES))) {
                        throw new BadRequestAlertException("L'heure du rendez-vous est déjà passée", ENTITY_NAME, "timeInPast");
                    }
                } catch (java.time.format.DateTimeParseException e) {
                    // Ignore
                }
            }
        }
        rendezVous = rendezVousService.save(rendezVous);
        return ResponseEntity.created(new URI("/api/rendez-vous/" + rendezVous.getId()))
                .headers(HeaderUtil.createEntityCreationAlert(applicationName, false, ENTITY_NAME,
                        rendezVous.getId().toString()))
                .body(rendezVous);
    }

    /**
     * {@code PUT  /rendez-vous/:id} : Updates an existing rendezVous.
     *
     * @param id         the id of the rendezVous to save.
     * @param rendezVous the rendezVous to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body
     *         the updated rendezVous,
     *         or with status {@code 400 (Bad Request)} if the rendezVous is not
     *         valid,
     *         or with status {@code 500 (Internal Server Error)} if the rendezVous
     *         couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<RendezVous> updateRendezVous(
            @PathVariable(value = "id", required = false) final Long id,
            @Valid @RequestBody RendezVous rendezVous) throws URISyntaxException {
        LOG.debug("REST request to update RendezVous : {}, {}", id, rendezVous);
        if (rendezVous.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, rendezVous.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!rendezVousRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        if (rendezVous.getDate() != null) {
            java.time.LocalDate today = java.time.LocalDate.now();
            if (rendezVous.getDate().isBefore(today)) {
                throw new BadRequestAlertException("Un rendez-vous ne peut pas être dans le passé", ENTITY_NAME, "dateInPast");
            }
            if (rendezVous.getDate().isEqual(today) && rendezVous.getHeure() != null) {
                try {
                    java.time.LocalTime appointmentTime = java.time.LocalTime.parse(rendezVous.getHeure());
                    if (appointmentTime.isBefore(java.time.LocalTime.now().truncatedTo(java.time.temporal.ChronoUnit.MINUTES))) {
                        throw new BadRequestAlertException("L'heure du rendez-vous est déjà passée", ENTITY_NAME, "timeInPast");
                    }
                } catch (java.time.format.DateTimeParseException e) {
                    // Ignore
                }
            }
        }

        rendezVous = rendezVousService.update(rendezVous);
        return ResponseEntity.ok()
                .headers(HeaderUtil.createEntityUpdateAlert(applicationName, false, ENTITY_NAME,
                        rendezVous.getId().toString()))
                .body(rendezVous);
    }

    /**
     * {@code PATCH  /rendez-vous/:id} : Partial updates given fields of an existing
     * rendezVous, field will ignore if it is null
     *
     * @param id         the id of the rendezVous to save.
     * @param rendezVous the rendezVous to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body
     *         the updated rendezVous,
     *         or with status {@code 400 (Bad Request)} if the rendezVous is not
     *         valid,
     *         or with status {@code 404 (Not Found)} if the rendezVous is not
     *         found,
     *         or with status {@code 500 (Internal Server Error)} if the rendezVous
     *         couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<RendezVous> partialUpdateRendezVous(
            @PathVariable(value = "id", required = false) final Long id,
            @NotNull @RequestBody RendezVous rendezVous) throws URISyntaxException {
        LOG.debug("REST request to partial update RendezVous partially : {}, {}", id, rendezVous);
        if (rendezVous.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, rendezVous.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!rendezVousRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<RendezVous> result = rendezVousService.partialUpdate(rendezVous);
        if (result.isPresent()) {
            RendezVous updated = result.get();
            if (updated.getDate() != null) {
                java.time.LocalDate today = java.time.LocalDate.now();
                if (updated.getDate().isBefore(today)) {
                    throw new BadRequestAlertException("Un rendez-vous ne peut pas être dans le passé", ENTITY_NAME, "dateInPast");
                }
                if (updated.getDate().isEqual(today) && updated.getHeure() != null) {
                    try {
                        java.time.LocalTime appointmentTime = java.time.LocalTime.parse(updated.getHeure());
                        if (appointmentTime.isBefore(java.time.LocalTime.now().truncatedTo(java.time.temporal.ChronoUnit.MINUTES))) {
                            throw new BadRequestAlertException("L'heure du rendez-vous est déjà passée", ENTITY_NAME, "timeInPast");
                        }
                    } catch (java.time.format.DateTimeParseException e) {
                        // Ignore
                    }
                }
            }
        }

        return ResponseUtil.wrapOrNotFound(
                result,
                HeaderUtil.createEntityUpdateAlert(applicationName, false, ENTITY_NAME, rendezVous.getId().toString()));
    }

    /**
     * {@code GET  /rendez-vous} : get all the Rendez Vous.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list
     *         of Rendez Vous in body.
     */
    @GetMapping("")
    public ResponseEntity<List<RendezVous>> getAllRendezVouses(
            RendezVousCriteria criteria,
            @org.springdoc.core.annotations.ParameterObject Pageable pageable) {
        LOG.debug("REST request to get RendezVouses by criteria: {}", criteria);

        Page<RendezVous> page = rendezVousQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil
                .generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /rendez-vous/count} : count all the rendezVouses.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count
     *         in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countRendezVouses(RendezVousCriteria criteria) {
        LOG.debug("REST request to count RendezVouses by criteria: {}", criteria);
        return ResponseEntity.ok().body(rendezVousQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /rendez-vous/:id} : get the "id" rendezVous.
     *
     * @param id the id of the rendezVous to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body
     *         the rendezVous, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<RendezVous> getRendezVous(@PathVariable("id") Long id) {
        LOG.debug("REST request to get RendezVous : {}", id);
        Optional<RendezVous> rendezVous = rendezVousService.findOne(id);
        return ResponseUtil.wrapOrNotFound(rendezVous);
    }

    /**
     * {@code DELETE  /rendez-vous/:id} : delete the "id" rendezVous.
     *
     * @param id the id of the rendezVous to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRendezVous(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete RendezVous : {}", id);
        rendezVousService.delete(id);
        return ResponseEntity.noContent()
                .headers(HeaderUtil.createEntityDeletionAlert(applicationName, false, ENTITY_NAME, id.toString()))
                .build();
    }

}
