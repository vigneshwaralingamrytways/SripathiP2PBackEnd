package com.rytways.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class SequenceNoForSo extends BaseEntity {
	
	@Id
	private String financialYear;
 
	private Long sequenceNo;
	private String month;
//	@Id
//	 
//	private Long id;
 
//	private String unit;
//	private String month;
//	private String year;
//
//	private Long sequenceNo;
}
