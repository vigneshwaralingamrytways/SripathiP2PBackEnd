package com.rytways.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PriceHistoryResponseDto {
	private LocalDate validFrom;
    private LocalDate validTo;
    private String productName;
    private Map<String, BigDecimal> prices;

}
