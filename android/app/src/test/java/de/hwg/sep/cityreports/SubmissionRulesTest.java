package de.hwg.sep.cityreports;

import static org.junit.Assert.*;

import org.junit.Test;

public class SubmissionRulesTest {
    @Test
    public void usesJavaWhitespaceAndUtf16Boundaries() {
        assertNull(SubmissionRules.descriptionError("\u2003" + "x".repeat(2000) + "\n"));
        assertNotNull(SubmissionRules.descriptionError("x".repeat(2001)));
        assertNotNull(SubmissionRules.descriptionError(" \n\t"));
        assertNull(SubmissionRules.descriptionError("😀".repeat(1000)));
        assertNotNull(SubmissionRules.descriptionError("😀".repeat(1001)));
        assertNotNull(SubmissionRules.descriptionError("\u0000"));
        assertNotNull(SubmissionRules.descriptionError("\uD800"));
    }

    @Test
    public void uncertainHttpResultsKeepSnapshot() {
        assertFalse(SubmissionRules.definitiveRejection(503));
        assertFalse(SubmissionRules.definitiveRejection(408));
        assertFalse(SubmissionRules.definitiveRejection(429));
        assertTrue(SubmissionRules.definitiveRejection(400));
        assertTrue(SubmissionRules.definitiveRejection(413));
    }
}
