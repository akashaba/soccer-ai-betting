package com.socceraibet.dto;

import lombok.Data;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Data
public class PlaceBetRequest {
    @NotNull private Long matchId;
    @NotBlank private String market;
    @NotBlank private String selection;
    @NotNull @DecimalMin("0.01") private BigDecimal stake;
    @NotNull @DecimalMin("1.01") private BigDecimal odds;
}
