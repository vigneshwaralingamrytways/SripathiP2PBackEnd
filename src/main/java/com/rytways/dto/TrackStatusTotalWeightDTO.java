package com.rytways.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import javax.persistence.Column;

import lombok.Data;

@Data
public class TrackStatusTotalWeightDTO {

	private String status;
	
	@Column(name = "totalKgs",length = 10,precision = 2)
	private BigDecimal totalKgs;
	
	private LocalDateTime dispatchDate;
}
