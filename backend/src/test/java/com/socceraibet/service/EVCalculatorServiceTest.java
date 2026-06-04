package com.socceraibet.service;

import com.socceraibet.repository.MarketPredictionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class EVCalculatorServiceTest {

    @Mock
    MarketPredictionRepository marketPredictionRepository;

    private EVCalculatorService ev;

    @BeforeEach
    void setUp() {
        ev = new EVCalculatorService(marketPredictionRepository);
        ReflectionTestUtils.setField(ev, "minEdge", 0.05);
        ReflectionTestUtils.setField(ev, "minConfidence", 0.55);
    }

    @Test
    void valueEdge_isCalculatedCorrectly() {
        BigDecimal edge = ev.calculateValueEdge(new BigDecimal("0.60"), new BigDecimal("2.00"));
        assertThat(edge).isEqualByComparingTo("0.1000");
    }

    @Test
    void isValueBet_trueWhenEdgeAndConfidenceSufficient() {
        assertThat(ev.isValueBet(new BigDecimal("0.60"), new BigDecimal("2.00"))).isTrue();
    }

    @Test
    void isValueBet_falseWhenEdgeTooLow() {
        assertThat(ev.isValueBet(new BigDecimal("0.52"), new BigDecimal("2.00"))).isFalse();
    }

    @Test
    void isValueBet_falseWhenConfidenceTooLow() {
        assertThat(ev.isValueBet(new BigDecimal("0.40"), new BigDecimal("1.50"))).isFalse();
    }
}
