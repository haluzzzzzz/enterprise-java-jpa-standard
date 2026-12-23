package sample.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sample.dto.Metric;
import sample.repository.MetricRow;
import sample.repository.ReadingRepository;
import sample.service.InvalidInterval;
import sample.service.MetricService;

@Service
public class MetricServiceImpl implements MetricService {
    private final ReadingRepository readings;

    public MetricServiceImpl(ReadingRepository readings) {
        this.readings = readings;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Metric> summarize(String owner, Instant start, Instant end) {
        if (owner == null || owner.isBlank()) {
            throw new IllegalArgumentException("Missing authenticated owner");
        }
        if (start == null || end == null || !start.isBefore(end)) {
            throw new InvalidInterval();
        }
        return readings.aggregate(owner, start, end).stream()
                .map(MetricServiceImpl::toMetric)
                .toList();
    }

    private static Metric toMetric(MetricRow row) {
        // 分母仅包含有金额的样本，缺失与零值分开处理。
        long count = row.getSamples();
        BigDecimal average = count == 0 ? null
                : row.getTotal().divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
        return new Metric(row.getCategory(), count, average);
    }
}
