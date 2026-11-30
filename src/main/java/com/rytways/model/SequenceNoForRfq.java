package com.rytways.model;

import javax.persistence.Entity;
import javax.persistence.Id;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class SequenceNoForRfq extends BaseEntity{

	@Id
	private Long year;
	
	private Long sequenceNo;
	
	private String shortName;
	
	private String specialCharacter;
	
}
