package com.socceraibet.controller;

import com.socceraibet.features.FeatureOrchestrator;
import com.socceraibet.ingestion.HistoricalDataImporter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final HistoricalDataImporter importer;
    private final FeatureOrchestrator featureOrchestrator;

    @PostMapping("/import-historical")
    public ResponseEntity<Map<String, Object>> importHistorical() {
        int rows = importer.importAll();
        return ResponseEntity.ok(Map.of("status", "ok", "rowsImported", rows));
    }

    @PostMapping("/generate-historical-features")
    public ResponseEntity<Map<String, Object>> generateHistoricalFeatures() {
        int matches = featureOrchestrator.computeHistoricalFeatures();
        return ResponseEntity.ok(Map.of("status", "ok", "matchesProcessed", matches));
    }
}
