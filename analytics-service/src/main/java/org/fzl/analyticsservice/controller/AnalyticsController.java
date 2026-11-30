package org.fzl.analyticsservice.controller;
import org.fzl.analyticsservice.dto.AnalyticsResult;
import org.fzl.analyticsservice.store.AnalyticsStore;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {
    private final AnalyticsStore store;

    public AnalyticsController(AnalyticsStore store) {
        this.store = store;
    }

    @GetMapping("/windows")
    @PreAuthorize("hasAnyRole('ADMIN','ORDER_MANAGER')")
    public List<AnalyticsResult> getWindows() {
        return store.recent();
    }

    @GetMapping("/latest")
    @PreAuthorize("hasAnyRole('ADMIN','ORDER_MANAGER')")
    public ResponseEntity<AnalyticsResult> getLatest() {
        AnalyticsResult result = store.latest();
        return result == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(result);
    }
}