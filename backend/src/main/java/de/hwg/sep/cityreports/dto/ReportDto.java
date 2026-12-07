package de.hwg.sep.cityreports.dto;

import de.hwg.sep.cityreports.entity.*;

import java.math.BigDecimal;
import java.time.Instant;

public record ReportDto(
        Long id,
        String description,
        Category category,
        ReportStatus status,
        BigDecimal latitude,
        BigDecimal longitude,
        Instant createdAt,
        Instant updatedAt,
        Long version,
        String photoUrl) {
    public static ReportDto from(Report r, boolean hasPhoto) {
        return new ReportDto(
                r.getId(),
                r.getDescription(),
                r.getCategory(),
                r.getStatus(),
                r.getLatitude(),
                r.getLongitude(),
                r.getCreatedAt(),
                r.getUpdatedAt(),
                r.getVersion(),
                hasPhoto ? "/api/reports/" + r.getId() + "/photo" : null);
    }
}
