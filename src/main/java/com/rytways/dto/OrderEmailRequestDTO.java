package com.rytways.dto;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderEmailRequestDTO {

	private String html;
	
	private List<String> toList;
}
