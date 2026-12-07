package de.hwg.sep.cityreports;

import static org.assertj.core.api.Assertions.*;

import de.hwg.sep.cityreports.api.ApiException;
import de.hwg.sep.cityreports.service.ReportRules;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

import java.math.BigDecimal;

class ReportRulesTest {
    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " ", "\n\t", "\u2003"})
    void rejectsBlankDescription(String text) {
        assertThatThrownBy(() -> ReportRules.description(text)).isInstanceOf(ApiException.class);
    }

    @Test
    void normalizesThenChecksUtf16Length() {
        assertThat(ReportRules.description("  ä\nStraße  ")).isEqualTo("ä\nStraße");
        assertThat(ReportRules.description(" a ")).isEqualTo("a");
        assertThat(ReportRules.description(" " + "x".repeat(2000) + " ")).hasSize(2000);
        assertThatThrownBy(() -> ReportRules.description("x".repeat(2001)))
                .isInstanceOf(ApiException.class);
        assertThat(ReportRules.description("😀".repeat(1000))).hasSize(2000);
        assertThatThrownBy(() -> ReportRules.description("😀".repeat(1001)))
                .isInstanceOf(ApiException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"-90", "0", "90"})
    void latitudeIncludesEndpointsAndZero(String value) {
        assertThat(ReportRules.coordinate(new BigDecimal(value), "latitude", 90))
                .isEqualByComparingTo(value);
    }

    @ParameterizedTest
    @ValueSource(strings = {"-90.0000001", "90.0000001"})
    void rejectsBeforeRounding(String value) {
        assertThatThrownBy(() -> ReportRules.coordinate(new BigDecimal(value), "latitude", 90))
                .isInstanceOf(ApiException.class);
    }

    @Test
    void coordinateRoundingAndMissingPosition() {
        assertThat(ReportRules.coordinate(new BigDecimal("8.1234565"), "longitude", 180))
                .isEqualTo(new BigDecimal("8.123457"));
        assertThat(ReportRules.coordinate(new BigDecimal("-8.1234565"), "longitude", 180))
                .isEqualTo(new BigDecimal("-8.123457"));
        assertThatThrownBy(() -> ReportRules.coordinate(null, "longitude", 180))
                .isInstanceOf(ApiException.class);
    }

    @Test
    void rejectsTextThatCannotRoundTripThroughPostgresUtf8() {
        assertThatThrownBy(() -> ReportRules.description("x" + (char) 0))
                .isInstanceOf(ApiException.class);
        assertThatThrownBy(() -> ReportRules.description(String.valueOf((char) 0xD800)))
                .isInstanceOf(ApiException.class);
        assertThatThrownBy(() -> ReportRules.description(String.valueOf((char) 0xDC00)))
                .isInstanceOf(ApiException.class);
    }
}
