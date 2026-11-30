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
public class RequestDiscountProduct extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	private Long id;

	private Long productId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "productId", referencedColumnName = "id", nullable = false, insertable = false, updatable = false)
	private ProductCatalog productMaster;

	private Long requestDiscountDetailId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "requestDiscountDetailId", nullable = false, insertable = false, updatable = false)
	private RequestDiscountDetail requestDiscountDetail;
	
	private int version;

}
