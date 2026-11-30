package com.rytways.model;

import java.util.List;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.Transient;

import com.rytways.dto.LoadOptionsDto;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class InvoiceDiscount extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	private String discountName;

	private Double discountPercentage;

	private Double discountAmount;

	private Double discountPerMt;

	private String isApplicable;

	private String discountType;

	private String discountRemarks;

	@Lob
	private String ids;

	@Transient
	private List<String> lineItems;

	private Long invoiceItemId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "invoiceItemId", insertable = false, updatable = false,nullable = false)
	private InvoiceDetail invoiceDetail;

//	private Long coDetailId;
//
//	@ManyToOne(fetch = FetchType.EAGER)
//	@JoinColumn(name = "coDetailId", referencedColumnName = "rowId", insertable = false, updatable = false, nullable = false)
//	private CoDetail coDetail;

	private Long requestDiscountDetailId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "requestDiscountDetailId", insertable = false, updatable = false)
	private RequestDiscountDetail requestDiscountDetail;

	@Transient
	private List<String> gsmRanges;

	@Transient
	private List<LoadOptionsDto> quality;

	@Transient
	private String includesAllProducts;

	@Transient
	private String includesAllGsm;

}
