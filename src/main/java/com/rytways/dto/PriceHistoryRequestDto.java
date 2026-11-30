package com.rytways.dto;

import java.time.LocalDate;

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
public class PriceHistoryRequestDto {
	private Long productId;
	private String regionName;
	private LocalDate validFrom;
	private LocalDate validTo;
	private Long priceListNameId;
}
