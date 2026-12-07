package de.hwg.sep.cityreports.controller;

import de.hwg.sep.cityreports.api.ApiException;
import de.hwg.sep.cityreports.dto.*;
import de.hwg.sep.cityreports.service.ReportService;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    private final ReportService service;

    public ReportController(ReportService service) {
        this.service = service;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ReportDto> create(
            @RequestPart("report") CreateReportRequest report,
            @RequestPart(value = "photo", required = false) MultipartFile photo,
            MultipartHttpServletRequest request) {
        if (request.getFiles("photo").size() > 1)
            throw ApiException.invalid("photo", "Bitte wählen Sie höchstens ein Foto.");
        var result = service.create(report, photo);
        return ResponseEntity.status(result.created() ? HttpStatus.CREATED : HttpStatus.OK)
                .location(URI.create("/api/reports/" + result.report().id()))
                .body(result.report());
    }

    @GetMapping
    public List<ReportDto> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public ReportDto get(@PathVariable long id) {
        return service.get(id);
    }

    @GetMapping("/{id}/photo")
    public ResponseEntity<byte[]> photo(@PathVariable long id) {
        var photo = service.photo(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(photo.mimeType()))
                .cacheControl(CacheControl.noStore())
                .header("X-Content-Type-Options", "nosniff")
                .body(photo.bytes());
    }

    @PutMapping("/{id}")
    public ReportDto update(@PathVariable long id, @RequestBody UpdateReportRequest body) {
        return service.update(id, body);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id, @RequestParam long version) {
        service.delete(id, version);
        return ResponseEntity.noContent().build();
    }
}
