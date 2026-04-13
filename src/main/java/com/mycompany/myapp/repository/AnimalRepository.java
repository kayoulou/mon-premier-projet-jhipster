package com.mycompany.myapp.repository;

import com.mycompany.myapp.domain.Animal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Animal entity.
 */
@Repository
public interface AnimalRepository extends JpaRepository<Animal, Long>, JpaSpecificationExecutor<Animal> {
    default Optional<Animal> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<Animal> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<Animal> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(value = "select animal from Animal animal left join fetch animal.client", countQuery = "select count(animal) from Animal animal")
    Page<Animal> findAllWithToOneRelationships(Pageable pageable);

    @Query("select animal from Animal animal left join fetch animal.client")
    List<Animal> findAllWithToOneRelationships();

    @Query("select animal from Animal animal left join fetch animal.client where animal.id =:id")
    Optional<Animal> findOneWithToOneRelationships(@Param("id") Long id);
}
