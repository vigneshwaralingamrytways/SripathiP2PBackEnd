package com.rytways.dto;

import java.util.LinkedHashMap;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RfqPriceWorkingDto {

	private String particular;
	private Map<String, String> values = new LinkedHashMap<>();

}
