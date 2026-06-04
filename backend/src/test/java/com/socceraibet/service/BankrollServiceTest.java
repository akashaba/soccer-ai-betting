package com.socceraibet.service;

import com.socceraibet.repository.BetRepository;
import com.socceraibet.repository.MatchRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BankrollServiceTest {

    @Mock
    BetRepository betRepository;

    @Mock
    MatchRepository matchRepository;

    BankrollService bankrollService;

    @BeforeEach
    void setUp() {
        bankrollService = new BankrollService(betRepository, matchRepository);
        ReflectionTestUtils.setField(bankrollService, "startingBankroll", 1000.00);
        ReflectionTestUtils.setField(bankrollService, "maxStakePct", 0.02);
    }

    @Test
    void getCurrentBankroll_returnsStartingPlusProfits() {
        when(betRepository.calculateTotalProfit()).thenReturn(new BigDecimal("150.00"));
        assertThat(bankrollService.getCurrentBankroll()).isEqualByComparingTo("1150.00");
    }

    @Test
    void getMaxStake_isTwoPercentOfBankroll() {
        when(betRepository.calculateTotalProfit()).thenReturn(BigDecimal.ZERO);
        assertThat(bankrollService.getMaxStake()).isEqualByComparingTo("20.00");
    }
}
