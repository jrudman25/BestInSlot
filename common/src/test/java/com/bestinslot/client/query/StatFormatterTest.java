package com.bestinslot.client.query;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class StatFormatterTest {
    @Test
    public void maximumDurabilityFormatsAsInfinity() {
        assertEquals("\u221E", StatFormatter.format(Double.MAX_VALUE));
    }

    @Test
    public void wholeNumbersDoNotHaveAFraction() {
        assertEquals("12", StatFormatter.format(12.0));
    }

    @Test
    public void fractionalValuesUseOneDecimalPlace() {
        assertEquals("12.3", StatFormatter.format(12.25));
    }
}
