package sample.service;

import java.time.Instant;
import java.util.List;
import sample.dto.Metric;

public interface MetricService {
    List<Metric> summarize(String owner, Instant start, Instant end);
}
