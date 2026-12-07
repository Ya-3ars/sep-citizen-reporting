package de.hwg.sep.cityreports.api;

import org.springframework.http.HttpStatus;

import java.util.Map;

public class ApiException extends RuntimeException {
    public final HttpStatus status;
    public final String code;
    public final Map<String, String> fields;

    public ApiException(HttpStatus status, String code, String message) {
        this(status, code, message, Map.of());
    }

    public ApiException(
            HttpStatus status, String code, String message, Map<String, String> fields) {
        super(message);
        this.status = status;
        this.code = code;
        this.fields = Map.copyOf(fields);
    }

    public static ApiException invalid(String field, String message) {
        return new ApiException(
                HttpStatus.BAD_REQUEST,
                "VALIDATION_ERROR",
                "Bitte prüfen Sie Ihre Angaben.",
                Map.of(field, message));
    }

    public static ApiException missingReport() {
        return new ApiException(
                HttpStatus.NOT_FOUND,
                "REPORT_NOT_FOUND",
                "Diese Meldung ist nicht mehr vorhanden.");
    }

    public static ApiException conflict() {
        return new ApiException(
                HttpStatus.CONFLICT,
                "VERSION_CONFLICT",
                "Die Meldung wurde inzwischen geändert. Bitte laden Sie sie neu.");
    }
}
