package de.hwg.sep.cityreports;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import de.hwg.sep.cityreports.dto.CreateReportRequest;
import de.hwg.sep.cityreports.entity.*;
import de.hwg.sep.cityreports.repository.*;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.util.UUID;

@SpringBootTest
@org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
class ApplicationIntegrationTest {
    static final String SCHEMA = DatabaseTestSupport.schema();

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) throws Exception {
        DatabaseTestSupport.create(SCHEMA);
        registry.add("spring.datasource.url", () -> DatabaseTestSupport.scopedUrl(SCHEMA));
        registry.add("spring.datasource.username", () -> DatabaseTestSupport.USER);
        registry.add("spring.datasource.password", () -> DatabaseTestSupport.PASSWORD);
        registry.add("spring.flyway.schemas", () -> SCHEMA);
    }

    @AfterAll
    static void cleanup() throws Exception {
        DatabaseTestSupport.drop(SCHEMA);
    }

    @Autowired org.springframework.test.web.servlet.MockMvc mvc;
    @Autowired com.fasterxml.jackson.databind.ObjectMapper json;
    @Autowired de.hwg.sep.cityreports.service.ReportService service;
    @Autowired ReportRepository reports;
    @Autowired PhotoRepository photos;
    @Autowired PlatformTransactionManager manager;

    @BeforeEach
    void clear() {
        reports.deleteAll();
    }

    Report report() {
        Report r = new Report();
        r.setDescription("Testmeldung");
        r.setCategory(Category.DEFECT);
        r.setLatitude(new BigDecimal("49.477400"));
        r.setLongitude(new BigDecimal("8.445200"));
        r.setClientRequestId(UUID.randomUUID());
        r.setSubmissionHash("a".repeat(64));
        return r;
    }

    @Test
    void repositoryRoundTripVersionAndPhotoCascade() {
        var tx = new TransactionTemplate(manager);
        Long id =
                tx.execute(
                        status -> {
                            Report r = reports.saveAndFlush(report());
                            assertThat(r.getVersion()).isZero();
                            Photo p = new Photo();
                            p.setReport(r);
                            p.setMimeType("image/png");
                            p.setBytes(new byte[] {0, 1, 2, 127, -1});
                            photos.saveAndFlush(p);
                            return r.getId();
                        });
        tx.executeWithoutResult(
                status -> {
                    Report r = reports.findById(id).orElseThrow();
                    assertThat(r.getCreatedAt()).isNotNull();
                    assertThat(r.getLatitude()).isEqualByComparingTo("49.477400");
                    assertThat(photos.findByReportId(id).orElseThrow().getBytes())
                            .containsExactly(0, 1, 2, 127, -1);
                    r.setDescription("Korrigiert");
                    reports.flush();
                    assertThat(r.getVersion()).isEqualTo(1);
                });
        reports.deleteById(id);
        assertThat(photos.existsByReportId(id)).isFalse();
    }

    @Test
    void duplicateRequestIdsCannotPersist() {
        var r = reports.saveAndFlush(report());
        var duplicate = report();
        duplicate.setClientRequestId(r.getClientRequestId());
        assertThatThrownBy(() -> reports.saveAndFlush(duplicate))
                .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
        assertThat(reports.count()).isEqualTo(1);
    }

    org.springframework.mock.web.MockMultipartFile part(UUID requestId, String description)
            throws Exception {
        var request =
                new de.hwg.sep.cityreports.dto.CreateReportRequest(
                        requestId,
                        description,
                        Category.DEFECT,
                        new BigDecimal("49.4774"),
                        new BigDecimal("8.4452"));
        return new org.springframework.mock.web.MockMultipartFile(
                "report", "", "application/json", json.writeValueAsBytes(request));
    }

    org.springframework.test.web.servlet.ResultActions create(
            UUID key, String description, byte[] photo) throws Exception {
        var request =
                org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart(
                                "/api/reports")
                        .file(part(key, description));
        if (photo != null)
            request.file(
                    new org.springframework.mock.web.MockMultipartFile(
                            "photo", "photo.png", "image/png", photo));
        return mvc.perform(request);
    }

    @Test
    void createReadPhotoAndExactRetryContract() throws Exception {
        UUID key = UUID.randomUUID();
        byte[] bytes = PhotoServiceTest.image("png", 10, 10);
        var result =
                create(key, "  Defekte Laterne  ", bytes)
                        .andExpect(
                                org.springframework.test.web.servlet.result.MockMvcResultMatchers
                                        .status()
                                        .isCreated())
                        .andReturn();
        var dto = json.readTree(result.getResponse().getContentAsString());
        long id = dto.get("id").asLong();
        assertThat(dto.get("description").asText()).isEqualTo("Defekte Laterne");
        assertThat(dto.get("status").asText()).isEqualTo("OPEN");
        assertThat(dto.get("version").asLong()).isZero();
        assertThat(dto.has("submissionHash")).isFalse();
        assertThat(result.getResponse().getHeader("Location")).isEqualTo("/api/reports/" + id);
        mvc.perform(
                        org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get(
                                "/api/reports/" + id))
                .andExpect(
                        org.springframework.test.web.servlet.result.MockMvcResultMatchers.status()
                                .isOk());
        var image =
                mvc.perform(
                                org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                                        .get("/api/reports/" + id + "/photo"))
                        .andExpect(
                                org.springframework.test.web.servlet.result.MockMvcResultMatchers
                                        .status()
                                        .isOk())
                        .andReturn()
                        .getResponse();
        assertThat(image.getContentAsByteArray()).isEqualTo(bytes);
        assertThat(image.getContentType()).isEqualTo("image/png");
        create(key, "Defekte Laterne", bytes)
                .andExpect(
                        org.springframework.test.web.servlet.result.MockMvcResultMatchers.status()
                                .isOk());
        create(key, "Anderer Inhalt", bytes)
                .andExpect(
                        org.springframework.test.web.servlet.result.MockMvcResultMatchers.status()
                                .isConflict());
        assertThat(reports.count()).isEqualTo(1);
        assertThat(photos.count()).isEqualTo(1);
    }

    @Test
    void noPhotoEmptyListAndMissingObjects() throws Exception {
        assertThat(
                        mvc.perform(
                                        org.springframework.test.web.servlet.request
                                                .MockMvcRequestBuilders.get("/api/reports"))
                                .andReturn()
                                .getResponse()
                                .getContentAsString())
                .isEqualTo("[]");
        var response =
                create(UUID.randomUUID(), "Ohne Foto", null)
                        .andExpect(
                                org.springframework.test.web.servlet.result.MockMvcResultMatchers
                                        .status()
                                        .isCreated())
                        .andReturn();
        var dto = json.readTree(response.getResponse().getContentAsString());
        assertThat(dto.get("photoUrl").isNull()).isTrue();
        mvc.perform(
                        org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get(
                                "/api/reports/" + dto.get("id").asLong() + "/photo"))
                .andExpect(
                        org.springframework.test.web.servlet.result.MockMvcResultMatchers.status()
                                .isNotFound());
        mvc.perform(
                        org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get(
                                "/api/reports/999999"))
                .andExpect(
                        org.springframework.test.web.servlet.result.MockMvcResultMatchers.status()
                                .isNotFound());
        mvc.perform(
                        org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get(
                                "/api/reports/-1"))
                .andExpect(
                        org.springframework.test.web.servlet.result.MockMvcResultMatchers.status()
                                .isBadRequest());
    }

    @Test
    void invalidCreateAndUnknownServerFieldsStoreNothing() throws Exception {
        create(UUID.randomUUID(), "  ", null)
                .andExpect(
                        org.springframework.test.web.servlet.result.MockMvcResultMatchers.status()
                                .isBadRequest());
        var node = json.readTree(part(UUID.randomUUID(), "Test").getBytes());
        ((com.fasterxml.jackson.databind.node.ObjectNode) node).put("status", "RESOLVED");
        mvc.perform(
                        org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                                .multipart("/api/reports")
                                .file(
                                        new org.springframework.mock.web.MockMultipartFile(
                                                "report",
                                                "",
                                                "application/json",
                                                json.writeValueAsBytes(node))))
                .andExpect(
                        org.springframework.test.web.servlet.result.MockMvcResultMatchers.status()
                                .isBadRequest());
        create(UUID.randomUUID(), "Test", new byte[] {1, 2, 3})
                .andExpect(
                        org.springframework.test.web.servlet.result.MockMvcResultMatchers.status()
                                .isBadRequest());
        assertThat(reports.count()).isZero();
        assertThat(photos.count()).isZero();
    }

    @Test
    void simultaneousIdenticalSubmissionsProduceOneReport() throws Exception {
        UUID key = UUID.randomUUID();
        var pool = java.util.concurrent.Executors.newFixedThreadPool(4);
        var start = new java.util.concurrent.CountDownLatch(1);
        try {
            var futures = new java.util.ArrayList<java.util.concurrent.Future<Long>>();
            for (int i = 0; i < 4; i++)
                futures.add(
                        pool.submit(
                                () -> {
                                    start.await();
                                    var result =
                                            create(key, "Gleichzeitig", null)
                                                    .andReturn()
                                                    .getResponse();
                                    assertThat(result.getStatus()).isIn(200, 201);
                                    return json.readTree(result.getContentAsString())
                                            .get("id")
                                            .asLong();
                                }));
            start.countDown();
            var ids = new java.util.HashSet<Long>();
            for (var future : futures)
                ids.add(future.get(10, java.util.concurrent.TimeUnit.SECONDS));
            assertThat(ids).hasSize(1);
            assertThat(reports.count()).isEqualTo(1);
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void rejectsInvalidJsonFieldClassesAndMultiplePhotos() throws Exception {
        String[][] variants = {
            {"category", "null"},
            {"category", "1"},
            {"category", "\"UNKNOWN\""},
            {"latitude", "null"},
            {"latitude", "90.0000001"},
            {"longitude", "-180.0000001"},
            {"clientRequestId", "null"},
            {"clientRequestId", "\"invalid\""},
            {"description", "null"}
        };
        for (String[] variant : variants) {
            var body =
                    (com.fasterxml.jackson.databind.node.ObjectNode)
                            json.readTree(part(UUID.randomUUID(), "Test").getBytes());
            body.set(variant[0], json.readTree(variant[1]));
            mvc.perform(
                            org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                                    .multipart("/api/reports")
                                    .file(
                                            new org.springframework.mock.web.MockMultipartFile(
                                                    "report",
                                                    "",
                                                    "application/json",
                                                    json.writeValueAsBytes(body))))
                    .andExpect(
                            org.springframework.test.web.servlet.result.MockMvcResultMatchers
                                    .status()
                                    .isBadRequest());
        }
        var photo =
                new org.springframework.mock.web.MockMultipartFile(
                        "photo", "x.png", "image/png", PhotoServiceTest.image("png", 1, 1));
        mvc.perform(
                        org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                                .multipart("/api/reports")
                                .file(part(UUID.randomUUID(), "Test"))
                                .file(photo)
                                .file(photo))
                .andExpect(
                        org.springframework.test.web.servlet.result.MockMvcResultMatchers.status()
                                .isBadRequest());
        assertThat(reports.count()).isZero();
    }

    @Test
    void listIsNewestFirstAndMalformedOrUnsupportedRequestsAreControlled() throws Exception {
        create(UUID.randomUUID(), "First", null);
        create(UUID.randomUUID(), "Second", null);
        var result =
                mvc.perform(
                                org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                                        .get("/api/reports"))
                        .andReturn();
        assertThat(
                        json.readTree(result.getResponse().getContentAsString())
                                .get(0)
                                .get("description")
                                .asText())
                .isEqualTo("Second");
        mvc.perform(
                        org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(
                                        "/api/reports")
                                .contentType("application/json")
                                .content("{}"))
                .andExpect(
                        org.springframework.test.web.servlet.result.MockMvcResultMatchers.status()
                                .isUnsupportedMediaType());
        mvc.perform(
                        org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                                .multipart("/api/reports")
                                .file(
                                        new org.springframework.mock.web.MockMultipartFile(
                                                "report",
                                                "",
                                                "application/json",
                                                "{broken".getBytes())))
                .andExpect(
                        org.springframework.test.web.servlet.result.MockMvcResultMatchers.status()
                                .isBadRequest());
    }

    @Test
    void failedPhotoInsertionRollsBackItsReport() throws Exception {
        UUID key = UUID.randomUUID();
        long reserved = reserve(key);
        try (var c = DatabaseTestSupport.connection();
                var statement = c.createStatement()) {
            statement.execute("SET search_path TO " + SCHEMA);
            statement.execute(
                    "CREATE FUNCTION fail_photo() RETURNS trigger LANGUAGE plpgsql AS $$ BEGIN"
                            + " RAISE EXCEPTION 'injected test failure'; END $$");
            statement.execute(
                    "CREATE TRIGGER fail_photo BEFORE INSERT ON photo FOR EACH ROW EXECUTE FUNCTION"
                            + " fail_photo()");
            try {
                create(key, "Rollback", PhotoServiceTest.image("png", 1, 1))
                        .andExpect(
                                org.springframework.test.web.servlet.result.MockMvcResultMatchers
                                        .status()
                                        .isInternalServerError());
                assertThat(reports.count()).isZero();
                assertThat(photos.count()).isZero();
            } finally {
                statement.execute("DROP TRIGGER fail_photo ON photo");
                statement.execute("DROP FUNCTION fail_photo()");
            }
        }
        assertThat(reserve(key)).isEqualTo(reserved);
        mvc.perform(get("/api/report-status/" + reserved)).andExpect(status().isNotFound());
        create(key, "Rollback", PhotoServiceTest.image("png", 1, 1))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(reserved));
    }

    org.springframework.test.web.servlet.ResultActions update(
            long id, long version, String description, String category, String status)
            throws Exception {
        return mvc.perform(
                org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put(
                                "/api/reports/" + id)
                        .contentType("application/json")
                        .content(
                                json.writeValueAsBytes(
                                        java.util.Map.of(
                                                "description",
                                                description,
                                                "category",
                                                category,
                                                "status",
                                                status,
                                                "version",
                                                version))));
    }

    @Test
    void editReopenRetryAndVersionedPhotoDeletion() throws Exception {
        UUID key = UUID.randomUUID();
        byte[] bytes = PhotoServiceTest.image("png", 2, 2);
        var created =
                json.readTree(
                        create(key, "Original", bytes)
                                .andReturn()
                                .getResponse()
                                .getContentAsString());
        long id = created.get("id").asLong();
        var edited =
                json.readTree(
                        update(id, 0, " Korrigiert ", "POLLUTION", "RESOLVED")
                                .andExpect(
                                        org.springframework.test.web.servlet.result
                                                .MockMvcResultMatchers.status()
                                                .isOk())
                                .andReturn()
                                .getResponse()
                                .getContentAsString());
        assertThat(edited.get("description").asText()).isEqualTo("Korrigiert");
        assertThat(edited.get("version").asLong()).isEqualTo(1);
        assertThat(edited.get("createdAt")).isEqualTo(created.get("createdAt"));
        assertThat(edited.get("latitude")).isEqualTo(created.get("latitude"));
        assertThat(edited.get("updatedAt").asText())
                .isNotEqualTo(created.get("updatedAt").asText());
        create(key, "Original", bytes)
                .andExpect(
                        org.springframework.test.web.servlet.result.MockMvcResultMatchers.status()
                                .isOk());
        update(id, 0, "Lost writer", "DEFECT", "OPEN")
                .andExpect(
                        org.springframework.test.web.servlet.result.MockMvcResultMatchers.status()
                                .isConflict());
        mvc.perform(
                        org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete(
                                "/api/reports/" + id + "?version=0"))
                .andExpect(
                        org.springframework.test.web.servlet.result.MockMvcResultMatchers.status()
                                .isConflict());
        update(id, 1, "Reopened", "DEFECT", "OPEN")
                .andExpect(
                        org.springframework.test.web.servlet.result.MockMvcResultMatchers.status()
                                .isOk());
        update(id, 2, "Working", "DEFECT", "IN_PROGRESS")
                .andExpect(
                        org.springframework.test.web.servlet.result.MockMvcResultMatchers.status()
                                .isOk());
        mvc.perform(
                        org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete(
                                "/api/reports/" + id + "?version=3"))
                .andExpect(
                        org.springframework.test.web.servlet.result.MockMvcResultMatchers.status()
                                .isNoContent());
        assertThat(photos.count()).isZero();
        assertThat(reports.count()).isZero();
        mvc.perform(
                        org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete(
                                "/api/reports/" + id + "?version=3"))
                .andExpect(
                        org.springframework.test.web.servlet.result.MockMvcResultMatchers.status()
                                .isNotFound());
    }

    @Test
    void invalidEditsPreserveDataAndLegacyParkingCanBeRetained() throws Exception {
        var r = reports.saveAndFlush(report());
        long id = r.getId();
        update(id, 0, " ", "DEFECT", "OPEN")
                .andExpect(
                        org.springframework.test.web.servlet.result.MockMvcResultMatchers.status()
                                .isBadRequest());
        update(id, 0, "Test", "UNKNOWN", "OPEN")
                .andExpect(
                        org.springframework.test.web.servlet.result.MockMvcResultMatchers.status()
                                .isBadRequest());
        update(id, -1, "Test", "DEFECT", "OPEN")
                .andExpect(
                        org.springframework.test.web.servlet.result.MockMvcResultMatchers.status()
                                .isBadRequest());
        for (String field : java.util.List.of("description", "category", "status", "version")) {
            var body =
                    json.createObjectNode()
                            .put("description", "Test")
                            .put("category", "DEFECT")
                            .put("status", "OPEN")
                            .put("version", 0);
            body.remove(field);
            mvc.perform(
                            org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put(
                                            "/api/reports/" + id)
                                    .contentType("application/json")
                                    .content(body.toString()))
                    .andExpect(
                            org.springframework.test.web.servlet.result.MockMvcResultMatchers
                                    .status()
                                    .isBadRequest());
        }
        assertThat(service.get(id).version()).isZero();
        assertThat(service.get(id).description()).isEqualTo("Testmeldung");
        r.setCategory(Category.PARKING);
        reports.saveAndFlush(r);
        update(id, 1, "Legacy", "PARKING", "OPEN")
                .andExpect(
                        org.springframework.test.web.servlet.result.MockMvcResultMatchers.status()
                                .isOk());
        update(id, 2, "Converted", "DEFECT", "RESOLVED")
                .andExpect(
                        org.springframework.test.web.servlet.result.MockMvcResultMatchers.status()
                                .isOk());
    }

    @Test
    void simultaneousStaffWritersHaveOnlyOneWinner() throws Exception {
        long id = reports.saveAndFlush(report()).getId();
        var pool = java.util.concurrent.Executors.newFixedThreadPool(2);
        var start = new java.util.concurrent.CountDownLatch(1);
        try {
            var first =
                    pool.submit(
                            () -> {
                                start.await();
                                return update(id, 0, "First", "DEFECT", "OPEN")
                                        .andReturn()
                                        .getResponse()
                                        .getStatus();
                            });
            var second =
                    pool.submit(
                            () -> {
                                start.await();
                                return update(id, 0, "Second", "POLLUTION", "RESOLVED")
                                        .andReturn()
                                        .getResponse()
                                        .getStatus();
                            });
            start.countDown();
            assertThat(
                            java.util.List.of(
                                    first.get(10, java.util.concurrent.TimeUnit.SECONDS),
                                    second.get(10, java.util.concurrent.TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(200, 409);
            assertThat(service.get(id).version()).isEqualTo(1);
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void failingDeleteRollsBackPhotoCascade() throws Exception {
        var dto =
                service.create(
                                new de.hwg.sep.cityreports.dto.CreateReportRequest(
                                        UUID.randomUUID(),
                                        "Keep",
                                        Category.DEFECT,
                                        BigDecimal.ZERO,
                                        BigDecimal.ZERO),
                                new org.springframework.mock.web.MockMultipartFile(
                                        "photo",
                                        "x.png",
                                        "image/png",
                                        PhotoServiceTest.image("png", 1, 1)))
                        .report();
        try (var c = DatabaseTestSupport.connection();
                var st = c.createStatement()) {
            st.execute("SET search_path TO " + SCHEMA);
            st.execute(
                    "CREATE FUNCTION fail_delete() RETURNS trigger LANGUAGE plpgsql AS $$ BEGIN"
                            + " RAISE EXCEPTION 'injected delete failure'; END $$");
            st.execute(
                    "CREATE TRIGGER fail_delete BEFORE DELETE ON photo FOR EACH ROW EXECUTE"
                            + " FUNCTION fail_delete()");
            try {
                mvc.perform(
                                org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                                        .delete("/api/reports/" + dto.id() + "?version=0"))
                        .andExpect(
                                org.springframework.test.web.servlet.result.MockMvcResultMatchers
                                        .status()
                                        .isInternalServerError());
                assertThat(reports.count()).isEqualTo(1);
                assertThat(photos.count()).isEqualTo(1);
            } finally {
                st.execute("DROP TRIGGER fail_delete ON photo");
                st.execute("DROP FUNCTION fail_delete()");
            }
        }
    }

    @Test
    void failingStaffUpdatePreservesStoredFieldsAndVersion() throws Exception {
        var r = reports.saveAndFlush(report());
        try (var c = DatabaseTestSupport.connection();
                var st = c.createStatement()) {
            st.execute("SET search_path TO " + SCHEMA);
            st.execute(
                    "CREATE FUNCTION fail_update() RETURNS trigger LANGUAGE plpgsql AS $$ BEGIN"
                            + " RAISE EXCEPTION 'injected update failure'; END $$");
            st.execute(
                    "CREATE TRIGGER fail_update BEFORE UPDATE ON report FOR EACH ROW EXECUTE"
                            + " FUNCTION fail_update()");
            try {
                update(r.getId(), 0, "Not committed", "POLLUTION", "RESOLVED")
                        .andExpect(
                                org.springframework.test.web.servlet.result.MockMvcResultMatchers
                                        .status()
                                        .isInternalServerError());
                assertThat(service.get(r.getId()).description()).isEqualTo("Testmeldung");
                assertThat(service.get(r.getId()).version()).isZero();
            } finally {
                st.execute("DROP TRIGGER fail_update ON report");
                st.execute("DROP FUNCTION fail_update()");
            }
        }
    }

    long reserve(UUID key) throws Exception {
        var response =
                mvc.perform(
                                post("/api/report-reservations")
                                        .contentType("application/json")
                                        .content(
                                                json.writeValueAsBytes(
                                                        java.util.Map.of("clientRequestId", key))))
                        .andExpect(status().isOk())
                        .andExpect(header().string("Cache-Control", "no-store"))
                        .andReturn()
                        .getResponse();
        var body = json.readTree(response.getContentAsString());
        assertThat(body.size()).isEqualTo(1);
        return body.get("id").asLong();
    }

    @Test
    void reservationSubmissionAndStatusUseOneIdWithoutExposingReportContent() throws Exception {
        UUID key = UUID.randomUUID();
        long id = reserve(key);
        assertThat(reserve(key)).isEqualTo(id);
        assertThat(reports.count()).isZero();
        mvc.perform(get("/api/report-status/" + id)).andExpect(status().isNotFound());
        var created =
                create(key, "Private description", PhotoServiceTest.image("png", 2, 2))
                        .andExpect(status().isCreated())
                        .andReturn()
                        .getResponse();
        assertThat(json.readTree(created.getContentAsString()).get("id").asLong()).isEqualTo(id);
        for (String value : new String[] {"OPEN", "IN_PROGRESS", "RESOLVED"}) {
            var report = service.get(id);
            update(id, report.version(), report.description(), "DAMAGE", value)
                    .andExpect(status().isOk());
            mvc.perform(get("/api/report-status/" + String.format("%06d", id)))
                    .andExpect(status().isOk())
                    .andExpect(header().string("Cache-Control", "no-store"))
                    .andExpect(content().json("{\"status\":\"" + value + "\"}", true));
        }
        service.delete(id, service.get(id).version());
        mvc.perform(get("/api/report-status/" + id)).andExpect(status().isNotFound());
        create(key, "Private description", PhotoServiceTest.image("png", 2, 2))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("REQUEST_ID_RETIRED"));
        assertThat(reports.count()).isZero();
        assertThat(reserve(UUID.randomUUID())).isGreaterThan(id);
    }

    @Test
    void concurrentReservationsAgreeAndFourCategoriesRoundTrip() throws Exception {
        UUID key = UUID.randomUUID();
        var pool = java.util.concurrent.Executors.newFixedThreadPool(4);
        try {
            var ids = new java.util.HashSet<Long>();
            var futures = new java.util.ArrayList<java.util.concurrent.Future<Long>>();
            for (int i = 0; i < 4; i++) futures.add(pool.submit(() -> reserve(key)));
            for (var result : futures)
                ids.add(result.get(10, java.util.concurrent.TimeUnit.SECONDS));
            assertThat(ids).hasSize(1);
        } finally {
            pool.shutdownNow();
        }
        for (Category category : Category.values()) {
            var created =
                    service.create(
                                    new CreateReportRequest(
                                            UUID.randomUUID(),
                                            "Kategorie",
                                            category,
                                            BigDecimal.ZERO,
                                            BigDecimal.ZERO),
                                    null)
                            .report();
            assertThat(service.get(created.id()).category()).isEqualTo(category);
        }
        mvc.perform(post("/api/report-reservations").contentType("application/json").content("{}"))
                .andExpect(status().isBadRequest());
        for (String invalid : new String[] {"0", "1000000", "abc"})
            mvc.perform(get("/api/report-status/" + invalid)).andExpect(status().isBadRequest());
    }

    @Test
    void sixDigitBoundaryStopsAllocationWithoutBreakingReservedSubmissions() throws Exception {
        UUID last = UUID.randomUUID();
        try (var c = DatabaseTestSupport.connection();
                var st = c.createStatement()) {
            st.execute("SET search_path TO " + SCHEMA);
            long previous;
            try (var row = st.executeQuery("SELECT last_value FROM report_id_seq")) {
                row.next();
                previous = row.getLong(1);
            }
            try {
                st.execute("SELECT setval('report_id_seq',999998,true)");
                assertThat(reserve(last)).isEqualTo(999999);
                mvc.perform(
                                post("/api/report-reservations")
                                        .contentType("application/json")
                                        .content(
                                                json.writeValueAsBytes(
                                                        java.util.Map.of(
                                                                "clientRequestId",
                                                                UUID.randomUUID()))))
                        .andExpect(status().isServiceUnavailable())
                        .andExpect(jsonPath("$.code").value("NUMBER_RANGE_EXHAUSTED"));
                assertThat(reserve(last)).isEqualTo(999999);
                create(last, "Letzte Nummer", null)
                        .andExpect(status().isCreated())
                        .andExpect(jsonPath("$.id").value(999999));
                mvc.perform(get("/api/report-status/999999")).andExpect(status().isOk());
            } finally {
                reports.deleteAll();
                st.execute("DELETE FROM report_reservation WHERE report_id=999999");
                st.execute("SELECT setval('report_id_seq'," + previous + ",true)");
            }
        }
    }
}
