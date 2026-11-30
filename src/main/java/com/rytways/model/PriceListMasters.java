package com.rytways.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Transient;

import org.hibernate.annotations.GenericGenerator;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class PriceListMasters extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	private long priceId;

	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	private LocalDate validFrom;

	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	private LocalDate validTo;

	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	private LocalDate latestApprovalDate;

	private String regionName;

	private String priceListRemarks;

	private String approvalRemarks;

	private String priceStatus;

	private String cancelledRemarks = "NA";

	private Long priceListNameId;

	@ManyToOne(fetch = FetchType.EAGER)

	@JoinColumn(name = "priceListNameId", referencedColumnName = "id", insertable = false, updatable = false)
	private PriceListNameMaster priceListNameMaster;

	private Long productCategoryId;

	@ManyToOne(fetch = FetchType.EAGER)

	@JsonIgnoreProperties({ "priceListMasters", "hibernateLazyInitializer", "handler" })
	@JoinColumn(name = "productCategoryId", referencedColumnName = "id", insertable = false, nullable = false, updatable = false)
	private ProductGroupMaster productGroup;

	private Integer createUserId;

	@ManyToOne(fetch = FetchType.EAGER)

	@JoinColumn(name = "createUserId", nullable = false, insertable = false, updatable = false)
	private Users createdUser;

//    private Boolean isUpdated=false; 

//    private String acknowledgedBy;
//
//	private LocalDateTime acknowledgedOn;

	@Transient
	private BigDecimal price = BigDecimal.ZERO;

	@Transient
	private String revisionType;

	@Transient
	private LocalDate oldValidFrom;

	@Transient
	private LocalDate oldValidTo;
	@Transient

	private List<PriceListMasterItem> items;

	@Transient
	private List<Long> productIds;

	@Transient
	private List<String> regionNames;

	@Transient
	private Long productId;

	@Transient
	private LocalDate fromDate;

	@Transient
	private LocalDate toDate;

	@Transient
	private boolean priceRevision;

//    private Integer approveUserId;
//
//    @ManyToOne(fetch = FetchType.EAGER)
//    @JoinColumn(name = "approveUserId", nullable = false, insertable = false, updatable = false)
//    private Users approveUser;
//    
//    
//    
//    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
//    private LocalDate approvedOn;

}
