package com.rytways.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import lombok.Data;

@Entity
@Data
public class Token {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	private int tokenId;
	private String tokenType;
	private String token;
}
