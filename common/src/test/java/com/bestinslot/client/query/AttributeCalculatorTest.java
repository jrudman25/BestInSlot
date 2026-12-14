package com.bestinslot.client.query;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertEquals;

public class AttributeCalculatorTest {
    private static final double EPSILON = 1.0e-9;

    @Test
    public void mixedModifiersAreGroupedByOperationRatherThanInputOrder() {
        double result = AttributeCalculator.calculate(1.0, Arrays.asList(
                modifier(AttributeCalculator.Operation.ADD_MULTIPLIED_BASE, 1.0),
                modifier(AttributeCalculator.Operation.ADD_VALUE, 2.0),
                modifier(AttributeCalculator.Operation.ADD_MULTIPLIED_TOTAL, 0.5),
                modifier(AttributeCalculator.Operation.ADD_MULTIPLIED_TOTAL, 0.25)
        ));

        assertEquals(11.25, result, EPSILON);
    }

    @Test
    public void multipliedBaseModifiersUseThePostAdditionValue() {
        double result = AttributeCalculator.calculate(10.0, Arrays.asList(
                modifier(AttributeCalculator.Operation.ADD_MULTIPLIED_BASE, 0.2),
                modifier(AttributeCalculator.Operation.ADD_VALUE, 5.0),
                modifier(AttributeCalculator.Operation.ADD_MULTIPLIED_BASE, 0.1)
        ));

        assertEquals(19.5, result, EPSILON);
    }

    @Test
    public void emptyModifierListReturnsTheBaseValue() {
        assertEquals(7.5, AttributeCalculator.calculate(7.5, Collections.<AttributeCalculator.Modifier>emptyList()), EPSILON);
    }

    private static AttributeCalculator.Modifier modifier(AttributeCalculator.Operation operation, double amount) {
        return new AttributeCalculator.Modifier(operation, amount);
    }
}
