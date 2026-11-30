package org.fzl.analyticsservice.store;
import org.fzl.analyticsservice.dto.AnalyticsResult;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class AnalyticsStore {
    private final Map<Long, AnalyticsResult> byStartTime = new ConcurrentHashMap<>();

    public void put(AnalyticsResult result) {
        byStartTime.put(result.windowStart().toEpochMilli(), result);
    }

    public List<AnalyticsResult> recent() {
        return byStartTime.values().stream()
                .sorted(Comparator.comparing(AnalyticsResult::windowStart).reversed())
                .limit(50)
                .toList();
    }

    public AnalyticsResult latest() {
        return byStartTime.values().stream()
                .max(Comparator.comparing(AnalyticsResult::windowStart))
                .orElse(null);
    }
}
