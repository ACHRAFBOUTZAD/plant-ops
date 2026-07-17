package com.industrial.ops.web;

import com.industrial.ops.domain.Alert;
import com.industrial.ops.repository.AlertRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {

    private final AlertRepository alertRepository;

    public AlertController(AlertRepository alertRepository) {
        this.alertRepository = alertRepository;
    }

    @GetMapping
    public List<Alert> all(@RequestParam(defaultValue = "false") boolean openOnly) {
        return openOnly
                ? alertRepository.findByAcknowledgedFalseOrderByCreatedAtDesc()
                : alertRepository.findTop100ByOrderByCreatedAtDesc();
    }

    @PostMapping("/{id}/ack")
    public ResponseEntity<Alert> acknowledge(@PathVariable Long id) {
        return alertRepository.findById(id)
                .map(alert -> {
                    alert.setAcknowledged(true);
                    return ResponseEntity.ok(alertRepository.save(alert));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
