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
public class RequestDiscountSlab extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	private Long id;
	
	private double slabFrom;
	
	private double slabTo;
	
	private double ratePerMt;
	
	private Long requestDiscountDetailId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "requestDiscountDetailId", nullable = false, insertable = false, updatable = false)
	private RequestDiscountDetail requestDiscountDetail;

	private int version;
}
