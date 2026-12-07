package de.hwg.sep.cityreports.service;

import de.hwg.sep.cityreports.api.ApiException;
import de.hwg.sep.cityreports.dto.CreateReportRequest;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class ReportRules {
    private ReportRules() {}

    public static String description(String value) {
        if (value == null || value.strip().isEmpty())
            throw ApiException.invalid("description", "Bitte geben Sie eine Beschreibung ein.");
        String stripped = value.strip();
        for (int i = 0; i < stripped.length(); i++) {
            char c = stripped.charAt(i);
            if (c == 0 || Character.isLowSurrogate(c))
                throw ApiException.invalid(
                        "description", "Die Beschreibung enthält ungültige Zeichen.");
            if (Character.isHighSurrogate(c)
                    && (++i >= stripped.length() || !Character.isLowSurrogate(stripped.charAt(i))))
                throw ApiException.invalid(
                        "description", "Die Beschreibung enthält ungültige Zeichen.");
        }
        if (stripped.length() > 2000)
            throw ApiException.invalid(
                    "description", "Die Beschreibung darf höchstens 2000 Zeichen lang sein.");
        return stripped;
    }

    public static BigDecimal coordinate(BigDecimal value, String field, int limit) {
        if (value == null || value.abs().compareTo(BigDecimal.valueOf(limit)) > 0)
            throw ApiException.invalid(field, "Bitte wählen Sie einen gültigen Ort auf der Karte.");
        return value.setScale(6, RoundingMode.HALF_UP);
    }

    public static CreateReportRequest normalize(CreateReportRequest value) {
        if (value == null) throw ApiException.invalid("report", "Die Angaben zur Meldung fehlen.");
        if (value.clientRequestId() == null)
            throw ApiException.invalid("clientRequestId", "Die Kennung der Meldung fehlt.");
        if (value.category() == null)
            throw ApiException.invalid("category", "Bitte wählen Sie eine Kategorie.");
        return new CreateReportRequest(
                value.clientRequestId(),
                description(value.description()),
                value.category(),
                coordinate(value.latitude(), "latitude", 90),
                coordinate(value.longitude(), "longitude", 180));
    }

    public static void id(long id) {
        if (id <= 0) throw ApiException.invalid("id", "Die Meldungsnummer ist ungültig.");
    }
}
