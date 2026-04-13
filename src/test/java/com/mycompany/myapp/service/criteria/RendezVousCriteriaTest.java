package com.mycompany.myapp.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class RendezVousCriteriaTest {

    @Test
    void newRendezVousCriteriaHasAllFiltersNullTest() {
        var rendezVousCriteria = new RendezVousCriteria();
        assertThat(rendezVousCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void rendezVousCriteriaFluentMethodsCreatesFiltersTest() {
        var rendezVousCriteria = new RendezVousCriteria();

        setAllFilters(rendezVousCriteria);

        assertThat(rendezVousCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void rendezVousCriteriaCopyCreatesNullFilterTest() {
        var rendezVousCriteria = new RendezVousCriteria();
        var copy = rendezVousCriteria.copy();

        assertThat(rendezVousCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(rendezVousCriteria)
        );
    }

    @Test
    void rendezVousCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var rendezVousCriteria = new RendezVousCriteria();
        setAllFilters(rendezVousCriteria);

        var copy = rendezVousCriteria.copy();

        assertThat(rendezVousCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(rendezVousCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var rendezVousCriteria = new RendezVousCriteria();

        assertThat(rendezVousCriteria).hasToString("RendezVousCriteria{}");
    }

    private static void setAllFilters(RendezVousCriteria rendezVousCriteria) {
        rendezVousCriteria.id();
        rendezVousCriteria.date();
        rendezVousCriteria.heure();
        rendezVousCriteria.motif();
        rendezVousCriteria.animalId();
        rendezVousCriteria.medecinId();
        rendezVousCriteria.cliniqueId();
        rendezVousCriteria.distinct();
    }

    private static Condition<RendezVousCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getDate()) &&
                condition.apply(criteria.getHeure()) &&
                condition.apply(criteria.getMotif()) &&
                condition.apply(criteria.getAnimalId()) &&
                condition.apply(criteria.getMedecinId()) &&
                condition.apply(criteria.getCliniqueId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<RendezVousCriteria> copyFiltersAre(RendezVousCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getDate(), copy.getDate()) &&
                condition.apply(criteria.getHeure(), copy.getHeure()) &&
                condition.apply(criteria.getMotif(), copy.getMotif()) &&
                condition.apply(criteria.getAnimalId(), copy.getAnimalId()) &&
                condition.apply(criteria.getMedecinId(), copy.getMedecinId()) &&
                condition.apply(criteria.getCliniqueId(), copy.getCliniqueId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
