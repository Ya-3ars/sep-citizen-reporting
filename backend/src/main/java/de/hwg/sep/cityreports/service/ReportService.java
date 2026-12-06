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
    public record Creation(ReportDto report, boolean created) {}
    public ReportService(ReportRepository reports, PhotoRepository photos, PhotoService photoService,
            ObjectMapper mapper, PlatformTransactionManager manager) {
        this.reports=reports; this.photos=photos; this.photoService=photoService; this.mapper=mapper;
        transaction=new TransactionTemplate(manager);
    }
    public Creation create(CreateReportRequest input, MultipartFile file) {
        var request=ReportRules.normalize(input);
        var photo=photoService.validate(file);
        String hash=fingerprint(request,photo);
        try {
            return transaction.execute(state -> {
                var existing=reports.findByClientRequestId(request.clientRequestId());
                if (existing.isPresent()) return replay(existing.get(),hash);
                Report r=new Report(); r.setDescription(request.description()); r.setCategory(request.category());
                r.setLatitude(request.latitude()); r.setLongitude(request.longitude());
                r.setClientRequestId(request.clientRequestId()); r.setSubmissionHash(hash);
                reports.saveAndFlush(r);
                if (photo != null) {
                    Photo p=new Photo(); p.setReport(r); p.setMimeType(photo.mimeType()); p.setBytes(photo.bytes());
                    photos.saveAndFlush(p);
                }
                return new Creation(ReportDto.from(r,photo != null),true);
            });
        } catch (DataIntegrityViolationException e) {
            if (!isRequestCollision(e)) throw e;
            // The failed write transaction has ended. Read the committed winner in a fresh one.
            return transaction.execute(state -> replay(reports.findByClientRequestId(request.clientRequestId()).orElseThrow(() -> e),hash));
        }
    }
    private Creation replay(Report r, String hash) {
        if (!r.getSubmissionHash().equals(hash)) throw new ApiException(HttpStatus.CONFLICT,"REQUEST_ID_CONFLICT",
                "Diese Kennung gehört bereits zu einer anderen Meldung. Bitte prüfen Sie die ursprüngliche Übermittlung.");
        return new Creation(ReportDto.from(r,photos.existsByReportId(r.getId())),false);
    }
    private boolean isRequestCollision(Throwable cause) {
        while (cause != null) {
            if (cause instanceof ConstraintViolationException e && "report_request_unique".equals(e.getConstraintName())) return true;
            cause=cause.getCause();
        }
        return false;
    }
    private String fingerprint(CreateReportRequest r, PhotoService.ValidatedPhoto p) {
        try {
            return sha256(mapper.writeValueAsBytes(Arrays.asList(r.description(),r.category().name(),
                    r.latitude().toPlainString(),r.longitude().toPlainString(),p == null ? null : sha256(p.bytes()))));
        } catch (JsonProcessingException e) { throw new IllegalStateException("Cannot fingerprint submission",e); }
    }
    private String sha256(byte[] bytes) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)); }
        catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }
    @Transactional(readOnly=true)
    public List<ReportDto> list() {
        var attached=new HashSet<>(photos.findReportIds());
        return reports.findAllByOrderByCreatedAtDescIdDesc().stream().map(r -> ReportDto.from(r,attached.contains(r.getId()))).toList();
    }
    @Transactional(readOnly=true)
    public ReportDto get(long id) { return ReportDto.from(find(id),photos.existsByReportId(id)); }
    @Transactional(readOnly=true)
    public PhotoService.ValidatedPhoto photo(long id) {
        find(id);
        var p=photos.findByReportId(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,"PHOTO_NOT_FOUND","Zu dieser Meldung gibt es kein Foto."));
        return new PhotoService.ValidatedPhoto(p.getMimeType(),p.getBytes());
    }
    private Report find(long id) {
        ReportRules.id(id); return reports.findById(id).orElseThrow(ApiException::missingReport);
    }
}
