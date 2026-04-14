package com.mycompany.myapp.web.rest;

import com.mycompany.myapp.domain.Clinique;
import com.mycompany.myapp.repository.CliniqueRepository;
import com.mycompany.myapp.service.CliniqueQueryService;
import com.mycompany.myapp.service.CliniqueService;
import com.mycompany.myapp.service.criteria.CliniqueCriteria;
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
 * REST controller for managing {@link com.mycompany.myapp.domain.Clinique}.
 */
@RestController
@RequestMapping("/api/cliniques")
public class CliniqueResource {

    private static final Logger LOG = LoggerFactory.getLogger(CliniqueResource.class);

    private static final String ENTITY_NAME = "clinique";

    @Value("${jhipster.clientApp.name:petclinicv2}")
    private String applicationName;

    private final CliniqueService cliniqueService;

    private final CliniqueRepository cliniqueRepository;

    private final CliniqueQueryService cliniqueQueryService;

    public CliniqueResource(
            CliniqueService cliniqueService,
            CliniqueRepository cliniqueRepository,
            CliniqueQueryService cliniqueQueryService) {
        this.cliniqueService = cliniqueService;
        this.cliniqueRepository = cliniqueRepository;
        this.cliniqueQueryService = cliniqueQueryService;
    }

    /**
     * {@code POST  /cliniques} : Create a new clinique.
     *
     * @param clinique the clinique to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with
     *         body the new clinique, or with status {@code 400 (Bad Request)} if
     *         the clinique has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<Clinique> createClinique(@Valid @RequestBody Clinique clinique) throws URISyntaxException {
        LOG.debug("REST request to save Clinique : {}", clinique);
        if (clinique.getId() != null) {
            throw new BadRequestAlertException("A new clinique cannot already have an ID", ENTITY_NAME, "idexists");
        }
        clinique = cliniqueService.save(clinique);
        return ResponseEntity.created(new URI("/api/cliniques/" + clinique.getId()))
                .headers(HeaderUtil.createEntityCreationAlert(applicationName, false, ENTITY_NAME,
                        clinique.getId().toString()))
                .body(clinique);
    }

    /**
     * {@code PUT  /cliniques/:id} : Updates an existing clinique.
     *
     * @param id       the id of the clinique to save.
     * @param clinique the clinique to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body
     *         the updated clinique,
     *         or with status {@code 400 (Bad Request)} if the clinique is not
     *         valid,
     *         or with status {@code 500 (Internal Server Error)} if the clinique
     *         couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<Clinique> updateClinique(
            @PathVariable(value = "id", required = false) final Long id,
            @Valid @RequestBody Clinique clinique) throws URISyntaxException {
        LOG.debug("REST request to update Clinique : {}, {}", id, clinique);
        if (clinique.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, clinique.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!cliniqueRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        clinique = cliniqueService.update(clinique);
        return ResponseEntity.ok()
                .headers(HeaderUtil.createEntityUpdateAlert(applicationName, false, ENTITY_NAME,
                        clinique.getId().toString()))
                .body(clinique);
    }

    /**
     * {@code PATCH  /cliniques/:id} : Partial updates given fields of an existing
     * clinique, field will ignore if it is null
     *
     * @param id       the id of the clinique to save.
     * @param clinique the clinique to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body
     *         the updated clinique,
     *         or with status {@code 400 (Bad Request)} if the clinique is not
     *         valid,
     *         or with status {@code 404 (Not Found)} if the clinique is not found,
     *         or with status {@code 500 (Internal Server Error)} if the clinique
     *         couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<Clinique> partialUpdateClinique(
            @PathVariable(value = "id", required = false) final Long id,
            @NotNull @RequestBody Clinique clinique) throws URISyntaxException {
        LOG.debug("REST request to partial update Clinique partially : {}, {}", id, clinique);
        if (clinique.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, clinique.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!cliniqueRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<Clinique> result = cliniqueService.partialUpdate(clinique);

        return ResponseUtil.wrapOrNotFound(
                result,
                HeaderUtil.createEntityUpdateAlert(applicationName, false, ENTITY_NAME, clinique.getId().toString()));
    }

    /**
     * {@code GET  /cliniques} : get all the Cliniques.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list
     *         of Cliniques in body.
     */
    @GetMapping("")
    public ResponseEntity<List<Clinique>> getAllCliniques(
            CliniqueCriteria criteria,
            @org.springdoc.core.annotations.ParameterObject Pageable pageable) {
        LOG.debug("REST request to get Cliniques by criteria: {}", criteria);

        Page<Clinique> page = cliniqueQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil
                .generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /cliniques/count} : count all the cliniques.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count
     *         in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countCliniques(CliniqueCriteria criteria) {
        LOG.debug("REST request to count Cliniques by criteria: {}", criteria);
        return ResponseEntity.ok().body(cliniqueQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /cliniques/:id} : get the "id" clinique.
     *
     * @param id the id of the clinique to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body
     *         the clinique, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Clinique> getClinique(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Clinique : {}", id);
        Optional<Clinique> clinique = cliniqueService.findOne(id);
        return ResponseUtil.wrapOrNotFound(clinique);
    }

    /**
     * {@code DELETE  /cliniques/:id} : delete the "id" clinique.
     *
     * @param id the id of the clinique to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClinique(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Clinique : {}", id);
        cliniqueService.delete(id);
        return ResponseEntity.noContent()
                .headers(HeaderUtil.createEntityDeletionAlert(applicationName, false, ENTITY_NAME, id.toString()))
                .build();
    }

}
