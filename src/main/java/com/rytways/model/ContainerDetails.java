package com.rytways.model;

import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import com.fasterxml.jackson.annotation.JsonBackReference;

import lombok.Getter;
import lombok.Setter;

@Entity
@Setter
@Getter
public class ContainerDetails extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	private Long id;

	private String containerNo;

	private String sealNo;

	private String containerNoAndSealNo;

//	private Long containerId; // For Export Order
//
//	@ManyToOne(fetch = FetchType.EAGER)
//	@JoinColumn(name = "containerId", nullable = false, insertable = false, updatable = false)
//	private ContainerMaster containerMaster;

	@Column(precision = 10, scale = 2)
	private BigDecimal noOfPacking; // Bundle or Pallet or Bulk Pallet
	
	@Column(precision = 10, scale = 2)
	private BigDecimal noOfReams;

	private String reelNo;
	
	@Column(precision = 10, scale = 2)
	private BigDecimal originalReelWeight;

	private BigDecimal reelWeight;

	@Column(precision = 10, scale = 2)
	private BigDecimal additionalReams;

	@ManyToOne
	@JoinColumn(name = "export_invoice_detail_id")
	@JsonBackReference()
	private ExportInvoiceDetail exportInvoiceDetail;

}
