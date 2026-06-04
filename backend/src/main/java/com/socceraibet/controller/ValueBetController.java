package com.socceraibet.controller;

import com.socceraibet.dto.MarketPredictionDto;
import com.socceraibet.service.EVCalculatorService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/value-bets")
@RequiredArgsConstructor
public class ValueBetController {

    private final EVCalculatorService evCalculator;

    @GetMapping
    public List<MarketPredictionDto> getValueBets(
            @RequestParam(defaultValue = "0") double minEdge) {
        return evCalculator.getTopValueBets(minEdge);
    }
}
