package sample.repository;

import java.math.BigDecimal;

public interface MetricRow {
    String getCategory();
    Long getSamples();
    BigDecimal getTotal();
}
