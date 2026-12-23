package sample;

import java.time.Instant;
import org.hibernate.cfg.Configuration;
import org.springframework.data.jpa.repository.support.JpaRepositoryFactory;
import sample.entity.Reading;
import sample.service.impl.MetricServiceImpl;
import sample.repository.ReadingRepository;

public class MetricIntegration {
    public static void main(String[] args) {
        var config = new Configuration().addAnnotatedClass(Reading.class)
                .setProperty("hibernate.connection.url", "jdbc:h2:mem:metrics")
                .setProperty("hibernate.hbm2ddl.auto", "create-drop");
        try (var factory = config.buildSessionFactory(); var em = factory.openSession()) {
            var start = Instant.parse("2026-01-01T00:00:00Z");
            var end = start.plusSeconds(60);
            em.getTransaction().begin();
            // 等额样本、空值、其他用户和结束时刻必须分开处理。
            em.createNativeQuery("""
                insert into metric_reading(id, ownerKey, category, observedAt, amount) values
                (1,'alice','A',:start,10),(2,'alice','A',:start,10),
                (3,'alice','A',:start,null),(4,'alice','B',:start,null),
                (5,'alice','C',:start,0),(6,'bob','A',:start,99),(7,'alice','A',:end,99)
                """).setParameter("start", start).setParameter("end", end).executeUpdate();
            em.getTransaction().commit();
            var repository = new JpaRepositoryFactory(em).getRepository(ReadingRepository.class);
            var rows = new MetricServiceImpl(repository).summarize("alice", start, end);
            assert rows.size() == 3;
            assert rows.get(0).samples() == 2 && rows.get(0).average().toPlainString().equals("10.00");
            assert rows.get(1).samples() == 0 && rows.get(1).average() == null;
            assert rows.get(2).average().signum() == 0;
            System.out.println("Spring Data JPA and H2 OK");
        }
    }
}
