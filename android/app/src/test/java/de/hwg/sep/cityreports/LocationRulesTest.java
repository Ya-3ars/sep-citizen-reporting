package de.hwg.sep.cityreports;

import static org.junit.Assert.*;

import org.junit.Test;

public class LocationRulesTest {
    @Test
    public void validBoundariesAndZeroAreAccepted() {
        assertTrue(LocationRules.usable(0, 0, 0));
        assertTrue(LocationRules.usable(-90, 180, 120000));
    }

    @Test
    public void staleInvalidOrFutureLocationsAreRejected() {
        assertFalse(LocationRules.usable(0, 0, 120001));
        assertFalse(LocationRules.usable(0, 0, -1));
        assertFalse(LocationRules.usable(90.00001, 0, 10));
        assertFalse(LocationRules.usable(0, -180.00001, 10));
        assertFalse(LocationRules.usable(Double.NaN, 0, 10));
    }
}
