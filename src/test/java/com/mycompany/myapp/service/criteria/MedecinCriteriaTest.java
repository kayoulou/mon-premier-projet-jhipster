package com.mycompany.myapp.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class MedecinCriteriaTest {

    @Test
    void newMedecinCriteriaHasAllFiltersNullTest() {
        var medecinCriteria = new MedecinCriteria();
        assertThat(medecinCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void medecinCriteriaFluentMethodsCreatesFiltersTest() {
        var medecinCriteria = new MedecinCriteria();

        setAllFilters(medecinCriteria);

        assertThat(medecinCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void medecinCriteriaCopyCreatesNullFilterTest() {
        var medecinCriteria = new MedecinCriteria();
        var copy = medecinCriteria.copy();

        assertThat(medecinCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(medecinCriteria)
        );
    }

    @Test
    void medecinCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var medecinCriteria = new MedecinCriteria();
        setAllFilters(medecinCriteria);

        var copy = medecinCriteria.copy();

        assertThat(medecinCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(medecinCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var medecinCriteria = new MedecinCriteria();

        assertThat(medecinCriteria).hasToString("MedecinCriteria{}");
    }

    private static void setAllFilters(MedecinCriteria medecinCriteria) {
        medecinCriteria.id();
        medecinCriteria.nom();
        medecinCriteria.prenom();
        medecinCriteria.specialite();
        medecinCriteria.email();
        medecinCriteria.cliniqueId();
        medecinCriteria.distinct();
    }

    private static Condition<MedecinCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getNom()) &&
                condition.apply(criteria.getPrenom()) &&
                condition.apply(criteria.getSpecialite()) &&
                condition.apply(criteria.getEmail()) &&
                condition.apply(criteria.getCliniqueId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<MedecinCriteria> copyFiltersAre(MedecinCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getNom(), copy.getNom()) &&
                condition.apply(criteria.getPrenom(), copy.getPrenom()) &&
                condition.apply(criteria.getSpecialite(), copy.getSpecialite()) &&
                condition.apply(criteria.getEmail(), copy.getEmail()) &&
                condition.apply(criteria.getCliniqueId(), copy.getCliniqueId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
