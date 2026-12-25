package com.rytways.model;

import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;

import org.springframework.data.annotation.Transient;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class DispatchOrderLoadPosition {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long dispatchOrderLoadPositionId;

	private Long dispatchOrderDetailsId;

	@OneToOne
	@JoinColumn(name = "dispatchOrderDetailsId", nullable = false, insertable = false, updatable = false)
//	@JsonIgnoreProperties("dispatchOrderLoadPosition")
	@JsonIgnore
	private DispatchOrderDetails dispatchOrderDetails;

	private Long dispatchOrderHdrId;

	private BigDecimal orderQty;

//	private BigDecimal balanceQty;

	@Column(precision = 12, scale = 3)
	private BigDecimal fgQty;

	private String wapQty;

	@Column(precision = 12, scale = 3)
	private BigDecimal doQty;// mid+fron+back qty

	@Column(precision = 12, scale = 3)
	private BigDecimal middleQty;

	@Column(precision = 12, scale = 3)
	private BigDecimal frontQty;

	@Column(precision = 12, scale = 3)
	private BigDecimal backQty;

	@Column(precision = 12, scale = 3)
	private BigDecimal totalWt;
	@Transient
	private BigDecimal nonInvoicedDoQty;

//    private String loadPosition;
}