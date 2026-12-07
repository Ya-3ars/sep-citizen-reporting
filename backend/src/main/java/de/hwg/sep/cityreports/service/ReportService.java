package de.hwg.sep.cityreports.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import de.hwg.sep.cityreports.api.ApiException;
import de.hwg.sep.cityreports.dto.*;
import de.hwg.sep.cityreports.entity.*;
import de.hwg.sep.cityreports.repository.*;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

@Service
public class ReportService {
    private final ReportRepository reports;
    private final PhotoRepository photos;
    private final PhotoService photoService;
    private final ObjectMapper mapper;
    private final TransactionTemplate transaction;
    private final ReservationService reservations;

    public record Creation(ReportDto report, boolean created) {}

    public ReportService(
            ReportRepository reports,
            PhotoRepository photos,
            PhotoService photoService,
            ObjectMapper mapper,
            PlatformTransactionManager manager,
            ReservationService reservations) {
        this.reports = reports;
        this.photos = photos;
        this.photoService = photoService;
        this.mapper = mapper;
        transaction = new TransactionTemplate(manager);
        this.reservations = reservations;
    }

    public Creation create(CreateReportRequest input, MultipartFile file) {
        var request = ReportRules.normalize(input);
        var photo = photoService.validate(file);
        String hash = fingerprint(request, photo);
        reservations.reserve(request.clientRequestId());
        try {
            return transaction.execute(
                    state -> {
                        var reservation = reservations.lock(request.clientRequestId());
                        var existing = reports.findByClientRequestId(request.clientRequestId());
                        if (existing.isPresent()) return replay(existing.get(), hash);
                        if (reservation.submitted())
                            throw new ApiException(
                                    HttpStatus.CONFLICT,
                                    "REQUEST_ID_RETIRED",
                                    "Diese Meldung wurde bereits übermittelt und später gelöscht."
                                            + " Bitte beginnen Sie bei Bedarf eine neue Meldung.");
                        reports.insertReserved(
                                reservation.id(),
                                request.description(),
                                request.category().name(),
                                request.latitude(),
                                request.longitude(),
                                java.time.Instant.now()
                                        .truncatedTo(java.time.temporal.ChronoUnit.MICROS),
                                request.clientRequestId(),
                                hash);
                        Report r = reports.findById(reservation.id()).orElseThrow();
                        if (photo != null) {
                            Photo p = new Photo();
                            p.setReport(r);
                            p.setMimeType(photo.mimeType());
                            p.setBytes(photo.bytes());
                            photos.saveAndFlush(p);
                        }
                        reservations.submitted(request.clientRequestId());
                        return new Creation(ReportDto.from(r, photo != null), true);
                    });
        } catch (DataIntegrityViolationException e) {
            if (!isRequestCollision(e)) throw e;
            // The failed write transaction has ended. Read the committed winner in a fresh one.
            return transaction.execute(
                    state ->
                            replay(
                                    reports.findByClientRequestId(request.clientRequestId())
                                            .orElseThrow(() -> e),
                                    hash));
        }
    }

    private Creation replay(Report r, String hash) {
        if (!r.getSubmissionHash().equals(hash))
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "REQUEST_ID_CONFLICT",
                    "Diese Kennung gehört bereits zu einer anderen Meldung. Bitte prüfen Sie die"
                            + " ursprüngliche Übermittlung.");
        return new Creation(ReportDto.from(r, photos.existsByReportId(r.getId())), false);
    }

    private boolean isRequestCollision(Throwable cause) {
        while (cause != null) {
            if (cause instanceof ConstraintViolationException e
                    && "report_request_unique".equals(e.getConstraintName())) return true;
            cause = cause.getCause();
        }
        return false;
    }

    private String fingerprint(CreateReportRequest r, PhotoService.ValidatedPhoto p) {
        try {
            return sha256(
                    mapper.writeValueAsBytes(
                            Arrays.asList(
                                    r.description(),
                                    r.category().name(),
                                    r.latitude().toPlainString(),
                                    r.longitude().toPlainString(),
                                    p == null ? null : sha256(p.bytes()))));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Cannot fingerprint submission", e);
        }
    }

    private String sha256(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    @Transactional(readOnly = true)
    public List<ReportDto> list() {
        var attached = new HashSet<>(photos.findReportIds());
        return reports.findAllByOrderByCreatedAtDescIdDesc().stream()
                .map(r -> ReportDto.from(r, attached.contains(r.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public ReportDto get(long id) {
        return ReportDto.from(find(id), photos.existsByReportId(id));
    }

    @Transactional(readOnly = true)
    public ReportStatus status(long id) {
        ReportRules.id(id);
        if (id > 999999)
            throw ApiException.invalid("id", "Bitte geben Sie eine sechsstellige Tracking-ID ein.");
        return reports.findStatusById(id).orElseThrow(ApiException::missingReport);
    }

    @Transactional(readOnly = true)
    public PhotoService.ValidatedPhoto photo(long id) {
        find(id);
        var p =
                photos.findByReportId(id)
                        .orElseThrow(
                                () ->
                                        new ApiException(
                                                HttpStatus.NOT_FOUND,
                                                "PHOTO_NOT_FOUND",
                                                "Zu dieser Meldung gibt es kein Foto."));
        return new PhotoService.ValidatedPhoto(p.getMimeType(), p.getBytes());
    }

    private Report find(long id) {
        ReportRules.id(id);
        return reports.findById(id).orElseThrow(ApiException::missingReport);
    }

    @Transactional
    public ReportDto update(long id, UpdateReportRequest input) {
        Report r = find(id);
        if (input == null) throw ApiException.invalid("report", "Die Angaben fehlen.");
        checkVersion(r, input.version());
        String description = ReportRules.description(input.description());
        if (input.category() == null)
            throw ApiException.invalid("category", "Bitte wählen Sie eine Kategorie.");
        if (input.status() == null)
            throw ApiException.invalid("status", "Bitte wählen Sie einen Status.");
        r.setDescription(description);
        r.setCategory(input.category());
        r.setStatus(input.status());
        r.setUpdatedAt(java.time.Instant.now());
        reports.flush();
        return ReportDto.from(r, photos.existsByReportId(id));
    }

    @Transactional
    public void delete(long id, long version) {
        Report r = find(id);
        checkVersion(r, version);
        reports.delete(r);
        reports.flush();
    }

    private void checkVersion(Report r, Long version) {
        if (version == null || version < 0)
            throw ApiException.invalid(
                    "version", "Die Version der Meldung fehlt oder ist ungültig.");
        if (!version.equals(r.getVersion())) throw ApiException.conflict();
    }
}
