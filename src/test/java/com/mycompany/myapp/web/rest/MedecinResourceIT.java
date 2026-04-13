package com.mycompany.myapp.web.rest;

import static com.mycompany.myapp.domain.MedecinAsserts.*;
import static com.mycompany.myapp.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.myapp.IntegrationTest;
import com.mycompany.myapp.domain.Clinique;
import com.mycompany.myapp.domain.Medecin;
import com.mycompany.myapp.repository.MedecinRepository;
import com.mycompany.myapp.service.MedecinService;
import jakarta.persistence.EntityManager;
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
 * Integration tests for the {@link MedecinResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class MedecinResourceIT {

    private static final String DEFAULT_NOM = "AAAAAAAAAA";
    private static final String UPDATED_NOM = "BBBBBBBBBB";

    private static final String DEFAULT_PRENOM = "AAAAAAAAAA";
    private static final String UPDATED_PRENOM = "BBBBBBBBBB";

    private static final String DEFAULT_SPECIALITE = "AAAAAAAAAA";
    private static final String UPDATED_SPECIALITE = "BBBBBBBBBB";

    private static final String DEFAULT_EMAIL = "AAAAAAAAAA";
    private static final String UPDATED_EMAIL = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/medecins";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private MedecinRepository medecinRepository;

    @Mock
    private MedecinRepository medecinRepositoryMock;

    @Mock
    private MedecinService medecinServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restMedecinMockMvc;

    private Medecin medecin;

    private Medecin insertedMedecin;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Medecin createEntity(EntityManager em) {
        Medecin medecin = new Medecin().nom(DEFAULT_NOM).prenom(DEFAULT_PRENOM).specialite(DEFAULT_SPECIALITE).email(DEFAULT_EMAIL);
        // Add required entity
        Clinique clinique;
        if (TestUtil.findAll(em, Clinique.class).isEmpty()) {
            clinique = CliniqueResourceIT.createEntity();
            em.persist(clinique);
            em.flush();
        } else {
            clinique = TestUtil.findAll(em, Clinique.class).get(0);
        }
        medecin.setClinique(clinique);
        return medecin;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Medecin createUpdatedEntity(EntityManager em) {
        Medecin updatedMedecin = new Medecin().nom(UPDATED_NOM).prenom(UPDATED_PRENOM).specialite(UPDATED_SPECIALITE).email(UPDATED_EMAIL);
        // Add required entity
        Clinique clinique;
        if (TestUtil.findAll(em, Clinique.class).isEmpty()) {
            clinique = CliniqueResourceIT.createUpdatedEntity();
            em.persist(clinique);
            em.flush();
        } else {
            clinique = TestUtil.findAll(em, Clinique.class).get(0);
        }
        updatedMedecin.setClinique(clinique);
        return updatedMedecin;
    }

    @BeforeEach
    void initTest() {
        medecin = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedMedecin != null) {
            medecinRepository.delete(insertedMedecin);
            insertedMedecin = null;
        }
    }

    @Test
    @Transactional
    void createMedecin() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Medecin
        var returnedMedecin = om.readValue(
            restMedecinMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(medecin)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            Medecin.class
        );

        // Validate the Medecin in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        assertMedecinUpdatableFieldsEquals(returnedMedecin, getPersistedMedecin(returnedMedecin));

        insertedMedecin = returnedMedecin;
    }

    @Test
    @Transactional
    void createMedecinWithExistingId() throws Exception {
        // Create the Medecin with an existing ID
        medecin.setId(1L);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restMedecinMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(medecin)))
            .andExpect(status().isBadRequest());

        // Validate the Medecin in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkNomIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        medecin.setNom(null);

        // Create the Medecin, which fails.

        restMedecinMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(medecin)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkPrenomIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        medecin.setPrenom(null);

        // Create the Medecin, which fails.

        restMedecinMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(medecin)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkSpecialiteIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        medecin.setSpecialite(null);

        // Create the Medecin, which fails.

        restMedecinMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(medecin)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkEmailIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        medecin.setEmail(null);

        // Create the Medecin, which fails.

        restMedecinMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(medecin)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllMedecins() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList
        restMedecinMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(medecin.getId().intValue())))
            .andExpect(jsonPath("$.[*].nom").value(hasItem(DEFAULT_NOM)))
            .andExpect(jsonPath("$.[*].prenom").value(hasItem(DEFAULT_PRENOM)))
            .andExpect(jsonPath("$.[*].specialite").value(hasItem(DEFAULT_SPECIALITE)))
            .andExpect(jsonPath("$.[*].email").value(hasItem(DEFAULT_EMAIL)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllMedecinsWithEagerRelationshipsIsEnabled() throws Exception {
        when(medecinServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restMedecinMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(medecinServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllMedecinsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(medecinServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restMedecinMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(medecinRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getMedecin() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get the medecin
        restMedecinMockMvc
            .perform(get(ENTITY_API_URL_ID, medecin.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(medecin.getId().intValue()))
            .andExpect(jsonPath("$.nom").value(DEFAULT_NOM))
            .andExpect(jsonPath("$.prenom").value(DEFAULT_PRENOM))
            .andExpect(jsonPath("$.specialite").value(DEFAULT_SPECIALITE))
            .andExpect(jsonPath("$.email").value(DEFAULT_EMAIL));
    }

    @Test
    @Transactional
    void getMedecinsByIdFiltering() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        Long id = medecin.getId();

        defaultMedecinFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultMedecinFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultMedecinFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllMedecinsByNomIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where nom equals to
        defaultMedecinFiltering("nom.equals=" + DEFAULT_NOM, "nom.equals=" + UPDATED_NOM);
    }

    @Test
    @Transactional
    void getAllMedecinsByNomIsInShouldWork() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where nom in
        defaultMedecinFiltering("nom.in=" + DEFAULT_NOM + "," + UPDATED_NOM, "nom.in=" + UPDATED_NOM);
    }

    @Test
    @Transactional
    void getAllMedecinsByNomIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where nom is not null
        defaultMedecinFiltering("nom.specified=true", "nom.specified=false");
    }

    @Test
    @Transactional
    void getAllMedecinsByNomContainsSomething() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where nom contains
        defaultMedecinFiltering("nom.contains=" + DEFAULT_NOM, "nom.contains=" + UPDATED_NOM);
    }

    @Test
    @Transactional
    void getAllMedecinsByNomNotContainsSomething() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where nom does not contain
        defaultMedecinFiltering("nom.doesNotContain=" + UPDATED_NOM, "nom.doesNotContain=" + DEFAULT_NOM);
    }

    @Test
    @Transactional
    void getAllMedecinsByPrenomIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where prenom equals to
        defaultMedecinFiltering("prenom.equals=" + DEFAULT_PRENOM, "prenom.equals=" + UPDATED_PRENOM);
    }

    @Test
    @Transactional
    void getAllMedecinsByPrenomIsInShouldWork() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where prenom in
        defaultMedecinFiltering("prenom.in=" + DEFAULT_PRENOM + "," + UPDATED_PRENOM, "prenom.in=" + UPDATED_PRENOM);
    }

    @Test
    @Transactional
    void getAllMedecinsByPrenomIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where prenom is not null
        defaultMedecinFiltering("prenom.specified=true", "prenom.specified=false");
    }

    @Test
    @Transactional
    void getAllMedecinsByPrenomContainsSomething() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where prenom contains
        defaultMedecinFiltering("prenom.contains=" + DEFAULT_PRENOM, "prenom.contains=" + UPDATED_PRENOM);
    }

    @Test
    @Transactional
    void getAllMedecinsByPrenomNotContainsSomething() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where prenom does not contain
        defaultMedecinFiltering("prenom.doesNotContain=" + UPDATED_PRENOM, "prenom.doesNotContain=" + DEFAULT_PRENOM);
    }

    @Test
    @Transactional
    void getAllMedecinsBySpecialiteIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where specialite equals to
        defaultMedecinFiltering("specialite.equals=" + DEFAULT_SPECIALITE, "specialite.equals=" + UPDATED_SPECIALITE);
    }

    @Test
    @Transactional
    void getAllMedecinsBySpecialiteIsInShouldWork() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where specialite in
        defaultMedecinFiltering("specialite.in=" + DEFAULT_SPECIALITE + "," + UPDATED_SPECIALITE, "specialite.in=" + UPDATED_SPECIALITE);
    }

    @Test
    @Transactional
    void getAllMedecinsBySpecialiteIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where specialite is not null
        defaultMedecinFiltering("specialite.specified=true", "specialite.specified=false");
    }

    @Test
    @Transactional
    void getAllMedecinsBySpecialiteContainsSomething() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where specialite contains
        defaultMedecinFiltering("specialite.contains=" + DEFAULT_SPECIALITE, "specialite.contains=" + UPDATED_SPECIALITE);
    }

    @Test
    @Transactional
    void getAllMedecinsBySpecialiteNotContainsSomething() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where specialite does not contain
        defaultMedecinFiltering("specialite.doesNotContain=" + UPDATED_SPECIALITE, "specialite.doesNotContain=" + DEFAULT_SPECIALITE);
    }

    @Test
    @Transactional
    void getAllMedecinsByEmailIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where email equals to
        defaultMedecinFiltering("email.equals=" + DEFAULT_EMAIL, "email.equals=" + UPDATED_EMAIL);
    }

    @Test
    @Transactional
    void getAllMedecinsByEmailIsInShouldWork() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where email in
        defaultMedecinFiltering("email.in=" + DEFAULT_EMAIL + "," + UPDATED_EMAIL, "email.in=" + UPDATED_EMAIL);
    }

    @Test
    @Transactional
    void getAllMedecinsByEmailIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where email is not null
        defaultMedecinFiltering("email.specified=true", "email.specified=false");
    }

    @Test
    @Transactional
    void getAllMedecinsByEmailContainsSomething() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where email contains
        defaultMedecinFiltering("email.contains=" + DEFAULT_EMAIL, "email.contains=" + UPDATED_EMAIL);
    }

    @Test
    @Transactional
    void getAllMedecinsByEmailNotContainsSomething() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where email does not contain
        defaultMedecinFiltering("email.doesNotContain=" + UPDATED_EMAIL, "email.doesNotContain=" + DEFAULT_EMAIL);
    }

    @Test
    @Transactional
    void getAllMedecinsByCliniqueIsEqualToSomething() throws Exception {
        Clinique clinique;
        if (TestUtil.findAll(em, Clinique.class).isEmpty()) {
            medecinRepository.saveAndFlush(medecin);
            clinique = CliniqueResourceIT.createEntity();
        } else {
            clinique = TestUtil.findAll(em, Clinique.class).get(0);
        }
        em.persist(clinique);
        em.flush();
        medecin.setClinique(clinique);
        medecinRepository.saveAndFlush(medecin);
        Long cliniqueId = clinique.getId();
        // Get all the medecinList where clinique equals to cliniqueId
        defaultMedecinShouldBeFound("cliniqueId.equals=" + cliniqueId);

        // Get all the medecinList where clinique equals to (cliniqueId + 1)
        defaultMedecinShouldNotBeFound("cliniqueId.equals=" + (cliniqueId + 1));
    }

    private void defaultMedecinFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultMedecinShouldBeFound(shouldBeFound);
        defaultMedecinShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultMedecinShouldBeFound(String filter) throws Exception {
        restMedecinMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(medecin.getId().intValue())))
            .andExpect(jsonPath("$.[*].nom").value(hasItem(DEFAULT_NOM)))
            .andExpect(jsonPath("$.[*].prenom").value(hasItem(DEFAULT_PRENOM)))
            .andExpect(jsonPath("$.[*].specialite").value(hasItem(DEFAULT_SPECIALITE)))
            .andExpect(jsonPath("$.[*].email").value(hasItem(DEFAULT_EMAIL)));

        // Check, that the count call also returns 1
        restMedecinMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultMedecinShouldNotBeFound(String filter) throws Exception {
        restMedecinMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restMedecinMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingMedecin() throws Exception {
        // Get the medecin
        restMedecinMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingMedecin() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the medecin
        Medecin updatedMedecin = medecinRepository.findById(medecin.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedMedecin are not directly saved in db
        em.detach(updatedMedecin);
        updatedMedecin.nom(UPDATED_NOM).prenom(UPDATED_PRENOM).specialite(UPDATED_SPECIALITE).email(UPDATED_EMAIL);

        restMedecinMockMvc
            .perform(
                put(ENTITY_API_URL_ID, updatedMedecin.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(updatedMedecin))
            )
            .andExpect(status().isOk());

        // Validate the Medecin in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedMedecinToMatchAllProperties(updatedMedecin);
    }

    @Test
    @Transactional
    void putNonExistingMedecin() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        medecin.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restMedecinMockMvc
            .perform(put(ENTITY_API_URL_ID, medecin.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(medecin)))
            .andExpect(status().isBadRequest());

        // Validate the Medecin in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchMedecin() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        medecin.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restMedecinMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(medecin))
            )
            .andExpect(status().isBadRequest());

        // Validate the Medecin in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamMedecin() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        medecin.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restMedecinMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(medecin)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Medecin in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateMedecinWithPatch() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the medecin using partial update
        Medecin partialUpdatedMedecin = new Medecin();
        partialUpdatedMedecin.setId(medecin.getId());

        partialUpdatedMedecin.nom(UPDATED_NOM).prenom(UPDATED_PRENOM);

        restMedecinMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedMedecin.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedMedecin))
            )
            .andExpect(status().isOk());

        // Validate the Medecin in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertMedecinUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedMedecin, medecin), getPersistedMedecin(medecin));
    }

    @Test
    @Transactional
    void fullUpdateMedecinWithPatch() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the medecin using partial update
        Medecin partialUpdatedMedecin = new Medecin();
        partialUpdatedMedecin.setId(medecin.getId());

        partialUpdatedMedecin.nom(UPDATED_NOM).prenom(UPDATED_PRENOM).specialite(UPDATED_SPECIALITE).email(UPDATED_EMAIL);

        restMedecinMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedMedecin.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedMedecin))
            )
            .andExpect(status().isOk());

        // Validate the Medecin in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertMedecinUpdatableFieldsEquals(partialUpdatedMedecin, getPersistedMedecin(partialUpdatedMedecin));
    }

    @Test
    @Transactional
    void patchNonExistingMedecin() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        medecin.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restMedecinMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, medecin.getId()).contentType("application/merge-patch+json").content(om.writeValueAsBytes(medecin))
            )
            .andExpect(status().isBadRequest());

        // Validate the Medecin in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchMedecin() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        medecin.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restMedecinMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(medecin))
            )
            .andExpect(status().isBadRequest());

        // Validate the Medecin in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamMedecin() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        medecin.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restMedecinMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(medecin)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Medecin in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteMedecin() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the medecin
        restMedecinMockMvc
            .perform(delete(ENTITY_API_URL_ID, medecin.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return medecinRepository.count();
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

    protected Medecin getPersistedMedecin(Medecin medecin) {
        return medecinRepository.findById(medecin.getId()).orElseThrow();
    }

    protected void assertPersistedMedecinToMatchAllProperties(Medecin expectedMedecin) {
        assertMedecinAllPropertiesEquals(expectedMedecin, getPersistedMedecin(expectedMedecin));
    }

    protected void assertPersistedMedecinToMatchUpdatableProperties(Medecin expectedMedecin) {
        assertMedecinAllUpdatablePropertiesEquals(expectedMedecin, getPersistedMedecin(expectedMedecin));
    }
}
