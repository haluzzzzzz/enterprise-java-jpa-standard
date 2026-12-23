package sample.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "metric_reading")
public class Reading {
    @Id
    private Long id;
    @Column(nullable = false)
    private String ownerKey;
    @Column(nullable = false)
    private String category;
    @Column(nullable = false)
    private Instant observedAt;
    @Column(precision = 18, scale = 4)
    private BigDecimal amount;

    protected Reading() {}
}
