package com.mycompany.myapp.web.rest;

import static com.mycompany.myapp.domain.RendezVousAsserts.*;
import static com.mycompany.myapp.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.myapp.IntegrationTest;
import com.mycompany.myapp.domain.Animal;
import com.mycompany.myapp.domain.Clinique;
import com.mycompany.myapp.domain.Medecin;
import com.mycompany.myapp.domain.RendezVous;
import com.mycompany.myapp.repository.RendezVousRepository;
import com.mycompany.myapp.service.RendezVousService;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link RendezVousResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class RendezVousResourceIT {

    private static final LocalDate DEFAULT_DATE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_DATE = LocalDate.now(ZoneId.systemDefault());
    private static final LocalDate SMALLER_DATE = LocalDate.ofEpochDay(-1L);

    private static final String DEFAULT_HEURE = "AAAAAAAAAA";
    private static final String UPDATED_HEURE = "BBBBBBBBBB";

    private static final String DEFAULT_MOTIF = "AAAAAAAAAA";
    private static final String UPDATED_MOTIF = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/rendez-vous";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private RendezVousRepository rendezVousRepository;

    @Mock
    private RendezVousRepository rendezVousRepositoryMock;

    @Mock
    private RendezVousService rendezVousServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restRendezVousMockMvc;

    private RendezVous rendezVous;

    private RendezVous insertedRendezVous;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static RendezVous createEntity(EntityManager em) {
        RendezVous rendezVous = new RendezVous().date(DEFAULT_DATE).heure(DEFAULT_HEURE).motif(DEFAULT_MOTIF);
        // Add required entity
        Animal animal;
        if (TestUtil.findAll(em, Animal.class).isEmpty()) {
            animal = AnimalResourceIT.createEntity(em);
            em.persist(animal);
            em.flush();
        } else {
            animal = TestUtil.findAll(em, Animal.class).get(0);
        }
        rendezVous.setAnimal(animal);
        // Add required entity
        Medecin medecin;
        if (TestUtil.findAll(em, Medecin.class).isEmpty()) {
            medecin = MedecinResourceIT.createEntity(em);
            em.persist(medecin);
            em.flush();
        } else {
            medecin = TestUtil.findAll(em, Medecin.class).get(0);
        }
        rendezVous.setMedecin(medecin);
        // Add required entity
        Clinique clinique;
        if (TestUtil.findAll(em, Clinique.class).isEmpty()) {
            clinique = CliniqueResourceIT.createEntity();
            em.persist(clinique);
            em.flush();
        } else {
            clinique = TestUtil.findAll(em, Clinique.class).get(0);
        }
        rendezVous.setClinique(clinique);
        return rendezVous;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static RendezVous createUpdatedEntity(EntityManager em) {
        RendezVous updatedRendezVous = new RendezVous().date(UPDATED_DATE).heure(UPDATED_HEURE).motif(UPDATED_MOTIF);
        // Add required entity
        Animal animal;
        if (TestUtil.findAll(em, Animal.class).isEmpty()) {
            animal = AnimalResourceIT.createUpdatedEntity(em);
            em.persist(animal);
            em.flush();
        } else {
            animal = TestUtil.findAll(em, Animal.class).get(0);
        }
        updatedRendezVous.setAnimal(animal);
        // Add required entity
        Medecin medecin;
        if (TestUtil.findAll(em, Medecin.class).isEmpty()) {
            medecin = MedecinResourceIT.createUpdatedEntity(em);
            em.persist(medecin);
            em.flush();
        } else {
            medecin = TestUtil.findAll(em, Medecin.class).get(0);
        }
        updatedRendezVous.setMedecin(medecin);
        // Add required entity
        Clinique clinique;
        if (TestUtil.findAll(em, Clinique.class).isEmpty()) {
            clinique = CliniqueResourceIT.createUpdatedEntity();
            em.persist(clinique);
            em.flush();
        } else {
            clinique = TestUtil.findAll(em, Clinique.class).get(0);
        }
        updatedRendezVous.setClinique(clinique);
        return updatedRendezVous;
    }

    @BeforeEach
    void initTest() {
        rendezVous = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedRendezVous != null) {
            rendezVousRepository.delete(insertedRendezVous);
            insertedRendezVous = null;
        }
    }

    @Test
    @Transactional
    void createRendezVous() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the RendezVous
        var returnedRendezVous = om.readValue(
            restRendezVousMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(rendezVous)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            RendezVous.class
        );

        // Validate the RendezVous in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        assertRendezVousUpdatableFieldsEquals(returnedRendezVous, getPersistedRendezVous(returnedRendezVous));

        insertedRendezVous = returnedRendezVous;
    }

    @Test
    @Transactional
    void createRendezVousWithExistingId() throws Exception {
        // Create the RendezVous with an existing ID
        rendezVous.setId(1L);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restRendezVousMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(rendezVous)))
            .andExpect(status().isBadRequest());

        // Validate the RendezVous in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkDateIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        rendezVous.setDate(null);

        // Create the RendezVous, which fails.

        restRendezVousMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(rendezVous)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkHeureIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        rendezVous.setHeure(null);

        // Create the RendezVous, which fails.

        restRendezVousMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(rendezVous)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllRendezVouses() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        // Get all the rendezVousList
        restRendezVousMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(rendezVous.getId().intValue())))
            .andExpect(jsonPath("$.[*].date").value(hasItem(DEFAULT_DATE.toString())))
            .andExpect(jsonPath("$.[*].heure").value(hasItem(DEFAULT_HEURE)))
            .andExpect(jsonPath("$.[*].motif").value(hasItem(DEFAULT_MOTIF)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllRendezVousesWithEagerRelationshipsIsEnabled() throws Exception {
        when(rendezVousServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restRendezVousMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(rendezVousServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllRendezVousesWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(rendezVousServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restRendezVousMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(rendezVousRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getRendezVous() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        // Get the rendezVous
        restRendezVousMockMvc
            .perform(get(ENTITY_API_URL_ID, rendezVous.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(rendezVous.getId().intValue()))
            .andExpect(jsonPath("$.date").value(DEFAULT_DATE.toString()))
            .andExpect(jsonPath("$.heure").value(DEFAULT_HEURE))
            .andExpect(jsonPath("$.motif").value(DEFAULT_MOTIF));
    }

    @Test
    @Transactional
    void getRendezVousesByIdFiltering() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        Long id = rendezVous.getId();

        defaultRendezVousFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultRendezVousFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultRendezVousFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllRendezVousesByDateIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        // Get all the rendezVousList where date equals to
        defaultRendezVousFiltering("date.equals=" + DEFAULT_DATE, "date.equals=" + UPDATED_DATE);
    }

    @Test
    @Transactional
    void getAllRendezVousesByDateIsInShouldWork() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        // Get all the rendezVousList where date in
        defaultRendezVousFiltering("date.in=" + DEFAULT_DATE + "," + UPDATED_DATE, "date.in=" + UPDATED_DATE);
    }

    @Test
    @Transactional
    void getAllRendezVousesByDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        // Get all the rendezVousList where date is not null
        defaultRendezVousFiltering("date.specified=true", "date.specified=false");
    }

    @Test
    @Transactional
    void getAllRendezVousesByDateIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        // Get all the rendezVousList where date is greater than or equal to
        defaultRendezVousFiltering("date.greaterThanOrEqual=" + DEFAULT_DATE, "date.greaterThanOrEqual=" + UPDATED_DATE);
    }

    @Test
    @Transactional
    void getAllRendezVousesByDateIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        // Get all the rendezVousList where date is less than or equal to
        defaultRendezVousFiltering("date.lessThanOrEqual=" + DEFAULT_DATE, "date.lessThanOrEqual=" + SMALLER_DATE);
    }

    @Test
    @Transactional
    void getAllRendezVousesByDateIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        // Get all the rendezVousList where date is less than
        defaultRendezVousFiltering("date.lessThan=" + UPDATED_DATE, "date.lessThan=" + DEFAULT_DATE);
    }

    @Test
    @Transactional
    void getAllRendezVousesByDateIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        // Get all the rendezVousList where date is greater than
        defaultRendezVousFiltering("date.greaterThan=" + SMALLER_DATE, "date.greaterThan=" + DEFAULT_DATE);
    }

    @Test
    @Transactional
    void getAllRendezVousesByHeureIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        // Get all the rendezVousList where heure equals to
        defaultRendezVousFiltering("heure.equals=" + DEFAULT_HEURE, "heure.equals=" + UPDATED_HEURE);
    }

    @Test
    @Transactional
    void getAllRendezVousesByHeureIsInShouldWork() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        // Get all the rendezVousList where heure in
        defaultRendezVousFiltering("heure.in=" + DEFAULT_HEURE + "," + UPDATED_HEURE, "heure.in=" + UPDATED_HEURE);
    }

    @Test
    @Transactional
    void getAllRendezVousesByHeureIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        // Get all the rendezVousList where heure is not null
        defaultRendezVousFiltering("heure.specified=true", "heure.specified=false");
    }

    @Test
    @Transactional
    void getAllRendezVousesByHeureContainsSomething() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        // Get all the rendezVousList where heure contains
        defaultRendezVousFiltering("heure.contains=" + DEFAULT_HEURE, "heure.contains=" + UPDATED_HEURE);
    }

    @Test
    @Transactional
    void getAllRendezVousesByHeureNotContainsSomething() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        // Get all the rendezVousList where heure does not contain
        defaultRendezVousFiltering("heure.doesNotContain=" + UPDATED_HEURE, "heure.doesNotContain=" + DEFAULT_HEURE);
    }

    @Test
    @Transactional
    void getAllRendezVousesByMotifIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        // Get all the rendezVousList where motif equals to
        defaultRendezVousFiltering("motif.equals=" + DEFAULT_MOTIF, "motif.equals=" + UPDATED_MOTIF);
    }

    @Test
    @Transactional
    void getAllRendezVousesByMotifIsInShouldWork() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        // Get all the rendezVousList where motif in
        defaultRendezVousFiltering("motif.in=" + DEFAULT_MOTIF + "," + UPDATED_MOTIF, "motif.in=" + UPDATED_MOTIF);
    }

    @Test
    @Transactional
    void getAllRendezVousesByMotifIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        // Get all the rendezVousList where motif is not null
        defaultRendezVousFiltering("motif.specified=true", "motif.specified=false");
    }

    @Test
    @Transactional
    void getAllRendezVousesByMotifContainsSomething() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        // Get all the rendezVousList where motif contains
        defaultRendezVousFiltering("motif.contains=" + DEFAULT_MOTIF, "motif.contains=" + UPDATED_MOTIF);
    }

    @Test
    @Transactional
    void getAllRendezVousesByMotifNotContainsSomething() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        // Get all the rendezVousList where motif does not contain
        defaultRendezVousFiltering("motif.doesNotContain=" + UPDATED_MOTIF, "motif.doesNotContain=" + DEFAULT_MOTIF);
    }

    @Test
    @Transactional
    void getAllRendezVousesByAnimalIsEqualToSomething() throws Exception {
        Animal animal;
        if (TestUtil.findAll(em, Animal.class).isEmpty()) {
            rendezVousRepository.saveAndFlush(rendezVous);
            animal = AnimalResourceIT.createEntity(em);
        } else {
            animal = TestUtil.findAll(em, Animal.class).get(0);
        }
        em.persist(animal);
        em.flush();
        rendezVous.setAnimal(animal);
        rendezVousRepository.saveAndFlush(rendezVous);
        Long animalId = animal.getId();
        // Get all the rendezVousList where animal equals to animalId
        defaultRendezVousShouldBeFound("animalId.equals=" + animalId);

        // Get all the rendezVousList where animal equals to (animalId + 1)
        defaultRendezVousShouldNotBeFound("animalId.equals=" + (animalId + 1));
    }

    @Test
    @Transactional
    void getAllRendezVousesByMedecinIsEqualToSomething() throws Exception {
        Medecin medecin;
        if (TestUtil.findAll(em, Medecin.class).isEmpty()) {
            rendezVousRepository.saveAndFlush(rendezVous);
            medecin = MedecinResourceIT.createEntity(em);
        } else {
            medecin = TestUtil.findAll(em, Medecin.class).get(0);
        }
        em.persist(medecin);
        em.flush();
        rendezVous.setMedecin(medecin);
        rendezVousRepository.saveAndFlush(rendezVous);
        Long medecinId = medecin.getId();
        // Get all the rendezVousList where medecin equals to medecinId
        defaultRendezVousShouldBeFound("medecinId.equals=" + medecinId);

        // Get all the rendezVousList where medecin equals to (medecinId + 1)
        defaultRendezVousShouldNotBeFound("medecinId.equals=" + (medecinId + 1));
    }

    @Test
    @Transactional
    void getAllRendezVousesByCliniqueIsEqualToSomething() throws Exception {
        Clinique clinique;
        if (TestUtil.findAll(em, Clinique.class).isEmpty()) {
            rendezVousRepository.saveAndFlush(rendezVous);
            clinique = CliniqueResourceIT.createEntity();
        } else {
            clinique = TestUtil.findAll(em, Clinique.class).get(0);
        }
        em.persist(clinique);
        em.flush();
        rendezVous.setClinique(clinique);
        rendezVousRepository.saveAndFlush(rendezVous);
        Long cliniqueId = clinique.getId();
        // Get all the rendezVousList where clinique equals to cliniqueId
        defaultRendezVousShouldBeFound("cliniqueId.equals=" + cliniqueId);

        // Get all the rendezVousList where clinique equals to (cliniqueId + 1)
        defaultRendezVousShouldNotBeFound("cliniqueId.equals=" + (cliniqueId + 1));
    }

    private void defaultRendezVousFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultRendezVousShouldBeFound(shouldBeFound);
        defaultRendezVousShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultRendezVousShouldBeFound(String filter) throws Exception {
        restRendezVousMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(rendezVous.getId().intValue())))
            .andExpect(jsonPath("$.[*].date").value(hasItem(DEFAULT_DATE.toString())))
            .andExpect(jsonPath("$.[*].heure").value(hasItem(DEFAULT_HEURE)))
            .andExpect(jsonPath("$.[*].motif").value(hasItem(DEFAULT_MOTIF)));

        // Check, that the count call also returns 1
        restRendezVousMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultRendezVousShouldNotBeFound(String filter) throws Exception {
        restRendezVousMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restRendezVousMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingRendezVous() throws Exception {
        // Get the rendezVous
        restRendezVousMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingRendezVous() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the rendezVous
        RendezVous updatedRendezVous = rendezVousRepository.findById(rendezVous.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedRendezVous are not directly saved in db
        em.detach(updatedRendezVous);
        updatedRendezVous.date(UPDATED_DATE).heure(UPDATED_HEURE).motif(UPDATED_MOTIF);

        restRendezVousMockMvc
            .perform(
                put(ENTITY_API_URL_ID, updatedRendezVous.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(updatedRendezVous))
            )
            .andExpect(status().isOk());

        // Validate the RendezVous in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedRendezVousToMatchAllProperties(updatedRendezVous);
    }

    @Test
    @Transactional
    void putNonExistingRendezVous() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        rendezVous.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restRendezVousMockMvc
            .perform(
                put(ENTITY_API_URL_ID, rendezVous.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(rendezVous))
            )
            .andExpect(status().isBadRequest());

        // Validate the RendezVous in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchRendezVous() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        rendezVous.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restRendezVousMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(rendezVous))
            )
            .andExpect(status().isBadRequest());

        // Validate the RendezVous in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamRendezVous() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        rendezVous.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restRendezVousMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(rendezVous)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the RendezVous in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateRendezVousWithPatch() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the rendezVous using partial update
        RendezVous partialUpdatedRendezVous = new RendezVous();
        partialUpdatedRendezVous.setId(rendezVous.getId());

        partialUpdatedRendezVous.heure(UPDATED_HEURE).motif(UPDATED_MOTIF);

        restRendezVousMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedRendezVous.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedRendezVous))
            )
            .andExpect(status().isOk());

        // Validate the RendezVous in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertRendezVousUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedRendezVous, rendezVous),
            getPersistedRendezVous(rendezVous)
        );
    }

    @Test
    @Transactional
    void fullUpdateRendezVousWithPatch() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the rendezVous using partial update
        RendezVous partialUpdatedRendezVous = new RendezVous();
        partialUpdatedRendezVous.setId(rendezVous.getId());

        partialUpdatedRendezVous.date(UPDATED_DATE).heure(UPDATED_HEURE).motif(UPDATED_MOTIF);

        restRendezVousMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedRendezVous.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedRendezVous))
            )
            .andExpect(status().isOk());

        // Validate the RendezVous in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertRendezVousUpdatableFieldsEquals(partialUpdatedRendezVous, getPersistedRendezVous(partialUpdatedRendezVous));
    }

    @Test
    @Transactional
    void patchNonExistingRendezVous() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        rendezVous.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restRendezVousMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, rendezVous.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(rendezVous))
            )
            .andExpect(status().isBadRequest());

        // Validate the RendezVous in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchRendezVous() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        rendezVous.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restRendezVousMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(rendezVous))
            )
            .andExpect(status().isBadRequest());

        // Validate the RendezVous in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamRendezVous() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        rendezVous.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restRendezVousMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(rendezVous)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the RendezVous in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteRendezVous() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the rendezVous
        restRendezVousMockMvc
            .perform(delete(ENTITY_API_URL_ID, rendezVous.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return rendezVousRepository.count();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected RendezVous getPersistedRendezVous(RendezVous rendezVous) {
        return rendezVousRepository.findById(rendezVous.getId()).orElseThrow();
    }

    protected void assertPersistedRendezVousToMatchAllProperties(RendezVous expectedRendezVous) {
        assertRendezVousAllPropertiesEquals(expectedRendezVous, getPersistedRendezVous(expectedRendezVous));
    }

    protected void assertPersistedRendezVousToMatchUpdatableProperties(RendezVous expectedRendezVous) {
        assertRendezVousAllUpdatablePropertiesEquals(expectedRendezVous, getPersistedRendezVous(expectedRendezVous));
    }
}
