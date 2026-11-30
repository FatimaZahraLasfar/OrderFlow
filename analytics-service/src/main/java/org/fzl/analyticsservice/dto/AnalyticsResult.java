package org.fzl.analyticsservice.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record AnalyticsResult(Instant windowStart, Instant windowEnd, long orderCount, BigDecimal totalAmount) {}