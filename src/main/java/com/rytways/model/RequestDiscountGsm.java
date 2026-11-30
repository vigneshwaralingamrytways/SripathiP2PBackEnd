package com.rytways.model;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import org.hibernate.annotations.GenericGenerator;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class RequestDiscountGsm extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	private Long id;
	
	private int gsmFrom;
	
	private int gsmTo;
	
	private Long requestDiscountDetailId;  

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "requestDiscountDetailId", nullable = false, insertable = false, updatable = false)
	private RequestDiscountDetail requestDiscountDetail;
	
	private Long requestDiscountProductId;  

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "requestDiscountProductId", nullable = false, insertable = false, updatable = false)
	private RequestDiscountProduct requestDiscountProduct;
    
	private int version;
}
