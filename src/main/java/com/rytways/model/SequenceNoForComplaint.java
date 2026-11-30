package com.rytways.model;

import java.util.Optional;

import javax.persistence.Entity;
import javax.persistence.Id;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class SequenceNoForComplaint extends BaseEntity{

	@Id
	private String financialYear;

	private Long sequenceNo;

	private Long length;
	
	private String prefix;

}
