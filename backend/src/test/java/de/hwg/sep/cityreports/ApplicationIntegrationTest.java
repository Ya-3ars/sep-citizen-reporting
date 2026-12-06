package de.hwg.sep.cityreports;

import de.hwg.sep.cityreports.entity.*;
import de.hwg.sep.cityreports.repository.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import java.math.BigDecimal;
import java.util.UUID;
import static org.assertj.core.api.Assertions.*;

@SpringBootTest
class ApplicationIntegrationTest {
    static final String SCHEMA = DatabaseTestSupport.schema();
    @DynamicPropertySource static void database(DynamicPropertyRegistry registry) throws Exception {
        DatabaseTestSupport.create(SCHEMA);
        registry.add("spring.datasource.url", () -> DatabaseTestSupport.scopedUrl(SCHEMA));
        registry.add("spring.datasource.username", () -> DatabaseTestSupport.USER);
        registry.add("spring.datasource.password", () -> DatabaseTestSupport.PASSWORD);
        registry.add("spring.flyway.schemas", () -> SCHEMA);
    }
    @AfterAll static void cleanup() throws Exception { DatabaseTestSupport.drop(SCHEMA); }
    @Autowired ReportRepository reports;
    @Autowired PhotoRepository photos;
    @Autowired PlatformTransactionManager manager;
    @BeforeEach void clear() { reports.deleteAll(); }
    Report report() {
        Report r = new Report(); r.setDescription("Testmeldung"); r.setCategory(Category.DEFECT);
        r.setLatitude(new BigDecimal("49.477400")); r.setLongitude(new BigDecimal("8.445200"));
        r.setClientRequestId(UUID.randomUUID()); r.setSubmissionHash("a".repeat(64)); return r;
    }
    @Test void repositoryRoundTripVersionAndPhotoCascade() {
        var tx = new TransactionTemplate(manager);
        Long id = tx.execute(status -> {
            Report r = reports.saveAndFlush(report());
            assertThat(r.getVersion()).isZero();
            Photo p = new Photo(); p.setReport(r); p.setMimeType("image/png"); p.setBytes(new byte[]{0,1,2,127,-1});
            photos.saveAndFlush(p); return r.getId();
        });
        tx.executeWithoutResult(status -> {
            Report r = reports.findById(id).orElseThrow();
            assertThat(r.getCreatedAt()).isNotNull();
            assertThat(r.getLatitude()).isEqualByComparingTo("49.477400");
            assertThat(photos.findByReportId(id).orElseThrow().getBytes()).containsExactly(0,1,2,127,-1);
            r.setDescription("Korrigiert"); reports.flush(); assertThat(r.getVersion()).isEqualTo(1);
        });
        reports.deleteById(id);
        assertThat(photos.existsByReportId(id)).isFalse();
    }
    @Test void duplicateRequestIdsCannotPersist() {
        var r = reports.saveAndFlush(report()); var duplicate = report(); duplicate.setClientRequestId(r.getClientRequestId());
        assertThatThrownBy(() -> reports.saveAndFlush(duplicate)).isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
        assertThat(reports.count()).isEqualTo(1);
    }
}
