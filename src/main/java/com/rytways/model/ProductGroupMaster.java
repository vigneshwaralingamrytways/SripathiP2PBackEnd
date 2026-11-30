package com.rytways.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import org.hibernate.annotations.GenericGenerator;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class ProductGroupMaster extends BaseEntity{

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
    private Long id;
	
	private String groupName;
	
	private String shortName;
	
	private int sequenceNo;
	
//	private int sequenceNoForOrder;
	
	private String prefixName;
	
	private Double reelRebate;
	
	private Double cloneInvoiceDiscount;
}
