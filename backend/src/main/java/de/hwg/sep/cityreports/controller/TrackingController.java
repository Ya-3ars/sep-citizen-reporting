package de.hwg.sep.cityreports.controller;

import de.hwg.sep.cityreports.entity.ReportStatus;
import de.hwg.sep.cityreports.service.ReportService;
import de.hwg.sep.cityreports.service.ReservationService;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api")
public class TrackingController {
    public record ReservationRequest(UUID clientRequestId) {}

    public record ReservedId(long id) {}

    public record StatusOnly(ReportStatus status) {}

    private final ReservationService reservations;
    private final ReportService reports;

    public TrackingController(ReservationService reservations, ReportService reports) {
        this.reservations = reservations;
        this.reports = reports;
    }

    @PostMapping("/report-reservations")
    public ResponseEntity<ReservedId> reserve(@RequestBody ReservationRequest request) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(new ReservedId(reservations.reserve(request.clientRequestId()).id()));
    }

    @GetMapping("/report-status/{id}")
    public ResponseEntity<StatusOnly> status(@PathVariable long id) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(new StatusOnly(reports.status(id)));
    }
}
