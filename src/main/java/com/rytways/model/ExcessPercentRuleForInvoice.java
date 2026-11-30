
package com.rytways.model;

import java.math.BigDecimal;

import javax.persistence.Column;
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
public class ExcessPercentRuleForInvoice extends BaseEntity{

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
    private Long id;
	
	@Column(precision = 10, scale = 3)
	private BigDecimal minQty;
	
	@Column(precision = 10, scale = 3)
	private BigDecimal maxQty;
	
	@Column(precision = 10, scale = 2)
	private BigDecimal percentage;
}
