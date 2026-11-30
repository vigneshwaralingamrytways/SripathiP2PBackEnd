package com.rytways.model;

import java.math.BigDecimal;
import java.time.LocalDate;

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

@Getter
@Setter
@Entity
public class WeighBridgeDetails extends BaseEntity{

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	private Long id;
	
	private String serialNo;
	
	private String refNo;
	
	private String invoiceNo;
	
	private String lorryNo;
	
	private String supplierName;
	
	private String material;
	
	private BigDecimal emptyWeight;
	
	private BigDecimal loadedWeight;
	
	private BigDecimal netWeight;
	
	private BigDecimal invoiceWeight;
	
	private BigDecimal excessVariation;
	
	private String isApprovalRequired;
	
	private String approvedBy;
	
	private LocalDate approvedOn;
	
	private String cancelRemarks;

	private String cancelledBy;

	private LocalDate cancelledDate;
	
	private Long statusId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "statusId", referencedColumnName = "id", nullable = false, insertable = false, updatable = false)
	private ExportInvoiceStatusMaster statusMaster;
}
