package com.socceraibet.controller;

import com.socceraibet.dto.BetDto;
import com.socceraibet.dto.PlaceBetRequest;
import com.socceraibet.service.BankrollService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bets")
@RequiredArgsConstructor
public class BetController {

    private final BankrollService bankrollService;

    @GetMapping
    public List<BetDto> getAllBets() {
        return bankrollService.getAllBets();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BetDto placeBet(@Valid @RequestBody PlaceBetRequest req) {
        return bankrollService.placeBet(req);
    }
}
