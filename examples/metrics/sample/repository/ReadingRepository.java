package sample.repository;

import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sample.entity.Reading;

public interface ReadingRepository extends JpaRepository<Reading, Long> {
    @Query("""
        select r.category as category, count(r.amount) as samples, sum(r.amount) as total
        from Reading r
        where r.ownerKey = :owner and r.observedAt >= :start and r.observedAt < :end
        group by r.category
        order by r.category
        """)
    List<MetricRow> aggregate(@Param("owner") String owner, @Param("start") Instant start,
                              @Param("end") Instant end);
}
