package de.hwg.sep.cityreports.dto;

import de.hwg.sep.cityreports.entity.Category;
import de.hwg.sep.cityreports.entity.ReportStatus;

public record UpdateReportRequest(
        String description, Category category, ReportStatus status, Long version) {}
