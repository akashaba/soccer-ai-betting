package com.socceraibet.controller;

import com.socceraibet.dto.PredictionDto;
import com.socceraibet.service.PredictionOrchestrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/predictions")
@RequiredArgsConstructor
public class PredictionController {

    private final PredictionOrchestrationService predictionService;

    @PostMapping("/{matchId}")
    public ResponseEntity<PredictionDto> predict(@PathVariable Long matchId) {
        PredictionDto dto = predictionService.predictMatch(matchId);
        return ResponseEntity.ok(dto);
    }
}
