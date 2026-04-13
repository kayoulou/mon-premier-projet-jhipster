package com.mycompany.myapp.repository;

import com.mycompany.myapp.domain.Clinique;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Clinique entity.
 */
@SuppressWarnings("unused")
@Repository
public interface CliniqueRepository extends JpaRepository<Clinique, Long>, JpaSpecificationExecutor<Clinique> {}
