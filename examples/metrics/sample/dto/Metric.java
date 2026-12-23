package sample.dto;

import java.math.BigDecimal;

public record Metric(String category, long samples, BigDecimal average) {}
