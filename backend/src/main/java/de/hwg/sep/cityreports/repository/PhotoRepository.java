package de.hwg.sep.cityreports.repository;

import de.hwg.sep.cityreports.entity.Photo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface PhotoRepository extends JpaRepository<Photo, Long> {
    Optional<Photo> findByReportId(Long reportId);

    boolean existsByReportId(Long reportId);

    @Query("select p.report.id from Photo p")
    List<Long> findReportIds();
}
