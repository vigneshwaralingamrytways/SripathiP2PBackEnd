package com.rytways.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class RequestDiscountApprovalStatus extends BaseEntity{

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_seq_approval")
	@SequenceGenerator(name = "id_seq", sequenceName = "id_sequence_approval", initialValue = 10, allocationSize = 10)
	private Long id;
	
	private String statusName;
}
