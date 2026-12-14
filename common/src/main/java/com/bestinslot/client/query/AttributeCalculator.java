package com.bestinslot.client.query;

import java.util.List;

public final class AttributeCalculator {
    private AttributeCalculator() {
    }

    public enum Operation {
        ADD_VALUE,
        ADD_MULTIPLIED_BASE,
        ADD_MULTIPLIED_TOTAL
    }

    public static final class Modifier {
        private final Operation operation;
        private final double amount;

        public Modifier(Operation operation, double amount) {
            this.operation = operation;
            this.amount = amount;
        }

        public Operation getOperation() {
            return operation;
        }

        public double getAmount() {
            return amount;
        }
    }

    public static double calculate(double baseValue, List<Modifier> modifiers) {
        double value = baseValue;
        for (Modifier modifier : modifiers) {
            if (modifier.getOperation() == Operation.ADD_VALUE) {
                value += modifier.getAmount();
            }
        }

        double valueAfterAdditions = value;
        for (Modifier modifier : modifiers) {
            if (modifier.getOperation() == Operation.ADD_MULTIPLIED_BASE) {
                value += valueAfterAdditions * modifier.getAmount();
            }
        }

        for (Modifier modifier : modifiers) {
            if (modifier.getOperation() == Operation.ADD_MULTIPLIED_TOTAL) {
                value *= 1.0 + modifier.getAmount();
            }
        }
        return value;
    }
}
