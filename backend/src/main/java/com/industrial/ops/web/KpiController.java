package com.industrial.ops.web;

import com.industrial.ops.domain.KpiSnapshot;
import com.industrial.ops.service.KpiService;
import com.industrial.ops.web.dto.KpiSummaryDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/kpis")
public class KpiController {

    private final KpiService kpiService;

    public KpiController(KpiService kpiService) {
        this.kpiService = kpiService;
    }

    @GetMapping("/summary")
    public KpiSummaryDto summary() {
        return kpiService.currentSummary();
    }

    @GetMapping("/history")
    public List<KpiSnapshot> history(@RequestParam(defaultValue = "24") int hours) {
        return kpiService.history(hours);
    }
}
