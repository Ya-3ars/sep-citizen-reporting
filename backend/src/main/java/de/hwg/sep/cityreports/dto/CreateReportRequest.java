package de.hwg.sep.cityreports.dto;

import de.hwg.sep.cityreports.entity.Category;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateReportRequest(
        UUID clientRequestId,
        String description,
        Category category,
        BigDecimal latitude,
        BigDecimal longitude) {}
