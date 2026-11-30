package com.rytways.model;

import java.math.BigDecimal;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import org.hibernate.annotations.GenericGenerator;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class VoucherType extends BaseEntity{

	@Id
    @GeneratedValue(strategy= GenerationType.AUTO,generator="native")
    @GenericGenerator(name = "native",strategy = "native")
    private Long id;
	
	private String voucherType;
	
	private String unit;
	
	@Column(precision = 10, scale = 2)
	private BigDecimal cgst;
	
	@Column(precision = 10, scale = 2)
	private BigDecimal sgst;
	
	@Column(precision = 10, scale = 2)
	private BigDecimal igst;
	
	private String hsnCode;
}
