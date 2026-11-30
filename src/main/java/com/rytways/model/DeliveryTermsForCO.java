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
public class DeliveryTermsForCO extends BaseEntity{

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO,generator = "native")
	private Long id;
	
	private String orderType;
	
	private String deliveryTerms;
}
