package com.github.viclovsky.swagger.coverage.core.predicate;

import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class BodyEnumCoverageTest {
    @Test
    public void declaredValuesAndOutsideValuesAreCoveredIndependently() {
        List<String> allowed = Arrays.asList("paid", "pending");
        PropertyValueConditionPredicate all = new PropertyValueConditionPredicate("application/json", "status", allowed);
        PropertyValueNotOnlyConditionPredicate outside = new PropertyValueNotOnlyConditionPredicate("application/json", "status", allowed);

        Optional<Schema> paid = Optional.of(new StringSchema().example("paid"));
        all.check(paid);
        outside.check(paid);
        assertFalse(all.postCheck());
        assertFalse(outside.postCheck());

        Optional<Schema> pending = Optional.of(new StringSchema().example("pending"));
        all.check(pending);
        outside.check(pending);
        assertTrue(all.postCheck());
        assertFalse(outside.postCheck());

        outside.check(Optional.of(new StringSchema().example("unknown")));
        assertTrue(outside.postCheck());
    }
}
