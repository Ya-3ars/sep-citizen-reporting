package de.hwg.sep.cityreports.repository;

import de.hwg.sep.cityreports.entity.Report;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReportRepository extends JpaRepository<Report, Long> {
    Optional<Report> findByClientRequestId(UUID requestId);
    List<Report> findAllByOrderByCreatedAtDescIdDesc();
}
