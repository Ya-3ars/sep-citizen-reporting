package de.hwg.sep.cityreports.repository;

import de.hwg.sep.cityreports.entity.Report;
import de.hwg.sep.cityreports.entity.ReportStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReportRepository extends JpaRepository<Report, Long> {
    Optional<Report> findByClientRequestId(UUID requestId);

    List<Report> findAllByOrderByCreatedAtDescIdDesc();

    @Query("select r.status from Report r where r.id = :id")
    Optional<ReportStatus> findStatusById(long id);

    // Explicit identity value comes from the same sequence used by legacy JPA inserts.
    @Modifying
    @Query(
            value =
                    """
INSERT INTO report(id,description,category,status,latitude,longitude,created_at,updated_at,version,client_request_id,submission_hash)
VALUES (:id,:description,:category,'OPEN',:latitude,:longitude,:createdAt,:createdAt,0,:requestId,:hash)
""",
            nativeQuery = true)
    void insertReserved(
            long id,
            String description,
            String category,
            BigDecimal latitude,
            BigDecimal longitude,
            Instant createdAt,
            UUID requestId,
            String hash);
}
