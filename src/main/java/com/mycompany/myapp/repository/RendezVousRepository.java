package com.mycompany.myapp.repository;

import com.mycompany.myapp.domain.RendezVous;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the RendezVous entity.
 */
@Repository
public interface RendezVousRepository extends JpaRepository<RendezVous, Long>, JpaSpecificationExecutor<RendezVous> {
    default Optional<RendezVous> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<RendezVous> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<RendezVous> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select rendezVous from RendezVous rendezVous left join fetch rendezVous.animal left join fetch rendezVous.medecin left join fetch rendezVous.clinique",
        countQuery = "select count(rendezVous) from RendezVous rendezVous"
    )
    Page<RendezVous> findAllWithToOneRelationships(Pageable pageable);

    @Query(
        "select rendezVous from RendezVous rendezVous left join fetch rendezVous.animal left join fetch rendezVous.medecin left join fetch rendezVous.clinique"
    )
    List<RendezVous> findAllWithToOneRelationships();

    @Query(
        "select rendezVous from RendezVous rendezVous left join fetch rendezVous.animal left join fetch rendezVous.medecin left join fetch rendezVous.clinique where rendezVous.id =:id"
    )
    Optional<RendezVous> findOneWithToOneRelationships(@Param("id") Long id);
}
