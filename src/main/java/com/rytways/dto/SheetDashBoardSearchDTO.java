package com.rytways.dto;

import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SheetDashBoardSearchDTO {

	private String unit;
	private LocalDate fromDate;
	private LocalDate toDate;
}
