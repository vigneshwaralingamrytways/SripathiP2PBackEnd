package com.rytways.model;

import java.time.LocalDate;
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

import org.hibernate.annotations.GenericGenerator;

import com.rytways.dto.LoadOptionsDto;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class RequestDiscountDetail extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	private Long requestDiscountDetailId;

	private Long discountBasisId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "discountBasisId", referencedColumnName = "id", nullable = false, insertable = false, updatable = false)
	private RequestDiscountBasis requestDiscountBasis;

	private Long discountTypeId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "discountTypeId", nullable = false, insertable = false, updatable = false)
	private DiscountTypeMaster discountTypeMaster;

	private Double discountPercentage;

	private Double specificVolumeLimit;

	private String discountMode;

	private Double discountPerMt;

	private Double minimumMonthlyQty;

	private String slabType;

	private LocalDate nextReviewDate;

	private Long requestDiscountId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "requestDiscountId", nullable = false, insertable = false, updatable = false)
	private RequestDiscountHeader requestDiscountHeader;

	private int version;
	
	@Lob
	private String remarks;
	
	private String includesAllProducts = "No";
	
	private String includesAllGsm = "No";

	@Transient
	private List<String> gsmRanges;

	@Transient
	private List<LoadOptionsDto> quality;
	
	@Transient
	private List<String> slabEntries;
}
