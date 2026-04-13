package com.mycompany.myapp.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class CliniqueCriteriaTest {

    @Test
    void newCliniqueCriteriaHasAllFiltersNullTest() {
        var cliniqueCriteria = new CliniqueCriteria();
        assertThat(cliniqueCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void cliniqueCriteriaFluentMethodsCreatesFiltersTest() {
        var cliniqueCriteria = new CliniqueCriteria();

        setAllFilters(cliniqueCriteria);

        assertThat(cliniqueCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void cliniqueCriteriaCopyCreatesNullFilterTest() {
        var cliniqueCriteria = new CliniqueCriteria();
        var copy = cliniqueCriteria.copy();

        assertThat(cliniqueCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(cliniqueCriteria)
        );
    }

    @Test
    void cliniqueCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var cliniqueCriteria = new CliniqueCriteria();
        setAllFilters(cliniqueCriteria);

        var copy = cliniqueCriteria.copy();

        assertThat(cliniqueCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(cliniqueCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var cliniqueCriteria = new CliniqueCriteria();

        assertThat(cliniqueCriteria).hasToString("CliniqueCriteria{}");
    }

    private static void setAllFilters(CliniqueCriteria cliniqueCriteria) {
        cliniqueCriteria.id();
        cliniqueCriteria.nom();
        cliniqueCriteria.adresse();
        cliniqueCriteria.telephone();
        cliniqueCriteria.distinct();
    }

    private static Condition<CliniqueCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getNom()) &&
                condition.apply(criteria.getAdresse()) &&
                condition.apply(criteria.getTelephone()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<CliniqueCriteria> copyFiltersAre(CliniqueCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getNom(), copy.getNom()) &&
                condition.apply(criteria.getAdresse(), copy.getAdresse()) &&
                condition.apply(criteria.getTelephone(), copy.getTelephone()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
